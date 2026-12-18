package com.example.tixzoo.view.admin

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.tixzoo.view.DialogPilihTanggal
import com.example.tixzoo.view.FieldTanggal
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolKedua
import com.example.tixzoo.view.pengunjung.RingkasanPesanan
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.PesananViewModel
import com.example.tixzoo.viewmodel.TransaksiViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks


private data class PilihanStatus(val nilai: String?, @StringRes val label: Int)

private val DAFTAR_PILIHAN_STATUS = listOf(
    PilihanStatus(null, R.string.filter_semua),
    PilihanStatus(PesananViewModel.STATUS_AKTIF, R.string.status_aktif),
    PilihanStatus(PesananViewModel.STATUS_RESCHEDULE, R.string.status_reschedule),
    PilihanStatus(PesananViewModel.STATUS_DIBATALKAN, R.string.status_dibatalkan)
)

// Halaman pantau transaksi (admin)
@Composable
fun TransaksiScreen(
    viewModel: TransaksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDatePicker by rememberSaveable { mutableStateOf(false) }

    // Transaksi yang detailnya sedang dibuka
    var transaksiDipilih by remember { mutableStateOf<Booking?>(null) }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_pantau_transaksi)) },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))) {
                // Filter tanggal kunjungan (tanpa batas H+10)
                FieldTanggal(
                    label = stringResource(R.string.label_filter_tanggal),
                    tanggal = viewModel.filterTanggal,
                    onKlik = { tampilDatePicker = true },
                    onHapus = { viewModel.hapusFilterTanggal() }
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

                // Filter status pesanan
                Text(
                    text = stringResource(R.string.label_filter_status),
                    style = MaterialTheme.typography.titleSmall,
                    color = TeksGelap
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil)),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    DAFTAR_PILIHAN_STATUS.forEach { pilihan ->
                        FilterChip(
                            selected = viewModel.filterStatus == pilihan.nilai,
                            onClick = { viewModel.pilihFilterStatus(pilihan.nilai) },
                            label = { Text(text = stringResource(pilihan.label)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Putih,
                                selectedContainerColor = HijauTua,
                                selectedLabelColor = Putih
                            ),
                            modifier = Modifier.height(dimensionResource(R.dimen.tinggi_chip))
                        )
                    }
                }

                if (viewModel.filterTanggal != null || viewModel.filterStatus != null) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    TombolKedua(
                        teks = stringResource(R.string.btn_reset_filter),
                        onClick = { viewModel.resetFilter() }
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Daftar transaksi sesuai status
            when (val uiState = viewModel.transaksiUiState) {
                is UiState.Success -> {
                    if (uiState.data.isEmpty()) {
                        TampilanKosong(pesan = stringResource(R.string.transaksi_kosong))
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_layar),
                                end = dimensionResource(R.dimen.padding_layar),
                                bottom = dimensionResource(R.dimen.padding_layar)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item))
                        ) {
                            items(uiState.data, key = { it.booking_id }) { booking ->
                                KartuTransaksi(
                                    booking = booking,
                                    onKlik = {
                                        transaksiDipilih = booking
                                        viewModel.muatDetail(booking.booking_id)
                                    }
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> TampilanError(
                    pesan = uiState.pesan.teks(),
                    onCobaLagi = { viewModel.muatTransaksi() }
                )
                else -> TampilanLoading()
            }
        }
    }

    // DatePicker filter tanggal (boleh tanggal yang sudah lewat)
    if (tampilDatePicker) {
        DialogPilihTanggal(
            tanggalAwal = viewModel.filterTanggal,
            onPilih = { viewModel.pilihFilterTanggal(it) },
            onTutup = { tampilDatePicker = false },
            batasiKunjungan = false
        )
    }

    // Dialog detail transaksi (hanya dibaca)
    transaksiDipilih?.let { booking ->
        DialogDetailTransaksi(
            pemesan = booking.user?.nama ?: booking.user?.email.orEmpty(),
            detailState = viewModel.detailUiState,
            onTutup = { transaksiDipilih = null }
        )
    }
}


@Composable
private fun KartuTransaksi(booking: Booking, onKlik: () -> Unit) {
    KartuTixZoo(onClick = onKlik) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            // Nomor pesanan + total harga
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.format_pesanan, booking.booking_id),
                    style = MaterialTheme.typography.titleMedium,
                    color = TeksGelap,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = FormatUtils.rupiah(booking.total_harga, stringResource(R.string.prefix_rupiah)),
                    style = MaterialTheme.typography.titleMedium,
                    color = HijauTua
                )
            }

            // Pemesan
            Text(
                text = stringResource(
                    R.string.format_pemesan,
                    booking.user?.nama ?: booking.user?.email.orEmpty()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = Coklat
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

            // Tanggal kunjungan
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = TeksAbu,
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_kecil))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.jarak_kecil)))
                Text(
                    text = DateUtils.keFormatTampil(booking.tanggal_kunjungan),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TeksAbu
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Status pembayaran & status pesanan
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil))) {
                BadgeStatus(status = booking.status_pembayaran)
                BadgeStatus(status = booking.status_pesanan)
            }
        }
    }
}

// Dialog detail transaksi: pemesan, ringkasan pesanan, status pesanan
@Composable
private fun DialogDetailTransaksi(
    pemesan: String,
    detailState: UiState<Booking>,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = {
            Text(
                text = stringResource(R.string.judul_detail_pesanan),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.format_pemesan, pemesan),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Coklat
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                when (detailState) {
                    is UiState.Success -> {
                        RingkasanPesanan(booking = detailState.data)
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.label_status_pesanan),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TeksAbu,
                                modifier = Modifier.weight(1f)
                            )
                            BadgeStatus(status = detailState.data.status_pesanan)
                        }
                    }
                    is UiState.Error -> PesanError(pesan = detailState.pesan.teks())
                    else -> Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                        CircularProgressIndicator(color = HijauTua)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onTutup) {
                Text(text = stringResource(R.string.btn_kembali), color = HijauTua)
            }
        },
        containerColor = Krem
    )
}