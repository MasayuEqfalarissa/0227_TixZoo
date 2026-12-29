package com.example.tixzoo.view.admin

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.IkonLogout
import com.example.tixzoo.view.KartuTixZoo


private const val TRANSPARAN_BANNER = 0.85f

// Satu menu dashboard admin
private data class MenuAdmin(
    val judul: Int,
    val keterangan: Int,
    val ikon: ImageVector,
    val onKlik: () -> Unit
)

// Halaman dashboard admin
@Composable
fun HomeAdminScreen(
    onKeKelolaZona: () -> Unit,
    onKeKelolaTiket: () -> Unit,
    onKeTransaksi: () -> Unit,
    onKeUlasan: () -> Unit,
    onKeProfil: () -> Unit
) {
    // Daftar menu admin
    val daftarMenu = listOf(
        MenuAdmin(R.string.menu_manajemen_zona, R.string.desk_manajemen_zona, Icons.Filled.Pets, onKeKelolaZona),
        MenuAdmin(R.string.menu_manajemen_tiket, R.string.desk_manajemen_tiket, Icons.Filled.ConfirmationNumber, onKeKelolaTiket),
        MenuAdmin(R.string.menu_pantau_transaksi, R.string.desk_pantau_transaksi, Icons.AutoMirrored.Filled.ReceiptLong, onKeTransaksi),
        MenuAdmin(R.string.menu_ulasan, R.string.desk_ulasan, Icons.Filled.RateReview, onKeUlasan)
    )

    Scaffold(
        topBar = {
            AppBarTixZoo(
                judul = stringResource(R.string.judul_dashboard_admin),
                aksi = {
                    // Ikon profil admin
                    IconButton(onClick = onKeProfil) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = stringResource(R.string.cd_profil),
                            tint = HijauTua
                        )
                    }
                    // Ikon logout
                    IkonLogout()
                }
            )
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item)),
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_layar))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.tinggi_gambar_dashboard))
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
                        text = stringResource(R.string.sapaan_admin),
                        style = MaterialTheme.typography.titleLarge,
                        color = Putih
                    )
                    Text(
                        text = stringResource(R.string.info_dashboard_admin),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Krem
                    )
                }
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

            // Kartu menu
            daftarMenu.forEach { menu ->
                KartuMenuAdmin(menu = menu)
            }
        }
    }
}

// Kartu menu admin
@Composable
private fun KartuMenuAdmin(menu: MenuAdmin) {
    KartuTixZoo(onClick = menu.onKlik) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_ikon_tile_besar))
                    .background(HijauPucat, RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)))
            ) {
                Icon(imageVector = menu.ikon, contentDescription = null, tint = HijauTua)
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_kartu)))
            Column {
                Text(
                    text = stringResource(menu.judul),
                    style = MaterialTheme.typography.titleMedium,
                    color = TeksGelap
                )
                Text(
                    text = stringResource(menu.keterangan),
                    style = MaterialTheme.typography.bodySmall,
                    color = TeksAbu
                )
            }
        }
    }
}