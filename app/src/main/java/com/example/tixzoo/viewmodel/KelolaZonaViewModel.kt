package com.example.tixzoo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.SatwaRequest
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.modeldata.ZoneRequest
import com.example.tixzoo.repositori.ZoneRepository
import kotlinx.coroutines.launch

// Isi satu baris satwa di form zona
data class FormSatwa(
    val namaSatwa: String = "",
    val jenisSatwa: String = "",
    val deskripsiSatwa: String = ""
)

// Isi form tambah / ubah zona
data class FormZona(
    val namaZona: String = "",
    val deskripsi: String = "",
    val jamOperasional: String = "",
    val jadwalAtraksi: String = "",
    val satwa: List<FormSatwa> = listOf(FormSatwa())
)

class KelolaZonaViewModel(
    private val zoneRepository: ZoneRepository
) : ViewModel() {

    // Daftar zona di halaman Manajemen Zona
    var daftarZonaUiState: UiState<List<Zone>> by mutableStateOf(UiState.Loading)
        private set

    // Form zona & id zona yang diubah
    var formZona by mutableStateOf(FormZona())
        private set
    var zonaDiubahId: Int? by mutableStateOf(null)
        private set

    // Status memuat data zona yang akan diubah
    var muatFormUiState: UiState<Zone> by mutableStateOf(UiState.Idle)
        private set

    // Status simpan & hapus
    var simpanUiState: UiState<Zone> by mutableStateOf(UiState.Idle)
        private set
    var hapusUiState: UiState<Unit> by mutableStateOf(UiState.Idle)
        private set

    init {
        muatDaftarZona()
    }

    // Memuat daftar zona
    fun muatDaftarZona() {
        daftarZonaUiState = UiState.Loading
        viewModelScope.launch {
            daftarZonaUiState = jalankanApi { zoneRepository.getZones() }
        }
    }

    // Menyiapkan form tambah zona
    fun mulaiTambah() {
        zonaDiubahId = null
        formZona = FormZona()
        muatFormUiState = UiState.Idle
        simpanUiState = UiState.Idle
    }

    // Menyiapkan form ubah zona
    fun mulaiUbah(zoneId: Int) {
        zonaDiubahId = zoneId
        simpanUiState = UiState.Idle
        muatFormUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanApi { zoneRepository.getZoneDetail(zoneId) }
            if (hasil is UiState.Success) {
                val zona = hasil.data
                formZona = FormZona(
                    namaZona = zona.nama_zona,
                    deskripsi = zona.deskripsi,
                    jamOperasional = zona.jam_operasional,
                    jadwalAtraksi = zona.jadwal_atraksi.orEmpty(),
                    satwa = zona.satwa.map { satwa ->
                        FormSatwa(
                            namaSatwa = satwa.nama_satwa,
                            jenisSatwa = satwa.jenis_satwa,
                            deskripsiSatwa = satwa.deskripsi_satwa.orEmpty()
                        )
                    }
                )
            }
            muatFormUiState = hasil
        }
    }

    // Mengubah data zona di form
    fun ubahForm(form: FormZona) {
        formZona = form
        if (simpanUiState is UiState.Error) simpanUiState = UiState.Idle
    }

    // Tombol "Tambah Satwa": menambah satu baris satwa kosong
    fun tambahSatwa() {
        formZona = formZona.copy(satwa = formZona.satwa + FormSatwa())
    }

    // Mengubah isi satu baris satwa
    fun ubahSatwa(indeks: Int, satwa: FormSatwa) {
        formZona = formZona.copy(
            satwa = formZona.satwa.mapIndexed { i, lama -> if (i == indeks) satwa else lama }
        )
        if (simpanUiState is UiState.Error) simpanUiState = UiState.Idle
    }

    // Menghapus satu baris satwa
    fun hapusSatwa(indeks: Int) {
        formZona = formZona.copy(
            satwa = formZona.satwa.filterIndexed { i, _ -> i != indeks }
        )
    }

    // Simpan zona (tambah atau ubah) dengan validasi
    fun simpan() {
        if (simpanUiState is UiState.Loading) return
        val namaZona = formZona.namaZona.trim()
        val deskripsi = formZona.deskripsi.trim()
        val jamOperasional = formZona.jamOperasional.trim()
        val jadwalAtraksi = formZona.jadwalAtraksi.trim()

        //nama zona, deskripsi, dan jam operasional wajib diisi
        if (namaZona.isEmpty() || deskripsi.isEmpty() || jamOperasional.isEmpty()) {
            simpanUiState = UiState.Error(PesanUi.Resource(R.string.error_zona_kosong))
            return
        }
        // setiap satwa wajib memiliki nama dan jenis
        val satwaTidakLengkap = formZona.satwa.any {
            it.namaSatwa.isBlank() || it.jenisSatwa.isBlank()
        }
        if (satwaTidakLengkap) {
            simpanUiState = UiState.Error(PesanUi.Resource(R.string.error_satwa_kosong))
            return
        }

        val request = ZoneRequest(
            nama_zona = namaZona,
            deskripsi = deskripsi,
            jam_operasional = jamOperasional,
            jadwal_atraksi = jadwalAtraksi.ifEmpty { null },
            satwa = formZona.satwa.map {
                SatwaRequest(
                    nama_satwa = it.namaSatwa.trim(),
                    jenis_satwa = it.jenisSatwa.trim(),
                    deskripsi_satwa = it.deskripsiSatwa.trim().ifEmpty { null }
                )
            }
        )

        simpanUiState = UiState.Loading
        viewModelScope.launch {
            val id = zonaDiubahId
            val hasil = jalankanApi {
                if (id == null) zoneRepository.createZone(request)
                else zoneRepository.updateZone(id, request)
            }
            simpanUiState = hasil
            // Berhasil: daftar zona dimuat ulang
            if (hasil is UiState.Success) muatDaftarZona()
        }
    }

    // Hapus zona
    fun hapus(zoneId: Int) {
        if (hapusUiState is UiState.Loading) return
        hapusUiState = UiState.Loading
        viewModelScope.launch {
            val hasil = jalankanAksi { zoneRepository.deleteZone(zoneId) }
            hapusUiState = hasil
            if (hasil is UiState.Success) muatDaftarZona()
        }
    }

    // Menghapus pesan setelah ditampilkan
    fun hapusPesan() {
        if (simpanUiState !is UiState.Loading) simpanUiState = UiState.Idle
        if (hapusUiState !is UiState.Loading) hapusUiState = UiState.Idle
    }
}