package com.example.tixzoo.view.admin

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.FormatUtils
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.DialogKonfirmasi
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.viewmodel.KelolaZonaViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import com.example.tixzoo.view.InputTeks

// Halaman manajemen zona (admin)
@Composable
fun KelolaZonaScreen(
    onTambahZona: () -> Unit,
    onUbahZona: (zoneId: Int) -> Unit,
    onLihatZona: (zoneId: Int) -> Unit,
    viewModel: KelolaZonaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val hapusUiState = viewModel.hapusUiState
    val pengaturFokus = LocalFocusManager.current
    var zonaDihapus by remember { mutableStateOf<Zone?>(null) }

    LaunchedEffect(Unit) {
        viewModel.muatDaftarZona()
    }

    // Hasil hapus zona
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
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_manajemen_zona)) },
        bottomBar = {
            // Tombol tambah zona
            TombolUtama(
                teks = stringResource(R.string.btn_tambah_zona),
                onClick = onTambahZona,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.padding_layar),
                    vertical = dimensionResource(R.dimen.padding_sedang)
                )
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
                                KartuKelolaZona(
                                    zona = zona,
                                    onLihat = { onLihatZona(zona.zone_id) },
                                    onUbah = { onUbahZona(zona.zone_id) },
                                    onHapus = { zonaDihapus = zona }
                                )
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

    // Konfirmasi hapus zona
    zonaDihapus?.let { zona ->
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_konfirmasi_hapus_zona),
            pesan = stringResource(R.string.pesan_konfirmasi_hapus_zona),
            onYa = {
                zonaDihapus = null
                viewModel.hapus(zona.zone_id)
            },
            onBatal = { zonaDihapus = null },
            warnaYa = MerahError
        )
    }
}


@Composable
private fun KartuKelolaZona(zona: Zone, onLihat: () -> Unit, onUbah: () -> Unit, onHapus: () -> Unit) {
    KartuTixZoo(onClick = onLihat) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_sedang))
        ) {
            Image(
                painter = painterResource(FormatUtils.gambarZona(zona.nama_zona)),
                contentDescription = stringResource(R.string.cd_gambar_zona, zona.nama_zona),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_thumbnail_admin))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_sedang)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = zona.nama_zona,
                    style = MaterialTheme.typography.titleMedium,
                    color = TeksGelap,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = zona.jam_operasional,
                    style = MaterialTheme.typography.bodySmall,
                    color = Coklat
                )
                Text(
                    text = zona.deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = TeksAbu,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Tombol ubah & hapus
            IconButton(onClick = onUbah) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.cd_ubah_item, zona.nama_zona),
                    tint = HijauTua
                )
            }
            IconButton(onClick = onHapus) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_hapus_item, zona.nama_zona),
                    tint = MerahError
                )
            }
        }
    }
}