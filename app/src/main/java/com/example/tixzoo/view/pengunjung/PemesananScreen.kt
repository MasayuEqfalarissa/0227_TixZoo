package com.example.tixzoo.view.pengunjung

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.tixzoo.view.BarisInfo
import com.example.tixzoo.view.DialogPilihTanggal
import com.example.tixzoo.view.FieldTanggal
import com.example.tixzoo.view.JudulBagian
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TombolKedua
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.view.namaJenisTiket
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.PesananViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman pesan tiket
@Composable
fun PemesananScreen(
    onKembali: () -> Unit,
    onPesananDibuat: (bookingId: Int) -> Unit,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val pesanUiState = viewModel.pesanUiState
    val prefixRupiah = stringResource(R.string.prefix_rupiah)
    var tampilDatePicker by rememberSaveable { mutableStateOf(false) }

    // Pesanan berhasil dibuat
    val pesanBerhasil = (pesanUiState as? UiState.Success)?.pesan?.teks()
    LaunchedEffect(pesanUiState) {
        if (pesanUiState is UiState.Success) {
            val bookingId = pesanUiState.data.booking_id
            pesanBerhasil?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            viewModel.mulaiPesanBaru()
            onPesananDibuat(bookingId)
        }
    }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_pesan_tiket), onKembali = onKembali) },
        bottomBar = {
            // Total harga + tombol pesan
            Surface(color = Putih) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_layar))) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.label_total_harga),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TeksAbu,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = FormatUtils.rupiah(viewModel.totalHarga, prefixRupiah),
                            style = MaterialTheme.typography.titleLarge,
                            color = HijauTua
                        )
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    TombolUtama(
                        teks = stringResource(R.string.btn_pesan_sekarang),
                        onClick = { viewModel.pesanTiket() },
                        sedangMemuat = pesanUiState is UiState.Loading
                    )
                }
            }
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            // Petunjuk pemesanan
            Text(
                text = stringResource(R.string.bantuan_pemesanan),
                style = MaterialTheme.typography.bodyMedium,
                color = TeksAbu
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            // Tanggal kunjungan (DatePicker hari ini s.d. H+10)
            FieldTanggal(
                label = stringResource(R.string.label_tanggal_kunjungan),
                tanggal = viewModel.tanggalKunjungan,
                onKlik = { tampilDatePicker = true }
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Text(
                text = stringResource(R.string.info_rentang_tanggal),
                style = MaterialTheme.typography.bodySmall,
                color = TeksAbu
            )
            viewModel.pesanTanggal?.let { pesan ->
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                PesanError(pesan = pesan.teks())
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            // Pilihan jumlah tiket (muncul setelah tanggal dipilih)
            when (val tiketState = viewModel.tiketUiState) {
                is UiState.Success -> {
                    JudulBagian(teks = stringResource(R.string.judul_jenis_tiket))
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    tiketState.data.tiket.forEach { tiket ->
                        KartuPilihTiket(
                            tiket = tiket,
                            jumlah = viewModel.jumlahTiket[tiket.ticket_id] ?: 0,
                            prefixRupiah = prefixRupiah,
                            onTambah = { viewModel.tambahTiket(tiket) },
                            onKurangi = { viewModel.kurangiTiket(tiket) }
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    }

                    // Rincian tiket yang dipilih
                    val dipilih = tiketState.data.tiket.filter { (viewModel.jumlahTiket[it.ticket_id] ?: 0) > 0 }
                    if (dipilih.isNotEmpty()) {
                        KartuTixZoo {
                            Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
                                dipilih.forEach { tiket ->
                                    val jumlah = viewModel.jumlahTiket[tiket.ticket_id] ?: 0
                                    BarisInfo(
                                        label = stringResource(
                                            R.string.format_rincian_tiket,
                                            jumlah,
                                            namaJenisTiket(tiket.jenis_tiket)
                                        ),
                                        nilai = FormatUtils.rupiah(tiket.harga * jumlah, prefixRupiah)
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                                }
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    PesanError(pesan = tiketState.pesan.teks())
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    TombolKedua(teks = stringResource(R.string.btn_coba_lagi), onClick = { viewModel.muatTiket() })
                }
                is UiState.Loading -> {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator(color = HijauTua)
                    }
                }
                UiState.Idle -> Unit
            }

            // Pesan error validasi
            if (pesanUiState is UiState.Error) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                PesanError(pesan = pesanUiState.pesan.teks())
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
        }
    }

    // Dialog DatePicker
    if (tampilDatePicker) {
        DialogPilihTanggal(
            tanggalAwal = viewModel.tanggalKunjungan,
            onPilih = { viewModel.pilihTanggalKunjungan(it) },
            onTutup = { tampilDatePicker = false }
        )
    }
}

@Composable
private fun KartuPilihTiket(
    tiket: Ticket,
    jumlah: Int,
    prefixRupiah: String,
    onTambah: () -> Unit,
    onKurangi: () -> Unit
) {
    val nama = namaJenisTiket(tiket.jenis_tiket)
    KartuTixZoo {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = nama, style = MaterialTheme.typography.titleMedium, color = TeksGelap)
                Text(
                    text = stringResource(
                        R.string.format_harga_sisa,
                        FormatUtils.rupiah(tiket.harga, prefixRupiah),
                        tiket.sisa_kuota
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TeksAbu
                )
            }

            // Tombol kurangi
            OutlinedIconButton(
                onClick = onKurangi,
                enabled = jumlah > 0,
                modifier = Modifier.size(dimensionResource(R.dimen.tinggi_chip))
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = stringResource(R.string.cd_kurangi_jumlah, nama)
                )
            }

            // Jumlah tiket
            Text(
                text = jumlah.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = TeksGelap,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_sedang))
            )

            // Tombol tambah (berhenti di sisa kuota)
            FilledIconButton(
                onClick = onTambah,
                enabled = jumlah < tiket.sisa_kuota,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = HijauTua),
                modifier = Modifier.size(dimensionResource(R.dimen.tinggi_chip))
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.cd_tambah_jumlah, nama)
                )
            }
        }
    }
}