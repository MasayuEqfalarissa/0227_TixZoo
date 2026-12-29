package com.example.tixzoo.view.pengunjung

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Booking
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.DateUtils
import com.example.tixzoo.utils.FormatUtils
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.BadgeStatus
import com.example.tixzoo.view.BarisInfo
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolBawah
import com.example.tixzoo.view.namaJenisTiket
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.PesananViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman pembayaran pesanan
@Composable
fun PembayaranScreen(
    bookingId: Int,
    onKembali: () -> Unit,
    onPembayaranBerhasil: (bookingId: Int) -> Unit,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val bayarUiState = viewModel.bayarUiState
    val detailState = viewModel.detailUiState

    // Memuat detail pesanan saat halaman dibuka
    LaunchedEffect(bookingId) {
        viewModel.muatDetail(bookingId)
    }

    val pesanBerhasil = (bayarUiState as? UiState.Success)?.pesan?.teks()
    LaunchedEffect(bayarUiState) {
        when (bayarUiState) {
            is UiState.Success -> {
                pesanBerhasil?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                onPembayaranBerhasil(bookingId)
            }
            is UiState.Error -> viewModel.muatUlangDetail(bookingId)
            else -> Unit
        }
    }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_pembayaran), onKembali = onKembali) },
        bottomBar = {
            // Tombol bayar di bawah
            if (detailState is UiState.Success) {
                TombolBawah(
                    teks = stringResource(R.string.btn_bayar_sekarang),
                    onClick = { viewModel.bayar(bookingId) },
                    sedangMemuat = bayarUiState is UiState.Loading,
                    aktif = PesananViewModel.bisaBayar(detailState.data)
                )
            }
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when (detailState) {
            is UiState.Success -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.padding_layar))
                ) {
                    RingkasanPesanan(booking = detailState.data)
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

                    // Petunjuk pembayaran
                    Text(
                        text = stringResource(R.string.bantuan_pembayaran),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TeksAbu
                    )

                    // Pesan error
                    if (bayarUiState is UiState.Error) {
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                        PesanError(pesan = bayarUiState.pesan.teks())
                    }
                }
            }
            is UiState.Error -> TampilanError(
                pesan = detailState.pesan.teks(),
                onCobaLagi = { viewModel.muatDetail(bookingId) },
                modifier = Modifier.padding(innerPadding)
            )
            else -> TampilanLoading(modifier = Modifier.padding(innerPadding))
        }
    }
}

// Ringkasan pesanan
@Composable
fun RingkasanPesanan(booking: Booking) {
    val prefixRupiah = stringResource(R.string.prefix_rupiah)
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            // Nomor pesanan + status pembayaran
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.format_pesanan, booking.booking_id),
                    style = MaterialTheme.typography.titleMedium,
                    color = TeksGelap,
                    modifier = Modifier.weight(1f)
                )
                BadgeStatus(status = booking.status_pembayaran)
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Tanggal kunjungan
            BarisInfo(
                label = stringResource(R.string.label_tanggal_kunjungan),
                nilai = DateUtils.keFormatTampil(booking.tanggal_kunjungan)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            HorizontalDivider(color = GarisKrem)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Rincian tiket
            booking.detail.forEach { rincian ->
                BarisInfo(
                    label = stringResource(
                        R.string.format_rincian_tiket,
                        rincian.jumlah_tiket,
                        namaJenisTiket(rincian.ticket?.jenis_tiket.orEmpty())
                    ),
                    nilai = FormatUtils.rupiah(rincian.subtotal, prefixRupiah)
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            HorizontalDivider(color = GarisKrem)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Total harga
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.label_total_harga),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TeksAbu,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = FormatUtils.rupiah(booking.total_harga, prefixRupiah),
                    style = MaterialTheme.typography.titleLarge,
                    color = HijauTua
                )
            }
        }
    }
}