package com.example.tixzoo.view.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Ticket
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.FormatUtils
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.BadgeStatus
import com.example.tixzoo.view.BarisInfo
import com.example.tixzoo.view.DialogKonfirmasi
import com.example.tixzoo.view.DialogPilihTanggal
import com.example.tixzoo.view.FieldTanggal
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.view.namaJenisTiket
import com.example.tixzoo.viewmodel.KelolaTiketViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman manajemen tiket (admin)
@Composable
fun KelolaTiketScreen(
    onTambahTiket: () -> Unit,
    onUbahTiket: (ticketId: Int) -> Unit,
    viewModel: KelolaTiketViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val hapusUiState = viewModel.hapusUiState
    var tampilDatePicker by rememberSaveable { mutableStateOf(false) }

    // Tiket yang akan dihapus
    var tiketDihapus by remember { mutableStateOf<Ticket?>(null) }

    // Daftar tiket dimuat setiap kali halaman ditampilkan
    LaunchedEffect(Unit) {
        viewModel.muatTiket()
    }

    // Hasil hapus tiket
    val pesanHapus = when (hapusUiState) {
        is UiState.Success -> hapusUiState.pesan?.teks()
        is UiState.Error -> hapusUiState.pesan.teks()
        else -> null
    }
    LaunchedEffect(hapusUiState) {
        if (pesanHapus != null) {
            Toast.makeText(context, pesanHapus, Toast.LENGTH_SHORT).show()
            viewModel.hapusPesan()
        }
    }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_manajemen_tiket)) },
        bottomBar = {
            // Tombol tambah tiket di bawah (hanya jika masih ada jenis tiket yang belum terdaftar)
            if (viewModel.tiketUiState is UiState.Success && viewModel.jenisTersedia.isNotEmpty()) {
                TombolUtama(
                    teks = stringResource(R.string.btn_tambah_tiket),
                    onClick = onTambahTiket,
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.padding_layar),
                        vertical = dimensionResource(R.dimen.padding_sedang)
                    )
                )
            }
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            // Tanggal untuk melihat sisa kuota
            FieldTanggal(
                label = stringResource(R.string.label_tanggal_kunjungan),
                tanggal = viewModel.tanggalDipilih,
                onKlik = { tampilDatePicker = true }
            )
            viewModel.pesanTanggal?.let { pesan ->
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                PesanError(pesan = pesan.teks())
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Daftar tiket sesuai status
            when (val uiState = viewModel.tiketUiState) {
                is UiState.Success -> {
                    if (uiState.data.tiket.isEmpty()) {
                        TampilanKosong(pesan = stringResource(R.string.tiket_kosong))
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item)),
                            contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_layar))
                        ) {
                            items(uiState.data.tiket, key = { it.ticket_id }) { tiket ->
                                KartuKelolaTiket(
                                    tiket = tiket,
                                    onUbah = { onUbahTiket(tiket.ticket_id) },
                                    onHapus = { tiketDihapus = tiket }
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> TampilanError(
                    pesan = uiState.pesan.teks(),
                    onCobaLagi = { viewModel.muatTiket() }
                )
                else -> TampilanLoading()
            }
        }
    }

    // Dialog DatePicker
    if (tampilDatePicker) {
        DialogPilihTanggal(
            tanggalAwal = viewModel.tanggalDipilih,
            onPilih = { viewModel.pilihTanggal(it) },
            onTutup = { tampilDatePicker = false }
        )
    }

    // Konfirmasi hapus tiket
    tiketDihapus?.let { tiket ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_konfirmasi_hapus_tiket),
            pesan = stringResource(R.string.pesan_konfirmasi_hapus_tiket),
            onYa = {
                tiketDihapus = null
                viewModel.hapus(tiket.ticket_id)
            },
            onBatal = { tiketDihapus = null },
            warnaYa = MerahError
        )
    }
}

// Kartu tiket admin
@Composable
private fun KartuKelolaTiket(tiket: Ticket, onUbah: () -> Unit, onHapus: () -> Unit) {
    val nama = namaJenisTiket(tiket.jenis_tiket)
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = nama, style = MaterialTheme.typography.titleMedium, color = TeksGelap)
                    Text(
                        text = FormatUtils.rupiah(tiket.harga, stringResource(R.string.prefix_rupiah)),
                        style = MaterialTheme.typography.titleLarge,
                        color = HijauTua
                    )
                }
                BadgeStatus(status = tiket.status)
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            BarisInfo(label = stringResource(R.string.label_kuota_harian), nilai = tiket.kuota_harian.toString())
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            BarisInfo(label = stringResource(R.string.label_terpesan), nilai = tiket.terpesan.toString())
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            BarisInfo(label = stringResource(R.string.label_sisa_kuota), nilai = tiket.sisa_kuota.toString())

            // Tombol ubah & hapus
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onUbah) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_ubah_item, nama),
                        tint = HijauTua
                    )
                }
                IconButton(onClick = onHapus) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_hapus_item, nama),
                        tint = MerahError
                    )
                }
            }
        }
    }
}