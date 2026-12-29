package com.example.tixzoo.view.pengunjung

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Feedback
import com.example.tixzoo.modeldata.Satwa
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.FormatUtils
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.BintangRating
import com.example.tixzoo.view.InputTeks
import com.example.tixzoo.view.JudulBagian
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanKosong
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.ZonaViewModel
import com.example.tixzoo.viewmodel.teks

private const val BARIS_ULASAN = 3

// Halaman detail zona, daftar satwa, dan ulasan
@Composable
fun ZonaDetailScreen(
    zoneId: Int,
    onKembali: () -> Unit,
    tampilkanFormUlasan: Boolean = true,
    viewModel: ZonaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val kirimUiState = viewModel.kirimUlasanUiState

    LaunchedEffect(zoneId) {
        viewModel.muatDetailZona(zoneId)
    }

    // Kirim ulasan berhasil
    val pesanBerhasil = (kirimUiState as? UiState.Success)?.pesan?.teks()
    LaunchedEffect(kirimUiState) {
        if (kirimUiState is UiState.Success) {
            pesanBerhasil?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            viewModel.hapusPesanUlasan()
        }
    }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_detail_zona), onKembali = onKembali) },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when (val detailState = viewModel.detailUiState) {
            is UiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(dimensionResource(R.dimen.padding_layar)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_section)),
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                ) {
                    // Gambar, nama, jam operasional, deskripsi, jadwal atraksi
                    item { InfoZona(zona = detailState.data) }

                    // Daftar satwa
                    item { JudulBagian(teks = stringResource(R.string.label_daftar_satwa)) }
                    if (detailState.data.satwa.isEmpty()) {
                        item { TampilanKosong(pesan = stringResource(R.string.satwa_kosong)) }
                    } else {
                        items(detailState.data.satwa, key = { it.satwa_id }) { satwa ->
                            KartuSatwa(satwa = satwa)
                        }
                    }

                    // Form rating & ulasan (hanya untuk pengunjung)
                    if (tampilkanFormUlasan) {
                        item {
                            FormUlasanZona(
                                rating = viewModel.formUlasan.rating,
                                komentar = viewModel.formUlasan.komentar,
                                onUbahRating = {
                                    viewModel.ubahFormUlasan(viewModel.formUlasan.copy(rating = it))
                                },
                                onUbahKomentar = {
                                    viewModel.ubahFormUlasan(viewModel.formUlasan.copy(komentar = it))
                                },
                                onKirim = { viewModel.kirimUlasan(zoneId) },
                                uiState = kirimUiState
                            )
                        }
                    }

                    // Daftar ulasan pengunjung
                    item { JudulBagian(teks = stringResource(R.string.judul_ulasan)) }
                    when (val ulasanState = viewModel.ulasanUiState) {
                        is UiState.Success -> {
                            if (ulasanState.data.isEmpty()) {
                                item { TampilanKosong(pesan = stringResource(R.string.ulasan_kosong)) }
                            } else {
                                items(ulasanState.data, key = { it.feedback_id }) { ulasan ->
                                    KartuUlasan(ulasan = ulasan)
                                }
                            }
                        }
                        is UiState.Error -> item {
                            PesanError(pesan = ulasanState.pesan.teks())
                        }
                        else -> item {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                                CircularProgressIndicator(color = HijauTua)
                            }
                        }
                    }
                }
            }
            is UiState.Error -> TampilanError(
                pesan = detailState.pesan.teks(),
                onCobaLagi = { viewModel.muatDetailZona(zoneId) },
                modifier = Modifier.padding(innerPadding)
            )
            else -> TampilanLoading(modifier = Modifier.padding(innerPadding))
        }
    }
}


@Composable
private fun InfoZona(zona: Zone) {
    Column {
        Image(
            painter = painterResource(FormatUtils.gambarZona(zona.nama_zona)),
            contentDescription = stringResource(R.string.cd_gambar_zona, zona.nama_zona),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_gambar_detail))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
        Text(
            text = zona.nama_zona,
            style = MaterialTheme.typography.headlineSmall,
            color = HijauTua
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

        // Jam operasional
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = Coklat,
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_kecil))
            )
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.jarak_kecil)))
            Text(
                text = stringResource(R.string.label_jam_operasional) + ": " + zona.jam_operasional,
                style = MaterialTheme.typography.bodyMedium,
                color = Coklat
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

        // Deskripsi
        JudulBagian(teks = stringResource(R.string.label_deskripsi))
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
        Text(text = zona.deskripsi, style = MaterialTheme.typography.bodyMedium, color = TeksGelap)
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

        // Jadwal atraksi
        JudulBagian(teks = stringResource(R.string.label_jadwal_atraksi))
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
        Text(
            text = zona.jadwal_atraksi?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.jadwal_atraksi_kosong),
            style = MaterialTheme.typography.bodyMedium,
            color = if (zona.jadwal_atraksi.isNullOrBlank()) TeksAbu else TeksGelap
        )
    }
}

// Kartu satu satwa
@Composable
private fun KartuSatwa(satwa: Satwa) {
    KartuTixZoo {
        Row(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_avatar))
                    .background(HijauPucat, CircleShape)
            ) {
                Icon(imageVector = Icons.Filled.Pets, contentDescription = null, tint = HijauTua)
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_sedang)))
            Column {
                Text(text = satwa.nama_satwa, style = MaterialTheme.typography.titleMedium, color = TeksGelap)
                Text(text = satwa.jenis_satwa, style = MaterialTheme.typography.bodySmall, color = Coklat)
                if (!satwa.deskripsi_satwa.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                    Text(
                        text = satwa.deskripsi_satwa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TeksAbu
                    )
                }
            }
        }
    }
}

// Form beri rating & ulasan
@Composable
private fun FormUlasanZona(
    rating: Int,
    komentar: String,
    onUbahRating: (Int) -> Unit,
    onUbahKomentar: (String) -> Unit,
    onKirim: () -> Unit,
    uiState: UiState<Feedback>
) {
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            JudulBagian(teks = stringResource(R.string.judul_beri_ulasan))
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Rating bintang
            Text(text = stringResource(R.string.label_rating), style = MaterialTheme.typography.titleSmall, color = TeksGelap)
            BintangRating(
                rating = rating,
                ukuran = dimensionResource(R.dimen.ukuran_bintang),
                onPilih = onUbahRating
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

            // Teks ulasan
            InputTeks(
                nilai = komentar,
                onUbah = onUbahKomentar,
                label = stringResource(R.string.label_tulis_ulasan),
                satuBaris = false,
                minBaris = BARIS_ULASAN,
                aksiIme = ImeAction.Default
            )

            // Pesan error validasi
            if (uiState is UiState.Error) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                PesanError(pesan = uiState.pesan.teks())
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
            TombolUtama(
                teks = stringResource(R.string.btn_kirim),
                onClick = onKirim,
                sedangMemuat = uiState is UiState.Loading
            )
        }
    }
}

// Kartu satu ulasan
@Composable
private fun KartuUlasan(ulasan: Feedback) {
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Text(
                text = ulasan.user?.nama.orEmpty(),
                style = MaterialTheme.typography.titleSmall,
                color = TeksGelap
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            BintangRating(rating = ulasan.rating)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Text(text = ulasan.komentar, style = MaterialTheme.typography.bodyMedium, color = TeksAbu)
        }
    }
}