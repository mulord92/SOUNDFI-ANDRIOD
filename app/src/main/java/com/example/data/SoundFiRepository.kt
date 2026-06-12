package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SoundFiRepository(private val context: Context) {
    private val db: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "soundfi_database"
        ).fallbackToDestructiveMigration().build()
    }

    val dao by lazy { db.dao() }

    val userStats: Flow<UserStats?> by lazy { dao.getUserStats() }
    val playlists: Flow<List<Playlist>> by lazy { dao.getAllPlaylists() }
    val vouchers: Flow<List<Voucher>> by lazy { dao.getAllVouchers() }

    init {
        // Initialize database content asynchronously
        CoroutineScope(Dispatchers.IO).launch {
            populateInitialData()
        }
    }

    private suspend fun populateInitialData() {
        // 1. Initial UserStats
        val existingStats = dao.getUserStatsOneShot()
        if (existingStats == null) {
            dao.insertUserStats(UserStats())
        }

        // 2. Playlists
        val playlistCheck = playlists.first()
        if (playlistCheck.isEmpty()) {
            dao.insertPlaylist(
                Playlist(
                    title = "Fajr Reflections",
                    description = "12 Surahs • 48 min",
                    trackCount = 12,
                    durationMinutes = 48,
                    coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAUWFbPjBZ8b1JRLaxrOvPMGA7bdnk433ssAnGg9UaytppLjDDFWYJ_AMIag1dMNWMYBxmOtkcRfKsUo1ZEky-_qjhqZLe1lAmIEVJguQ-4e597VSTOn_93O92riwJfRZMqoB6U0aPLPlYm0HQuUc0RItlcGF9gMZ29hniagiTA1yCUxjMFmfpII3tPZ6J_0K9hPzXPxaSd9IcH8N2w00ZXIglKWS2kn6mdZkbpCZNsWajukoJdUCU7NH90PPTFNcD4skHG8oX2Po0"
                )
            )
            dao.insertPlaylist(
                Playlist(
                    title = "Calm Evening Adhkar",
                    description = "Playlist • 24 Tracks",
                    trackCount = 24,
                    durationMinutes = 60,
                    coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAekQQcHHXzX5GecwTfgba3AOsV0pZao6RQ9Z8AfV2czXuy7jpwjdm2ijefG8oRBFkVeN-Vofy-sG4HjacwNQ0V8QOYm6h2Ri_SXZgNhrjsY3Nb6XgtfXw0vWhOp_xezpUrTyaj_ONHOq3hcDCovraKyMdgvshmFrOfiReYURIbTimwGfGyk-5iC3cRKha5Y99q6o66Chycc5j6x8UH-NlxLjAyNMxjhMHJedgsSDWDN-0JWW12cbVjjG8l3nhlWJciXjC21ZRqN6Y"
                )
            )
            dao.insertPlaylist(
                Playlist(
                    title = "Juz Amma - Kids Edition",
                    description = "Downloaded • 38 Surahs",
                    trackCount = 38,
                    durationMinutes = 90,
                    coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA_1cvyoeRNwYqMMEGAWPoUEfqWBwKskm29nvyokT75BAxl4lHphC6qpHaN_ajJzySEKUjttWuXL93yTSUAF2gfgMJHVAVfLFKslb7UOVeb0i4Y3jMWpLs8BO070JXaPpjoJ1CioZZEx2l0a6nL43tm4hTL8KdvH63kcrOfe23Ov71YkH8WVO35rMis8VTwlOsYSG3VYZHxfuWeBdpsHOTJRqbgehugn2qKY_esO0WkSIglW8_yL5yjF4kyCJJCgMkfULQJ3KlyFbk"
                )
            )
        }

        // 3. Vouchers
        val voucherCheck = vouchers.first()
        if (voucherCheck.isEmpty()) {
            // Unredeemed Vouchers
            dao.insertVoucher(
                Voucher(
                    partnerName = "SoundFi",
                    title = "20% Off Premium",
                    discountDesc = "SoundFi Monthly Subscription",
                    costGold = 500,
                    isRedeemed = false
                )
            )
            dao.insertVoucher(
                Voucher(
                    partnerName = "HeroPanda",
                    title = "10% Off Partner Gear",
                    discountDesc = "HeroPanda Studio Headphones",
                    costGold = 1200,
                    isRedeemed = false
                )
            )
            dao.insertVoucher(
                Voucher(
                    partnerName = "HeroPanda",
                    title = "Exclusive Vinyl",
                    discountDesc = "HeroPanda Artist Series 01",
                    costGold = 2500,
                    isRedeemed = false
                )
            )
            dao.insertVoucher(
                Voucher(
                    partnerName = "SoundFi",
                    title = "Ad-Free Podcasts",
                    discountDesc = "Permanent Upgrade",
                    costGold = 800,
                    isRedeemed = false
                )
            )
            // Pre-Redeemed Vouchers for History
            dao.insertVoucher(
                Voucher(
                    partnerName = "HeroPanda",
                    title = "HeroPanda 15% Equipment Discount",
                    discountDesc = "Equipment Discount Voucher",
                    costGold = 600,
                    isRedeemed = true,
                    code = "HP-DISC-15-4XQ9W",
                    dateApplied = "Oct 12, 2023"
                )
            )
            dao.insertVoucher(
                Voucher(
                    partnerName = "SoundFi",
                    title = "1 Month SoundFi Hi-Fi Trial",
                    discountDesc = "Free Subscription Upgrade",
                    costGold = 400,
                    isRedeemed = true,
                    code = "SF-TRIAL-1M-8YV2B",
                    dateApplied = "Sep 04, 2023"
                )
            )
        }
    }

    suspend fun createCustomPlaylist(title: String, description: String) = withContext(Dispatchers.IO) {
        dao.insertPlaylist(
            Playlist(
                title = title,
                description = description,
                trackCount = 0,
                durationMinutes = 0,
                coverUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuAUWFbPjBZ8b1JRLaxrOvPMGA7bdnk433ssAnGg9UaytppLjDDFWYJ_AMIag1dMNWMYBxmOtkcRfKsUo1ZEky-_qjhqZLe1lAmIEVJguQ-4e597VSTOn_93O92riwJfRZMqoB6U0aPLPlYm0HQuUc0RItlcGF9gMZ29hniagiTA1yCUxjMFmfpII3tPZ6J_0K9hPzXPxaSd9IcH8N2w00ZXIglKWS2kn6mdZkbpCZNsWajukoJdUCU7NH90PPTFNcD4skHG8oX2Po0"
            )
        )
    }

    suspend fun incrementListenTime(seconds: Long) = withContext(Dispatchers.IO) {
        val stats = dao.getUserStatsOneShot() ?: UserStats()
        // Gain 1 FBT reward for every 10 seconds of streaming! Just like in our Web3 description.
        val newSecs = stats.totalListenSecs + seconds
        val lastTen = stats.totalListenSecs / 10
        val currTen = newSecs / 10
        val earnedGold = if (currTen > lastTen) (currTen - lastTen).toInt() else 0
        dao.insertUserStats(
            stats.copy(
                totalListenSecs = newSecs,
                fbtRewards = stats.fbtRewards + earnedGold
            )
        )
    }

    suspend fun redeem(voucherId: Int, costGold: Int): Boolean = withContext(Dispatchers.IO) {
        val stats = dao.getUserStatsOneShot() ?: return@withContext false
        if (stats.fbtRewards >= costGold) {
            val randomCode = ('A'..'Z').map { it }.shuffled().subList(0, 8).joinToString("")
            val todayDate = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US).format(java.util.Date())
            dao.redeemVoucher(voucherId, "SF-$randomCode", todayDate)
            dao.insertUserStats(stats.copy(fbtRewards = stats.fbtRewards - costGold))
            return@withContext true
        }
        return@withContext false
    }
}
