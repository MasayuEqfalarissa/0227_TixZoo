package com.example.tixzoo.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

// Halaman login pengunjung & admin
@Composable
fun LoginScreen(
    onLoginBerhasil: (role: String) -> Unit,
    onKeRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val form = viewModel.formLogin
    val uiState = viewModel.loginUiState

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success) {
            val role = uiState.data.user.role
            viewModel.resetLogin()
            onLoginBerhasil(role)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Krem)
            .imePadding()
            .padding(dimensionResource(R.dimen.padding_layar))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
            ) {
                LogoTixZoo(besar = true)
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

                // Judul
                Text(
                    text = stringResource(R.string.judul_login),
                    style = MaterialTheme.typography.headlineSmall,
                    color = HijauTua,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.subjudul_login),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TeksAbu,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_besar)))

                // Email
                InputTeks(
                    nilai = form.email,
                    onUbah = { viewModel.ubahFormLogin(form.copy(email = it)) },
                    label = stringResource(R.string.label_email),
                    hint = stringResource(R.string.hint_email),
                    jenisKeyboard = KeyboardType.Email,
                    ikonDepan = Icons.Filled.Email
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))

                // Password
                InputTeks(
                    nilai = form.password,
                    onUbah = { viewModel.ubahFormLogin(form.copy(password = it)) },
                    label = stringResource(R.string.label_password),
                    hint = stringResource(R.string.hint_password_login),
                    adalahPassword = true,
                    ikonDepan = Icons.Filled.Lock,
                    aksiIme = ImeAction.Done,
                    onAksiIme = { viewModel.login() }
                )

                // Pesan error validasi
                if (uiState is UiState.Error) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
                    PesanError(pesan = uiState.pesan.teks())
                }
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        TombolUtama(
            teks = stringResource(R.string.btn_login),
            onClick = { viewModel.login() },
            sedangMemuat = uiState is UiState.Loading
        )
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.belum_punya_akun),
                style = MaterialTheme.typography.bodyMedium,
                color = TeksAbu
            )
            TextButton(onClick = onKeRegister) {
                Text(
                    text = stringResource(R.string.btn_ke_register),
                    style = MaterialTheme.typography.labelLarge,
                    color = Coklat
                )
            }
        }
    }
}