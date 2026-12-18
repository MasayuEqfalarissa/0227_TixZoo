package com.example.tixzoo.view.pengunjung

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.KartuTixZoo

// Halaman informasi kontak layanan pelanggan
@Composable
fun KontakScreen(onKembali: () -> Unit) {
    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_kontak), onKembali = onKembali) },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_layar))
        ) {
            // Ikon layanan pelanggan
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_avatar_besar))
                    .background(HijauPucat, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.SupportAgent,
                    contentDescription = null,
                    tint = HijauTua,
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_tile))
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            // Keterangan
            Text(
                text = stringResource(R.string.deskripsi_kontak),
                style = MaterialTheme.typography.bodyMedium,
                color = TeksAbu,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

            // Daftar kontak
            KartuTixZoo {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
                    BarisKontak(
                        ikon = Icons.Filled.Phone,
                        label = stringResource(R.string.label_kontak_telepon),
                        isi = stringResource(R.string.isi_kontak_telepon)
                    )
                    HorizontalDivider(
                        color = GarisKrem,
                        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_sedang))
                    )
                    BarisKontak(
                        ikon = Icons.Filled.Email,
                        label = stringResource(R.string.label_kontak_email),
                        isi = stringResource(R.string.isi_kontak_email)
                    )
                    HorizontalDivider(
                        color = GarisKrem,
                        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_sedang))
                    )
                    BarisKontak(
                        ikon = Icons.Filled.Schedule,
                        label = stringResource(R.string.label_kontak_jam),
                        isi = stringResource(R.string.isi_kontak_jam)
                    )
                }
            }
        }
    }
}


@Composable
private fun BarisKontak(ikon: ImageVector, label: String, isi: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(dimensionResource(R.dimen.ukuran_avatar))
                .background(CoklatPucat, RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)))
        ) {
            Icon(imageVector = ikon, contentDescription = null, tint = Coklat)
        }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_sedang)))
        Column {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = TeksAbu)
            Text(text = isi, style = MaterialTheme.typography.titleSmall, color = TeksGelap)
        }
    }
}