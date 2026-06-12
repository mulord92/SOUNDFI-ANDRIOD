package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Playlist
import com.example.data.SoundFiRepository
import com.example.data.UserStats
import com.example.data.Voucher
import com.example.player.SoundPlayerManager
import com.example.player.Track
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class BottomTab {
    HOME, SEARCH, LIBRARY, REWARDS, PROFILE
}

class SoundFiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SoundFiRepository(application)
    
    // Player Manager with a progress tick update callback to save stats to Room!
    val playerManager = SoundPlayerManager(application) { secondsTick ->
        viewModelScope.launch {
            repository.incrementListenTime(secondsTick)
        }
    }

    // Navigation and Layout state
    private val _currentTab = MutableStateFlow(BottomTab.HOME)
    val currentTab: StateFlow<BottomTab> = _currentTab

    private val _isPlayerExpanded = MutableStateFlow(false)
    val isPlayerExpanded: StateFlow<Boolean> = _isPlayerExpanded

    // Search query state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    // Filter category state for search
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    // Database updates exposed to the UI via StateFlows
    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val playlists: StateFlow<List<Playlist>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vouchers: StateFlow<List<Voucher>> = repository.vouchers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Tracks filtering logic based on Search Query and Category
    val filteredTracks: StateFlow<List<Track>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, category ->
        var list = playerManager.playlist
        if (!category.isNullOrBlank()) {
            list = when (category) {
                "Quran Recitations" -> list.filter { it.id.startsWith("surah_") || it.id == "fajr_reflections" }
                "Nasheed Hits" -> list.filter { it.id == "medina_nights" }
                "Daily Duas" -> list.filter { it.id == "morning_dua" }
                "Calm Lo-Fi" -> list.filter { it.id == "desert_whispers" }
                else -> list
            }
        }
        if (query.isNotBlank()) {
            list = list.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true)
            }
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), playerManager.playlist)

    fun selectTab(tab: BottomTab) {
        _currentTab.value = tab
    }

    fun setPlayerExpanded(expanded: Boolean) {
        _isPlayerExpanded.value = expanded
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun createPlaylist(title: String, description: String) {
        viewModelScope.launch {
            repository.createCustomPlaylist(title, description)
        }
    }

    fun redeemVoucher(voucher: Voucher) {
        viewModelScope.launch {
            repository.redeem(voucher.id, voucher.costGold)
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
