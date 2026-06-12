package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val totalListenSecs: Long = 446400, // 124 hours in seconds
    val fbtRewards: Int = 1250, // Pre-populated per screenshots
    val isPremium: Boolean = true,
    val recitersFollowed: Int = 18
)

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val trackCount: Int,
    val durationMinutes: Int,
    val coverUrl: String
)

@Entity(tableName = "vouchers")
data class Voucher(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val partnerName: String,
    val title: String,
    val discountDesc: String,
    val costGold: Int,
    val isRedeemed: Boolean = false,
    val code: String = "",
    val dateApplied: String = ""
)

@Dao
interface DatabaseDao {
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStatsOneShot(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserStats(stats: UserStats)

    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun getAllPlaylists(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: Playlist)

    @Query("SELECT * FROM vouchers ORDER BY id ASC")
    fun getAllVouchers(): Flow<List<Voucher>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: Voucher)

    @Query("UPDATE vouchers SET isRedeemed = 1, code = :code, dateApplied = :dateApplied WHERE id = :voucherId")
    suspend fun redeemVoucher(voucherId: Int, code: String, dateApplied: String)
}

@Database(entities = [UserStats::class, Playlist::class, Voucher::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): DatabaseDao
}
