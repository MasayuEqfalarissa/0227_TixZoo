package com.example.tixzoo.view.pengunjung

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.modeldata.Zone
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.FormatUtils
import com.example.tixzoo.view.IkonLogout
import com.example.tixzoo.view.JudulBagian
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.TombolKedua
import com.example.tixzoo.viewmodel.AuthViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.ZonaViewModel
import com.example.tixzoo.viewmodel.teks

private const val LEBAR_KARTU_ZONA = 0.62f

private const val TRANSPARAN_BANNER = 0.85f

private data class MenuBeranda(
    val label: Int,
    val ikon: ImageVector,
    val onKlik: () -> Unit
)

// Halaman beranda pengunjung
@Composable
fun HomePengunjungScreen(
    onKeZona: () -> Unit,
    onKeJenisTiket: () -> Unit,
    onKePesanTiket: () -> Unit,
    onKeRiwayat: () -> Unit,
    onKeKontak: () -> Unit,
    onKeDetailZona: (Int) -> Unit,
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory),
    zonaViewModel: ZonaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by authViewModel.statusSesi.collectAsState()

    // Daftar menu utama
    val daftarMenu = listOf(
        MenuBeranda(R.string.menu_zona, Icons.Filled.Pets, onKeZona),
        MenuBeranda(R.string.menu_jenis_tiket, Icons.Filled.ConfirmationNumber, onKeJenisTiket),
        MenuBeranda(R.string.menu_pesan_tiket, Icons.Filled.EventAvailable, onKePesanTiket),
        MenuBeranda(R.string.menu_riwayat, Icons.Filled.History, onKeRiwayat),
        MenuBeranda(R.string.menu_kontak, Icons.Filled.SupportAgent, onKeKontak)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Krem)
            .verticalScroll(rememberScrollState())
            .padding(vertical = dimensionResource(R.dimen.padding_layar))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.sapaan_beranda, statusSesi.nama.orEmpty()),
                    style = MaterialTheme.typography.titleLarge,
                    color = TeksGelap,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = Coklat
                )
            }
            IconButton(onClick = onKeKontak) {
                Icon(
                    imageVector = Icons.Filled.SupportAgent,
                    contentDescription = stringResource(R.string.cd_kontak),
                    tint = HijauTua
                )
            }
            IkonLogout()
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

        // Banner
        Box(
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.padding_layar))
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_banner))
                .clip(RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu)))
        ) {
            Image(
                painter = painterResource(R.drawable.zona_umum),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, HijauTua.copy(alpha = TRANSPARAN_BANNER))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(dimensionResource(R.dimen.padding_kartu))
            ) {
                Text(
                    text = stringResource(R.string.judul_hero),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Putih
                )
                Text(
                    text = stringResource(R.string.subjudul_hero),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Krem
                )
            }
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

        // Menu utama
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item)),
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            daftarMenu.chunked(2).forEach { baris ->
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item))) {
                    baris.forEach { menu ->
                        KartuMenu(menu = menu, modifier = Modifier.weight(1f))
                    }
                    if (baris.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

        // Daftar zona
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            JudulBagian(teks = stringResource(R.string.judul_zona), modifier = Modifier.weight(1f))
            TextButton(onClick = onKeZona) {
                Text(text = stringResource(R.string.lihat_semua), color = Coklat)
            }
        }
        when (val uiState = zonaViewModel.daftarZonaUiState) {
            is UiState.Success -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = dimensionResource(R.dimen.padding_layar)),
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item))
                ) {
                    items(uiState.data, key = { it.zone_id }) { zona ->
                        KartuZonaGeser(
                            zona = zona,
                            onKlik = { onKeDetailZona(zona.zone_id) },
                            modifier = Modifier.fillParentMaxWidth(LEBAR_KARTU_ZONA)
                        )
                    }
                }
            }
            is UiState.Error -> {
                Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_layar))) {
                    Text(
                        text = uiState.pesan.teks(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MerahError
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
                    TombolKedua(
                        teks = stringResource(R.string.btn_coba_lagi),
                        onClick = { zonaViewModel.muatDaftarZona() }
                    )
                }
            }
            else -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensionResource(R.dimen.padding_besar))
                ) {
                    CircularProgressIndicator(color = HijauTua)
                }
            }
        }
    }
}

// Kartu menu beranda
@Composable
private fun KartuMenu(menu: MenuBeranda, modifier: Modifier = Modifier) {
    KartuTixZoo(modifier = modifier, onClick = menu.onKlik) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_ikon_tile))
                    .background(HijauPucat, RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)))
            ) {
                Icon(imageVector = menu.ikon, contentDescription = null, tint = HijauTua)
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            Text(
                text = stringResource(menu.label),
                style = MaterialTheme.typography.titleSmall,
                color = TeksGelap
            )
        }
    }
}

// Kartu zona
@Composable
private fun KartuZonaGeser(zona: Zone, onKlik: () -> Unit, modifier: Modifier = Modifier) {
    KartuTixZoo(modifier = modifier, onClick = onKlik) {
        Image(
            painter = painterResource(FormatUtils.gambarZona(zona.nama_zona)),
            contentDescription = stringResource(R.string.cd_gambar_zona, zona.nama_zona),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_gambar_zona))
        )
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_sedang))) {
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
                color = TeksAbu,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}