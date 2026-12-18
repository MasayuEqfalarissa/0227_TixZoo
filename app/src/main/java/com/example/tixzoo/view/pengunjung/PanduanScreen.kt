package com.example.tixzoo.view.pengunjung

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.TombolUtama
import com.example.tixzoo.viewmodel.AuthViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel


private const val LANGKAH_SELAMAT_DATANG = 0
private const val LANGKAH_PANDUAN_1 = 1
private const val LANGKAH_PANDUAN_2 = 2
private const val JUMLAH_LANGKAH_PANDUAN = 2

// Selamat datang + panduan penggunaan saat pertama kali membuka aplikasi
@Composable
fun PanduanScreen(
    onSelesai: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var langkah by rememberSaveable { mutableIntStateOf(LANGKAH_SELAMAT_DATANG) }

    // Panduan ditandai sudah dilihat, lalu pindah ke halaman Login
    val selesai = {
        viewModel.tandaiPanduanDilihat()
        onSelesai()
    }

    // Tombol Back HP: kembali ke langkah sebelumnya
    BackHandler(enabled = langkah > LANGKAH_SELAMAT_DATANG) {
        langkah -= 1
    }

    if (langkah == LANGKAH_SELAMAT_DATANG) {
        HalamanSelamatDatang(onMulai = { langkah = LANGKAH_PANDUAN_1 })
    } else {
        HalamanPanduan(
            langkah = langkah,
            onLanjut = {
                if (langkah == LANGKAH_PANDUAN_2) selesai() else langkah += 1
            },
            onLewati = selesai
        )
    }
}

@Composable
private fun HalamanSelamatDatang(onMulai: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Krem)
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_layar))
    ) {
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))
        Image(
            painter = painterResource(R.drawable.selamat_datang),
            contentDescription = stringResource(R.string.cd_gambar_selamat_datang),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_gambar_panduan))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))
        Text(
            text = stringResource(R.string.judul_hero),
            style = MaterialTheme.typography.headlineSmall,
            color = HijauTua,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
        Text(
            text = stringResource(R.string.subjudul_hero),
            style = MaterialTheme.typography.bodyLarge,
            color = TeksAbu,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
        Text(
            text = stringResource(R.string.tagline),
            style = MaterialTheme.typography.titleSmall,
            color = Coklat,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))
        TombolUtama(
            teks = stringResource(R.string.btn_mulai_sekarang),
            onClick = onMulai
        )
    }
}


@Composable
private fun HalamanPanduan(
    langkah: Int,
    onLanjut: () -> Unit,
    onLewati: () -> Unit
) {
    val ikon: ImageVector
    val judul: String
    val poin: List<String>
    if (langkah == LANGKAH_PANDUAN_1) {
        ikon = Icons.Filled.Pets
        judul = stringResource(R.string.judul_panduan_1)
        poin = listOf(stringResource(R.string.panduan_1), stringResource(R.string.panduan_2))
    } else {
        ikon = Icons.Filled.ConfirmationNumber
        judul = stringResource(R.string.judul_panduan_2)
        poin = listOf(stringResource(R.string.panduan_3), stringResource(R.string.panduan_4))
    }
    val nomorAwal = (langkah - 1) * poin.size + 1

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Krem)
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_layar))
    ) {
        // Judul halaman
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.judul_panduan),
                style = MaterialTheme.typography.titleLarge,
                color = TeksGelap,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onLewati) {
                Text(text = stringResource(R.string.btn_lewati), color = Coklat)
            }
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

        // Ikon langkah
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(dimensionResource(R.dimen.ukuran_avatar_besar))
                .background(HijauPucat, CircleShape)
        ) {
            Icon(
                imageVector = ikon,
                contentDescription = null,
                tint = HijauTua,
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_tile))
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
        Text(
            text = judul,
            style = MaterialTheme.typography.headlineSmall,
            color = HijauTua,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

        // Poin-poin panduan
        poin.forEachIndexed { indeks, isi ->
            PoinPanduan(nomor = nomorAwal + indeks, isi = isi)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))
        PenandaLangkah(langkahAktif = langkah)
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

        TombolUtama(
            teks = stringResource(
                if (langkah == LANGKAH_PANDUAN_2) R.string.btn_mulai_sekarang else R.string.btn_lanjut
            ),
            onClick = onLanjut
        )
    }
}


@Composable
private fun PoinPanduan(nomor: Int, isi: String) {
    KartuTixZoo {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_avatar))
                    .background(Coklat, CircleShape)
            ) {
                Text(
                    text = nomor.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Putih
                )
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_sedang)))
            Text(
                text = isi,
                style = MaterialTheme.typography.bodyMedium,
                color = TeksGelap
            )
        }
    }
}


@Composable
private fun PenandaLangkah(langkahAktif: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil))) {
        for (langkah in 1..JUMLAH_LANGKAH_PANDUAN) {
            val aktif = langkah == langkahAktif
            Box(
                modifier = Modifier
                    .height(dimensionResource(R.dimen.tinggi_progress))
                    .width(
                        if (aktif) dimensionResource(R.dimen.jarak_besar)
                        else dimensionResource(R.dimen.tinggi_progress)
                    )
                    .background(
                        color = if (aktif) HijauTua else GarisKrem,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.tinggi_progress))
                    )
            )
        }
    }
}