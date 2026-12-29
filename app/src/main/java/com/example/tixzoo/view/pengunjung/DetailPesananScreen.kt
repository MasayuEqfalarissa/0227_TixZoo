package com.example.tixzoo.view.pengunjung

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Booking
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.BadgeStatus
import com.example.tixzoo.view.DialogKonfirmasi
import com.example.tixzoo.view.DialogPilihTanggal
import com.example.tixzoo.view.IkonLogout
import com.example.tixzoo.view.JudulBagian
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolKedua
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.PesananViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman detail pesanan & e-ticket QR Code
@Composable
fun DetailPesananScreen(
    bookingId: Int,
    baruDibayar: Boolean,
    onKembali: () -> Unit,
    onKeBayar: (bookingId: Int) -> Unit,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val rescheduleUiState = viewModel.rescheduleUiState
    val batalUiState = viewModel.batalUiState
    var tampilDatePicker by rememberSaveable { mutableStateOf(false) }
    var tampilDialogBatal by rememberSaveable { mutableStateOf(false) }
    val ukuranQr = dimensionResource(R.dimen.ukuran_qr)
    val ukuranQrPx = with(LocalDensity.current) { ukuranQr.roundToPx() }

    // Memuat detail pesanan saat halaman dibuka
    LaunchedEffect(bookingId) {
        viewModel.muatDetail(bookingId)
    }

    // Pesan sukses reschedule
    val pesanReschedule = (rescheduleUiState as? UiState.Success)?.pesan?.teks()
    val pesanBatal = (batalUiState as? UiState.Success)?.pesan?.teks()
    LaunchedEffect(rescheduleUiState, batalUiState) {
        val pesan = pesanReschedule ?: pesanBatal
        if (pesan != null) {
            Toast.makeText(context, pesan, Toast.LENGTH_SHORT).show()
            viewModel.hapusPesan()
        }
    }

    Scaffold(
        topBar = {
            AppBarTixZoo(
                judul = stringResource(R.string.judul_detail_pesanan),
                onKembali = onKembali,
                aksi = { IkonLogout() }
            )
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when (val detailState = viewModel.detailUiState) {
            is UiState.Success -> {
                val booking = detailState.data

                LaunchedEffect(booking.status_pembayaran, booking.status_pesanan, booking.qr_code) {
                    viewModel.muatQr(booking, ukuranQrPx)
                }

                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.padding_layar))
                ) {
                    // Tanda pembayaran berhasil (khusus setelah bayar)
                    if (baruDibayar && booking.status_pembayaran == PesananViewModel.STATUS_LUNAS) {
                        TandaPembayaranBerhasil()
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
                    }

                    // E-ticket QR Code
                    KartuEticket(booking = booking, viewModel = viewModel)
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

                    // Ringkasan pesanan + status pesanan
                    RingkasanPesanan(booking = booking)
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.label_status_pesanan),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TeksAbu,
                            modifier = Modifier.weight(1f)
                        )
                        BadgeStatus(status = booking.status_pesanan)
                    }

                    // Pesan validasi tanggal
                    viewModel.pesanTanggal?.let { pesan ->
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                        PesanError(pesan = pesan.teks())
                    }
                    if (rescheduleUiState is UiState.Error) {
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                        PesanError(pesan = rescheduleUiState.pesan.teks())
                    }
                    if (batalUiState is UiState.Error) {
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                        PesanError(pesan = batalUiState.pesan.teks())
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

                    // Tombol bayar (masih menunggu pembayaran)
                    if (PesananViewModel.bisaBayar(booking)) {
                        TombolUtama(
                            teks = stringResource(R.string.btn_bayar_sekarang),
                            onClick = { onKeBayar(booking.booking_id) }
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    }

                    // Tombol reschedule (Lunas, belum dibatalkan, tanggal belum lewat)
                    if (PesananViewModel.bisaReschedule(booking)) {
                        TombolUtama(
                            teks = stringResource(R.string.btn_reschedule),
                            onClick = { tampilDatePicker = true },
                            sedangMemuat = rescheduleUiState is UiState.Loading
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    }

                    // Tombol batalkan (belum dibatalkan, tanggal belum lewat)
                    if (PesananViewModel.bisaBatalkan(booking)) {
                        TombolKedua(
                            teks = stringResource(R.string.btn_batalkan_pesanan),
                            onClick = { tampilDialogBatal = true },
                            sedangMemuat = batalUiState is UiState.Loading,
                            warna = MerahError
                        )
                    }
                }

                // DatePicker reschedule (hari ini s.d. H+10)
                if (tampilDatePicker) {
                    DialogPilihTanggal(
                        tanggalAwal = booking.tanggal_kunjungan,
                        onPilih = { viewModel.reschedule(booking, it) },
                        onTutup = { tampilDatePicker = false }
                    )
                }

                // Konfirmasi pembatalan
                if (tampilDialogBatal) {
                    DialogKonfirmasi(
                        judul = stringResource(R.string.judul_konfirmasi_batal),
                        pesan = stringResource(R.string.pesan_konfirmasi_batal),
                        onYa = {
                            tampilDialogBatal = false
                            viewModel.batalkan(booking.booking_id)
                        },
                        onBatal = { tampilDialogBatal = false },
                        warnaYa = MerahError
                    )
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

@Composable
private fun TandaPembayaranBerhasil() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = HijauDaun,
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_sukses))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
        Text(
            text = stringResource(R.string.pembayaran_berhasil),
            style = MaterialTheme.typography.titleLarge,
            color = HijauTua
        )
    }
}

@Composable
private fun KartuEticket(booking: Booking, viewModel: PesananViewModel) {
    val eticketAktif = booking.status_pembayaran == PesananViewModel.STATUS_LUNAS &&
            booking.status_pesanan != PesananViewModel.STATUS_DIBATALKAN

    KartuTixZoo {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.padding_kartu))
        ) {
            JudulBagian(teks = stringResource(R.string.judul_eticket))
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            if (eticketAktif) {
                // Gambar QR
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_qr))
                ) {
                    val gambar = viewModel.gambarQr
                    if (gambar != null) {
                        Image(
                            bitmap = gambar.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_qr_code),
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(color = HijauTua)
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

                // Kode e-ticket
                Text(
                    text = booking.qr_code.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = TeksGelap
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                Text(
                    text = stringResource(R.string.info_eticket),
                    style = MaterialTheme.typography.bodySmall,
                    color = TeksAbu,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = stringResource(R.string.eticket_belum_tersedia),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TeksAbu,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}