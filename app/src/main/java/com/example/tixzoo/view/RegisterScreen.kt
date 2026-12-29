package com.example.tixzoo.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.viewmodel.AuthViewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.UiState
import com.example.tixzoo.viewmodel.teks

// Halaman registrasi akun pengunjung
@Composable
fun RegisterScreen(
    onKeLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val form = viewModel.formRegister
    val uiState = viewModel.registerUiState

    // Pesan sukses
    val pesanBerhasil = (uiState as? UiState.Success)?.pesan?.teks()

    // Registrasi berhasil: tampilkan pesan, kosongkan form, pindah ke Login
    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            pesanBerhasil?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            viewModel.resetRegister()
            onKeLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Krem)
            .imePadding()
    ) {
        AppBarTixZoo(judul = "", onKembali = onKeLogin)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_layar))
        ) {
            LogoTixZoo(besar = true, tampilkanTagline = false)
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            // Judul
            Text(
                text = stringResource(R.string.judul_register),
                style = MaterialTheme.typography.headlineSmall,
                color = HijauTua,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))

            // Nama lengkap
            InputTeks(
                nilai = form.nama,
                onUbah = { viewModel.ubahFormRegister(form.copy(nama = it)) },
                label = stringResource(R.string.label_nama),
                hint = stringResource(R.string.hint_nama),
                ikonDepan = Icons.Filled.Person
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Email
            InputTeks(
                nilai = form.email,
                onUbah = { viewModel.ubahFormRegister(form.copy(email = it)) },
                label = stringResource(R.string.label_email),
                hint = stringResource(R.string.hint_email),
                jenisKeyboard = KeyboardType.Email,
                ikonDepan = Icons.Filled.Email
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

            // Nomor telepon (hanya angka, maksimal 15 digit)
            InputTeks(
                nilai = form.noTelepon,
                onUbah = { viewModel.ubahFormRegister(form.copy(noTelepon = it)) },
                label = stringResource(R.string.label_no_telepon),
                hint = stringResource(R.string.hint_no_telepon),
                bantuan = stringResource(R.string.bantuan_no_telepon),
                jenisKeyboard = KeyboardType.Phone,
                ikonDepan = Icons.Filled.Phone
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))

            // Password
            InputTeks(
                nilai = form.password,
                onUbah = { viewModel.ubahFormRegister(form.copy(password = it)) },
                label = stringResource(R.string.label_password),
                hint = stringResource(R.string.hint_password_register),
                bantuan = stringResource(R.string.bantuan_password),
                adalahPassword = true,
                ikonDepan = Icons.Filled.Lock,
                aksiIme = ImeAction.Done,
                onAksiIme = { viewModel.register() }
            )

            if (uiState is UiState.Error) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                PesanError(pesan = uiState.pesan.teks())
            }
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        }
        Column(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.padding_layar),
                end = dimensionResource(R.dimen.padding_layar),
                bottom = dimensionResource(R.dimen.padding_layar)
            )
        ) {
            TombolUtama(
                teks = stringResource(R.string.btn_daftar),
                onClick = { viewModel.register() },
                sedangMemuat = uiState is UiState.Loading
            )
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.sudah_punya_akun),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TeksAbu
                )
                TextButton(onClick = onKeLogin) {
                    Text(
                        text = stringResource(R.string.btn_ke_login),
                        style = MaterialTheme.typography.labelLarge,
                        color = Coklat
                    )
                }
            }
        }
    }
}