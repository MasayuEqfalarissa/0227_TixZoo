package com.example.tixzoo.view.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.InputTeks
import com.example.tixzoo.view.JudulBagian
import com.example.tixzoo.view.KartuTixZoo
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolBawah
import com.example.tixzoo.view.TombolKedua
import com.example.tixzoo.viewmodel.FormSatwa
import com.example.tixzoo.viewmodel.KelolaZonaViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

private const val BARIS_DESKRIPSI = 3
private const val BARIS_DESKRIPSI_SATWA = 2

// Halaman form tambah / ubah zona beserta daftar satwa
@Composable
fun FormZonaScreen(
    zoneId: Int?,
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: KelolaZonaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val simpanUiState = viewModel.simpanUiState
    val muatState = viewModel.muatFormUiState

    // Form disiapkan sekali saja
    var sudahDisiapkan by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(zoneId) {
        if (!sudahDisiapkan) {
            if (zoneId == null) viewModel.mulaiTambah() else viewModel.mulaiUbah(zoneId)
            sudahDisiapkan = true
        }
    }

    // Simpan berhasil
    val pesanBerhasil = (simpanUiState as? UiState.Success)?.pesan?.teks()
    LaunchedEffect(simpanUiState) {
        if (simpanUiState is UiState.Success) {
            pesanBerhasil?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            onTersimpan()
        }
    }

    Scaffold(
        topBar = {
            AppBarTixZoo(
                judul = stringResource(if (zoneId == null) R.string.judul_tambah_zona else R.string.judul_ubah_zona),
                onKembali = onKembali
            )
        },
        bottomBar = {
            if (muatState !is UiState.Loading && muatState !is UiState.Error) {
                TombolBawah(
                    teks = stringResource(R.string.btn_simpan),
                    onClick = { viewModel.simpan() },
                    sedangMemuat = simpanUiState is UiState.Loading
                )
            }
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        when (muatState) {
            // Mode ubah: data zona sedang dimuat / gagal dimuat
            is UiState.Loading -> TampilanLoading(modifier = Modifier.padding(innerPadding))
            is UiState.Error -> TampilanError(
                pesan = muatState.pesan.teks(),
                onCobaLagi = { zoneId?.let { viewModel.mulaiUbah(it) } },
                modifier = Modifier.padding(innerPadding)
            )
            else -> IsiFormZona(
                viewModel = viewModel,
                simpanUiState = simpanUiState,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun IsiFormZona(
    viewModel: KelolaZonaViewModel,
    simpanUiState: UiState<*>,
    modifier: Modifier = Modifier
) {
    val form = viewModel.formZona

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_layar))
    ) {
        // Data zona
        InputTeks(
            nilai = form.namaZona,
            onUbah = { viewModel.ubahForm(form.copy(namaZona = it)) },
            label = stringResource(R.string.label_nama_zona)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        InputTeks(
            nilai = form.deskripsi,
            onUbah = { viewModel.ubahForm(form.copy(deskripsi = it)) },
            label = stringResource(R.string.label_deskripsi),
            satuBaris = false,
            minBaris = BARIS_DESKRIPSI,
            aksiIme = ImeAction.Default
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        InputTeks(
            nilai = form.jamOperasional,
            onUbah = { viewModel.ubahForm(form.copy(jamOperasional = it)) },
            label = stringResource(R.string.label_jam_operasional),
            hint = stringResource(R.string.hint_jam_operasional)
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        InputTeks(
            nilai = form.jadwalAtraksi,
            onUbah = { viewModel.ubahForm(form.copy(jadwalAtraksi = it)) },
            label = stringResource(R.string.label_jadwal_atraksi),
            satuBaris = false,
            minBaris = BARIS_DESKRIPSI_SATWA,
            aksiIme = ImeAction.Default
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

        // Daftar satwa
        JudulBagian(teks = stringResource(R.string.label_daftar_satwa))
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        form.satwa.forEachIndexed { indeks, satwa ->
            KartuFormSatwa(
                nomor = indeks + 1,
                satwa = satwa,
                onUbah = { viewModel.ubahSatwa(indeks, it) },
                onHapus = { viewModel.hapusSatwa(indeks) }
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        }
        TombolKedua(
            teks = stringResource(R.string.btn_tambah_satwa),
            onClick = { viewModel.tambahSatwa() }
        )

        // Pesan error validasi
        if (simpanUiState is UiState.Error) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            PesanError(pesan = simpanUiState.pesan.teks())
        }
    }
}


@Composable
private fun KartuFormSatwa(
    nomor: Int,
    satwa: FormSatwa,
    onUbah: (FormSatwa) -> Unit,
    onHapus: () -> Unit
) {
    val judul = stringResource(R.string.format_satwa_ke, nomor)
    KartuTixZoo {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_kartu))) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleSmall,
                    color = Coklat,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onHapus) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.cd_hapus_item, judul),
                        tint = MerahError
                    )
                }
            }
            InputTeks(
                nilai = satwa.namaSatwa,
                onUbah = { onUbah(satwa.copy(namaSatwa = it)) },
                label = stringResource(R.string.label_nama_satwa)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            InputTeks(
                nilai = satwa.jenisSatwa,
                onUbah = { onUbah(satwa.copy(jenisSatwa = it)) },
                label = stringResource(R.string.label_jenis_satwa)
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            InputTeks(
                nilai = satwa.deskripsiSatwa,
                onUbah = { onUbah(satwa.copy(deskripsiSatwa = it)) },
                label = stringResource(R.string.label_deskripsi_satwa),
                satuBaris = false,
                minBaris = BARIS_DESKRIPSI_SATWA,
                aksiIme = ImeAction.Default
            )
        }
    }
}