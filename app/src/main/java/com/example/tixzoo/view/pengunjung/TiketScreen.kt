package com.example.tixzoo.view.pengunjung

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.tixzoo.view.DialogPilihTanggal
import com.example.tixzoo.view.FieldTanggal
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.view.namaJenisTiket
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.TiketViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman jenis tiket & sisa kuota per tanggal kunjungan
@Composable
fun TiketScreen(
    onKePesanTiket: () -> Unit,
    viewModel: TiketViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDatePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_jenis_tiket)) },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            // Pilih tanggal kunjungan (hari ini s.d. H+10)
            FieldTanggal(
                label = stringResource(R.string.label_tanggal_kunjungan),
                tanggal = viewModel.tanggalDipilih,
                onKlik = { tampilDatePicker = true }
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Text(
                text = stringResource(R.string.info_rentang_tanggal),
                style = MaterialTheme.typography.bodySmall,
                color = TeksAbu
            )

            // Pesan validasi tanggal
            viewModel.pesanTanggal?.let { pesan ->
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                PesanError(pesan = pesan.teks())
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            // Daftar tiket sesuai status
            Box(modifier = Modifier.weight(1f)) {
                when (val uiState = viewModel.tiketUiState) {
                    is UiState.Success -> {
                        if (uiState.data.tiket.isEmpty()) {
                            TampilanKosong(pesan = stringResource(R.string.tiket_kosong))
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item)),
                                contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.jarak_section))
                            ) {
                                items(uiState.data.tiket, key = { it.ticket_id }) { tiket ->
                                    KartuTiket(tiket = tiket)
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

            // Tombol ke halaman pesan tiket
            TombolUtama(
                teks = stringResource(R.string.menu_pesan_tiket),
                onClick = onKePesanTiket
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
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
}

// Kartu satu jenis tiket
@Composable
private fun KartuTiket(tiket: Ticket) {
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = namaJenisTiket(tiket.jenis_tiket),
                        style = MaterialTheme.typography.titleMedium,
                        color = TeksGelap
                    )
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
        }
    }
}