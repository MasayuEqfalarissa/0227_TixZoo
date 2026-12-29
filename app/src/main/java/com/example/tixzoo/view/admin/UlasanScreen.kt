package com.example.tixzoo.view.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Feedback
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.BintangRating
import com.example.tixzoo.view.IkonLogout
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.UlasanViewModel
import com.example.tixzoo.viewmodel.teks

// Halaman ulasan pengunjung
@Composable
fun UlasanScreen(
    viewModel: UlasanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            AppBarTixZoo(
                judul = stringResource(R.string.judul_ulasan),
                aksi = { IkonLogout() }
            )
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))) {

                Surface(
                    color = CoklatPucat,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(dimensionResource(R.dimen.padding_sedang))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = Coklat,
                            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_kecil))
                        )
                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_kecil)))
                        Text(
                            text = stringResource(R.string.info_ulasan_admin),
                            style = MaterialTheme.typography.bodySmall,
                            color = Coklat
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

                // Filter zona
                Text(
                    text = stringResource(R.string.label_filter_zona),
                    style = MaterialTheme.typography.titleSmall,
                    color = TeksGelap
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                ChipFilterZona(viewModel = viewModel)
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Daftar ulasan sesuai status
            when (val uiState = viewModel.ulasanUiState) {
                is UiState.Success -> {
                    if (uiState.data.isEmpty()) {
                        TampilanKosong(pesan = stringResource(R.string.ulasan_kosong))
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_layar),
                                end = dimensionResource(R.dimen.padding_layar),
                                bottom = dimensionResource(R.dimen.padding_layar)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item))
                        ) {
                            items(uiState.data, key = { it.feedback_id }) { ulasan ->
                                KartuUlasanAdmin(ulasan = ulasan)
                            }
                        }
                    }
                }
                is UiState.Error -> TampilanError(
                    pesan = uiState.pesan.teks(),
                    onCobaLagi = { viewModel.muatUlasan() }
                )
                else -> TampilanLoading()
            }
        }
    }
}


@Composable
private fun ChipFilterZona(viewModel: UlasanViewModel) {
    val warnaChip = FilterChipDefaults.filterChipColors(
        containerColor = Putih,
        selectedContainerColor = HijauTua,
        selectedLabelColor = Putih
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil)),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        // Semua zona
        FilterChip(
            selected = viewModel.filterZonaId == null,
            onClick = { viewModel.pilihFilterZona(null) },
            label = { Text(text = stringResource(R.string.filter_semua)) },
            colors = warnaChip,
            modifier = Modifier.height(dimensionResource(R.dimen.tinggi_chip))
        )
        // Setiap zona
        val zonaState = viewModel.zonaUiState
        if (zonaState is UiState.Success) {
            zonaState.data.forEach { zona ->
                FilterChip(
                    selected = viewModel.filterZonaId == zona.zone_id,
                    onClick = { viewModel.pilihFilterZona(zona.zone_id) },
                    label = { Text(text = zona.nama_zona) },
                    colors = warnaChip,
                    modifier = Modifier.height(dimensionResource(R.dimen.tinggi_chip))
                )
            }
        }
    }
}


@Composable
private fun KartuUlasanAdmin(ulasan: Feedback) {
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ulasan.user?.nama.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        color = TeksGelap
                    )
                    Text(
                        text = ulasan.zone?.nama_zona.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Coklat
                    )
                }
                BintangRating(rating = ulasan.rating)
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Text(
                text = ulasan.komentar,
                style = MaterialTheme.typography.bodyMedium,
                color = TeksAbu
            )
        }
    }
}