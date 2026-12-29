package com.example.tixzoo.view.admin

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.view.AppBarTixZoo
import com.example.tixzoo.view.InputTeks
import com.example.tixzoo.view.PesanError
import com.example.tixzoo.view.TampilanError
import com.example.tixzoo.view.TampilanLoading
import com.example.tixzoo.view.TombolBawah
import com.example.tixzoo.view.namaJenisTiket
import com.example.tixzoo.viewmodel.KelolaTiketViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman form tambah / ubah tiket
@Composable
fun FormTiketScreen(
    ticketId: Int?,
    onKembali: () -> Unit,
    onTersimpan: () -> Unit,
    viewModel: KelolaTiketViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val simpanUiState = viewModel.simpanUiState
    val muatState = viewModel.muatFormUiState
    val modeUbah = ticketId != null

    // Form disiapkan sekali saja
    var sudahDisiapkan by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(ticketId) {
        if (!sudahDisiapkan) {
            if (ticketId == null) viewModel.mulaiTambah() else viewModel.mulaiUbahDariId(ticketId)
            sudahDisiapkan = true
        }
    }

    // Mode tambah: pilih otomatis jenis tiket pertama yang belum terdaftar
    val jenisTersedia = viewModel.jenisTersedia
    LaunchedEffect(jenisTersedia) {
        if (!modeUbah && viewModel.formTiket.jenisTiket.isBlank() && jenisTersedia.isNotEmpty()) {
            viewModel.ubahForm(viewModel.formTiket.copy(jenisTiket = jenisTersedia.first()))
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
                judul = stringResource(if (modeUbah) R.string.judul_ubah_tiket else R.string.judul_tambah_tiket),
                onKembali = onKembali
            )
        },
        bottomBar = {
            // Tombol simpan di bawah (tampil saat form siap diisi)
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
            is UiState.Loading -> TampilanLoading(modifier = Modifier.padding(innerPadding))
            is UiState.Error -> TampilanError(
                pesan = muatState.pesan.teks(),
                onCobaLagi = { ticketId?.let { viewModel.mulaiUbahDariId(it) } },
                modifier = Modifier.padding(innerPadding)
            )
            // Mode tambah (Idle) atau data tiket sudah dimuat (Success)
            else -> IsiFormTiket(
                viewModel = viewModel,
                modeUbah = modeUbah,
                jenisTersedia = jenisTersedia,
                simpanUiState = simpanUiState,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun IsiFormTiket(
    viewModel: KelolaTiketViewModel,
    modeUbah: Boolean,
    jenisTersedia: List<String>,
    simpanUiState: UiState<*>,
    modifier: Modifier = Modifier
) {
    val form = viewModel.formTiket

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_layar))
    ) {
        if (modeUbah) {
            // Mode ubah: jenis tiket dikunci
            InputTeks(
                nilai = namaJenisTiket(form.jenisTiket),
                onUbah = {},
                label = stringResource(R.string.label_jenis_tiket),
                ikonDepan = Icons.Filled.ConfirmationNumber,
                aktif = false
            )
        } else {
            // Mode tambah: pilih jenis tiket yang belum terdaftar
            Text(
                text = stringResource(R.string.label_jenis_tiket),
                style = MaterialTheme.typography.titleSmall,
                color = TeksGelap
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_kecil))) {
                jenisTersedia.forEach { jenis ->
                    FilterChip(
                        selected = form.jenisTiket == jenis,
                        onClick = { viewModel.ubahForm(form.copy(jenisTiket = jenis)) },
                        label = { Text(text = namaJenisTiket(jenis)) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Putih,
                            selectedContainerColor = HijauTua,
                            selectedLabelColor = Putih
                        ),
                        modifier = Modifier.height(dimensionResource(R.dimen.tinggi_chip))
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

        // Harga (angka)
        InputTeks(
            nilai = form.harga,
            onUbah = { viewModel.ubahForm(form.copy(harga = it)) },
            label = stringResource(R.string.label_harga),
            hint = stringResource(R.string.prefix_rupiah),
            jenisKeyboard = KeyboardType.Number,
            ikonDepan = Icons.Filled.Payments
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

        // Kuota harian (angka)
        InputTeks(
            nilai = form.kuotaHarian,
            onUbah = { viewModel.ubahForm(form.copy(kuotaHarian = it)) },
            label = stringResource(R.string.label_kuota_harian),
            jenisKeyboard = KeyboardType.Number,
            ikonDepan = Icons.Filled.Groups,
            aksiIme = ImeAction.Done,
            onAksiIme = { viewModel.simpan() }
        )

        // Pesan error validasi
        if (simpanUiState is UiState.Error) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            PesanError(pesan = simpanUiState.pesan.teks())
        }
    }
}