package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.modeldata.Feedback
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.repositori.FeedbackRepository
import com.example.tixzoo.repositori.ZoneRepository
import kotlinx.coroutines.launch

class UlasanViewModel(
    private val feedbackRepository: FeedbackRepository,
    private val zoneRepository: ZoneRepository
) : ViewModel() {

    // Filter zona yang dipilih
    var filterZonaId: Int? by mutableStateOf(null)
        private set

    // Daftar zona untuk pilihan filter
    var zonaUiState: UiState<List<Zone>> by mutableStateOf(UiState.Loading)
        private set

    // Daftar ulasan pengunjung
    var ulasanUiState: UiState<List<Feedback>> by mutableStateOf(UiState.Loading)
        private set

    init {
        muatZona()
        muatUlasan()
    }

    // Memuat daftar zona untuk filter
    fun muatZona() {
        zonaUiState = UiState.Loading
        viewModelScope.launch {
            zonaUiState = jalankanApi { zoneRepository.getZones() }
        }
    }

    // Admin membaca ulasan
    fun muatUlasan() {
        ulasanUiState = UiState.Loading
        viewModelScope.launch {
            ulasanUiState = jalankanApi { feedbackRepository.getFeedbacks(filterZonaId) }
        }
    }

    fun pilihFilterZona(zoneId: Int?) {
        filterZonaId = zoneId
        muatUlasan()
    }
}