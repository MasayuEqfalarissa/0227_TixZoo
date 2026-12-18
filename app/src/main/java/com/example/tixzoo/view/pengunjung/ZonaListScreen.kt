package com.example.tixzoo.view.pengunjung

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.FormatUtils
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.InputTeks
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.ZonaViewModel
import com.example.tixzoo.viewmodel.teks
private const val BARIS_DESKRIPSI = 2

@Composable
fun ZonaListScreen(
    onKeDetailZona: (Int) -> Unit,
    viewModel: ZonaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val pengaturFokus = LocalFocusManager.current

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_zona)) },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Kolom pencarian nama zona
            InputTeks(
                nilai = viewModel.kataKunci,
                onUbah = { viewModel.ubahKataKunci(it) },
                label = stringResource(R.string.hint_cari_zona),
                ikonDepan = Icons.Filled.Search,
                aksiIme = ImeAction.Search,
                onAksiIme = { pengaturFokus.clearFocus() },
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Daftar zona sesuai status
            when (val uiState = viewModel.daftarZonaUiState) {
                is UiState.Success -> {
                    if (uiState.data.isEmpty()) {
                        TampilanKosong(pesan = stringResource(R.string.zona_tidak_ditemukan))
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = dimensionResource(R.dimen.padding_layar),
                                end = dimensionResource(R.dimen.padding_layar),
                                bottom = dimensionResource(R.dimen.padding_layar)
                            ),
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item))
                        ) {
                            items(uiState.data, key = { it.zone_id }) { zona ->
                                KartuZona(zona = zona, onKlik = { onKeDetailZona(zona.zone_id) })
                            }
                        }
                    }
                }
                is UiState.Error -> TampilanError(
                    pesan = uiState.pesan.teks(),
                    onCobaLagi = { viewModel.muatDaftarZona() }
                )
                else -> TampilanLoading()
            }
        }
    }
}

// Kartu zona
@Composable
private fun KartuZona(zona: Zone, onKlik: () -> Unit) {
    KartuTixZoo(onClick = onKlik) {
        Image(
            painter = painterResource(FormatUtils.gambarZona(zona.nama_zona)),
            contentDescription = stringResource(R.string.cd_gambar_zona, zona.nama_zona),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_gambar_zona))
        )
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Text(
                text = zona.nama_zona,
                style = MaterialTheme.typography.titleMedium,
                color = TeksGelap
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = Coklat,
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_kecil))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.jarak_kecil)))
                Text(
                    text = zona.jam_operasional,
                    style = MaterialTheme.typography.bodySmall,
                    color = Coklat
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Text(
                text = zona.deskripsi,
                style = MaterialTheme.typography.bodyMedium,
                color = TeksAbu,
                maxLines = BARIS_DESKRIPSI,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}