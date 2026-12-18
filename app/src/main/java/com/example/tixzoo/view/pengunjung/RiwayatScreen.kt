package com.example.tixzoo.view.pengunjung

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.PesananViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman riwayat pesanan pengunjung
@Composable
fun RiwayatScreen(
    onKeDetail: (bookingId: Int) -> Unit,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) {
        viewModel.muatRiwayat()
    }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_riwayat)) },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (val uiState = viewModel.riwayatUiState) {
                is UiState.Success -> {
                    if (uiState.data.isEmpty()) {
                        TampilanKosong(pesan = stringResource(R.string.riwayat_kosong))
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(dimensionResource(R.dimen.padding_layar)),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item))
                        ) {
                            items(uiState.data, key = { it.booking_id }) { booking ->
                                KartuRiwayat(booking = booking, onKlik = { onKeDetail(booking.booking_id) })
                            }
                        }
                    }
                }
                is UiState.Error -> TampilanError(
                    pesan = uiState.pesan.teks(),
                    onCobaLagi = { viewModel.muatRiwayat() }
                )
                else -> TampilanLoading()
            }
        }
    }
}


@Composable
private fun KartuRiwayat(booking: Booking, onKlik: () -> Unit) {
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
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

            // Tanggal kunjungan
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = Coklat,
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