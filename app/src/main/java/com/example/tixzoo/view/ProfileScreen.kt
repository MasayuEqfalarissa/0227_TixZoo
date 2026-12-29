package com.example.tixzoo.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.viewmodel.AuthViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.ProfilViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman ubah profil sesuai role dan logout
@Composable
fun ProfileScreen(
    onLogoutBerhasil: () -> Unit,
    onKembali: (() -> Unit)? = null,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val role by viewModel.role.collectAsState()
    val nama by viewModel.nama.collectAsState()
    val email by viewModel.email.collectAsState()
    val form = viewModel.formProfil
    val uiState = viewModel.profilUiState
    val logoutUiState = viewModel.logoutUiState
    val adalahAdmin = role == AuthViewModel.ROLE_ADMIN

    // Dialog konfirmasi logout
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    // Pesan sukses dari backend
    val pesanBerhasil = (uiState as? UiState.Success)?.pesan?.teks()

    // Simpan profil berhasil: tampilkan pesan
    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            pesanBerhasil?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            viewModel.hapusPesan()
        }
    }

    // Logout selesai: kembali ke halaman login
    LaunchedEffect(logoutUiState) {
        if (logoutUiState is UiState.Success) onLogoutBerhasil()
    }

    Scaffold(
        topBar = { AppBarTixZoo(judul = stringResource(R.string.judul_profil), onKembali = onKembali) },
        bottomBar = {
            // Tombol simpan (atas) dan logout (bawah), diam di bagian bawah layar
            Column(
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_item)),
                modifier = Modifier
                    .imePadding()
                    .padding(
                        horizontal = dimensionResource(R.dimen.padding_layar),
                        vertical = dimensionResource(R.dimen.padding_sedang)
                    )
            ) {
                TombolUtama(
                    teks = stringResource(R.string.btn_simpan),
                    onClick = { viewModel.simpanProfil() },
                    sedangMemuat = uiState is UiState.Loading
                )
                TombolKedua(
                    teks = stringResource(R.string.btn_logout),
                    onClick = { tampilDialogLogout = true },
                    sedangMemuat = logoutUiState is UiState.Loading,
                    warna = MerahError
                )
            }
        },
        containerColor = Krem,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            // Info akun
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(dimensionResource(R.dimen.ukuran_avatar_besar))
                    .background(HijauPucat, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = HijauTua,
                    modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_tile))
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
            Text(
                text = nama ?: email.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                color = TeksGelap,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.format_info_akun, role.orEmpty(), email.orEmpty()),
                style = MaterialTheme.typography.bodyMedium,
                color = TeksAbu,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
            Text(
                text = stringResource(
                    if (adalahAdmin) R.string.info_profil_admin else R.string.info_profil_pengunjung
                ),
                style = MaterialTheme.typography.bodySmall,
                color = Coklat,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CoklatPucat, MaterialTheme.shapes.medium)
                    .padding(dimensionResource(R.dimen.padding_sedang))
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            if (adalahAdmin) {
                // Admin: email
                InputTeks(
                    nilai = form.email,
                    onUbah = { viewModel.ubahForm(form.copy(email = it)) },
                    label = stringResource(R.string.label_email),
                    hint = stringResource(R.string.hint_password_baru),
                    jenisKeyboard = KeyboardType.Email,
                    ikonDepan = Icons.Filled.Email
                )
            } else {
                // Pengunjung: nama & nomor telepon
                InputTeks(
                    nilai = form.nama,
                    onUbah = { viewModel.ubahForm(form.copy(nama = it)) },
                    label = stringResource(R.string.label_nama),
                    hint = stringResource(R.string.hint_password_baru),
                    ikonDepan = Icons.Filled.Person
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                InputTeks(
                    nilai = form.noTelepon,
                    onUbah = { viewModel.ubahForm(form.copy(noTelepon = it)) },
                    label = stringResource(R.string.label_no_telepon),
                    hint = stringResource(R.string.hint_password_baru),
                    bantuan = stringResource(R.string.bantuan_no_telepon),
                    jenisKeyboard = KeyboardType.Phone,
                    ikonDepan = Icons.Filled.Phone
                )
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Password baru
            InputTeks(
                nilai = form.password,
                onUbah = { viewModel.ubahForm(form.copy(password = it)) },
                label = stringResource(R.string.label_password_baru),
                hint = stringResource(R.string.hint_password_baru),
                bantuan = stringResource(R.string.bantuan_password),
                adalahPassword = true,
                ikonDepan = Icons.Filled.Lock,
                aksiIme = ImeAction.Done,
                onAksiIme = { viewModel.simpanProfil() }
            )
            // Pesan error validasi
            if (uiState is UiState.Error) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                PesanError(pesan = uiState.pesan.teks())
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        }
    }

    // Konfirmasi logout
    if (tampilDialogLogout) {
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_konfirmasi_logout),
            pesan = stringResource(R.string.pesan_konfirmasi_logout),
            onYa = {
                tampilDialogLogout = false
                viewModel.logout()
            },
            onBatal = { tampilDialogLogout = false },
            warnaYa = MerahError
        )
    }
}