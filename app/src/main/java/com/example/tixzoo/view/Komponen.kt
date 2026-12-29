package com.example.tixzoo.view

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import com.example.tixzoo.R
import com.example.tixzoo.ui.theme.*
import com.example.tixzoo.utils.DateUtils
import com.example.tixzoo.utils.TanggalKunjunganSelectable
import com.example.tixzoo.viewmodel.PesananViewModel
import com.example.tixzoo.viewmodel.ZonaViewModel
import com.example.tixzoo.viewmodel.KelolaTiketViewModel
import androidx.compose.foundation.Image
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tixzoo.viewmodel.PenyediaViewModel
import com.example.tixzoo.viewmodel.ProfilViewModel
import com.example.tixzoo.viewmodel.UiState

private const val STATUS_TERSEDIA = "Tersedia"
private const val STATUS_KUOTA_HABIS = "Kuota Habis"

// Logo TixZoo
@Composable
fun LogoTixZoo(
    modifier: Modifier = Modifier,
    besar: Boolean = false,
    tampilkanTagline: Boolean = true
) {
    val teksTix = stringResource(R.string.logo_tix)
    val teksZoo = stringResource(R.string.logo_zoo)
    val tulisanLogo = buildAnnotatedString {
        withStyle(SpanStyle(color = HijauTua)) { append(teksTix) }
        withStyle(SpanStyle(color = Coklat)) { append(teksZoo) }
    }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (besar) {
            Image(
                painter = painterResource(R.drawable.logo_tixzoo),
                contentDescription = stringResource(R.string.cd_logo),
                modifier = Modifier.size(
                    width = dimensionResource(R.dimen.lebar_logo),
                    height = dimensionResource(R.dimen.tinggi_logo)
                )
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
            Text(text = tulisanLogo, style = MaterialTheme.typography.headlineMedium)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo_tixzoo),
                    contentDescription = stringResource(R.string.cd_logo),
                    modifier = Modifier.size(
                        width = dimensionResource(R.dimen.lebar_logo_kecil),
                        height = dimensionResource(R.dimen.tinggi_logo_kecil)
                    )
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_kecil)))
                Text(text = tulisanLogo, style = MaterialTheme.typography.headlineSmall)
            }
        }
        if (tampilkanTagline) {
            Text(
                text = stringResource(R.string.tagline),
                style = if (besar) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                color = TeksAbu
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarTixZoo(
    judul: String,
    onKembali: (() -> Unit)? = null,
    aksi: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(text = judul, style = MaterialTheme.typography.titleLarge, color = TeksGelap)
        },
        navigationIcon = {
            if (onKembali != null) {
                IconButton(onClick = onKembali) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_kembali),
                        tint = HijauTua
                    )
                }
            }
        },
        actions = aksi,
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}


@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sedangMemuat: Boolean = false,
    aktif: Boolean = true,
    warna: Color = MaterialTheme.colorScheme.primary
) {
    Button(
        onClick = onClick,
        enabled = aktif && !sedangMemuat,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_tombol)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_tombol)),
        colors = ButtonDefaults.buttonColors(containerColor = warna)
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon)),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = dimensionResource(R.dimen.garis_tebal)
            )
        } else {
            Text(text = teks, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun TombolKedua(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sedangMemuat: Boolean = false,
    aktif: Boolean = true,
    warna: Color = MaterialTheme.colorScheme.primary
) {
    OutlinedButton(
        onClick = onClick,
        enabled = aktif && !sedangMemuat,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_tombol)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_tombol)),
        border = BorderStroke(dimensionResource(R.dimen.garis_tipis), warna),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Putih, contentColor = warna)
    ) {
        if (sedangMemuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon)),
                color = warna,
                strokeWidth = dimensionResource(R.dimen.garis_tebal)
            )
        } else {
            Text(text = teks, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun TombolBawah(
    teks: String,
    onClick: () -> Unit,
    sedangMemuat: Boolean = false,
    aktif: Boolean = true
) {
    TombolUtama(
        teks = teks,
        onClick = onClick,
        sedangMemuat = sedangMemuat,
        aktif = aktif,
        modifier = Modifier
            .imePadding()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_layar),
                vertical = dimensionResource(R.dimen.padding_sedang)
            )
    )
}

// Kolom input teks
@Composable
fun InputTeks(
    nilai: String,
    onUbah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    bantuan: String? = null,
    jenisKeyboard: KeyboardType = KeyboardType.Text,
    adalahPassword: Boolean = false,
    aksiIme: ImeAction = ImeAction.Next,
    onAksiIme: (() -> Unit)? = null,
    ikonDepan: ImageVector? = null,
    satuBaris: Boolean = true,
    minBaris: Int = 1,
    aktif: Boolean = true
) {
    var terlihat by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(text = label) },
        placeholder = if (hint != null) {
            { Text(text = hint, color = TeksAbu) }
        } else null,
        supportingText = if (bantuan != null) {
            { Text(text = bantuan) }
        } else null,
        leadingIcon = if (ikonDepan != null) {
            { Icon(imageVector = ikonDepan, contentDescription = null, tint = HijauTua) }
        } else null,
        trailingIcon = if (adalahPassword) {
            {
                IconButton(onClick = { terlihat = !terlihat }) {
                    Icon(
                        imageVector = if (terlihat) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = stringResource(
                            if (terlihat) R.string.cd_sembunyikan_password else R.string.cd_tampilkan_password
                        ),
                        tint = TeksAbu
                    )
                }
            }
        } else null,
        visualTransformation = if (adalahPassword && !terlihat) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (adalahPassword) KeyboardType.Password else jenisKeyboard,
            imeAction = aksiIme
        ),
        keyboardActions = KeyboardActions(
            onDone = { onAksiIme?.invoke() },
            onSearch = { onAksiIme?.invoke() },
            onGo = { onAksiIme?.invoke() }
        ),
        singleLine = satuBaris,
        minLines = minBaris,
        enabled = aktif,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_input)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Putih,
            unfocusedContainerColor = Putih,
            disabledContainerColor = KremTua,
            focusedBorderColor = HijauTua,
            unfocusedBorderColor = GarisKrem,
            focusedLabelColor = HijauTua
        ),
        modifier = modifier.fillMaxWidth()
    )
}


@Composable
fun FieldTanggal(
    label: String,
    tanggal: String?,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    onHapus: (() -> Unit)? = null
) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.titleSmall, color = TeksGelap)
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_kecil)))
        Surface(
            onClick = onKlik,
            shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_input)),
            color = Putih,
            border = BorderStroke(dimensionResource(R.dimen.garis_tipis), GarisKrem),
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_input))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_kartu))
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_pilih_tanggal),
                    tint = HijauTua
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_sedang)))
                Text(
                    text = tanggal?.let { DateUtils.keFormatTampil(it) }
                        ?: stringResource(R.string.btn_pilih_tanggal),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (tanggal == null) TeksAbu else TeksGelap,
                    modifier = Modifier.weight(1f)
                )
                // Tombol hapus filter tanggal (khusus filter Admin)
                if (onHapus != null && tanggal != null) {
                    IconButton(onClick = onHapus) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_hapus_filter_tanggal),
                            tint = TeksAbu
                        )
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DialogPilihTanggal(
    tanggalAwal: String?,
    onPilih: (Long?) -> Unit,
    onTutup: () -> Unit,
    batasiKunjungan: Boolean = true
) {
    val stateDatePicker = rememberDatePickerState(
        initialSelectedDateMillis = tanggalAwal?.let { DateUtils.keMillis(it) },
        selectableDates = if (batasiKunjungan) TanggalKunjunganSelectable else DatePickerDefaults.AllDates
    )
    DatePickerDialog(
        onDismissRequest = onTutup,
        confirmButton = {
            TextButton(onClick = {
                onPilih(stateDatePicker.selectedDateMillis)
                onTutup()
            }) {
                Text(text = stringResource(R.string.btn_pilih))
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) {
                Text(text = stringResource(R.string.btn_batal))
            }
        },
        colors = DatePickerDefaults.colors(containerColor = Putih)
    ) {
        DatePicker(
            state = stateDatePicker,
            colors = DatePickerDefaults.colors(containerColor = Putih)
        )
    }
}

// Badge status
@Composable
fun BadgeStatus(status: String, modifier: Modifier = Modifier) {
    val (warnaLatar, warnaTeks) = when (status) {
        PesananViewModel.STATUS_LUNAS, STATUS_TERSEDIA -> LunasBg to LunasTeks
        PesananViewModel.STATUS_MENUNGGU -> MenungguBg to MenungguTeks
        PesananViewModel.STATUS_GAGAL, STATUS_KUOTA_HABIS -> GagalBg to GagalTeks
        PesananViewModel.STATUS_AKTIF -> AktifBg to AktifTeks
        PesananViewModel.STATUS_RESCHEDULE -> RescheduleBg to RescheduleTeks
        PesananViewModel.STATUS_DIBATALKAN -> DibatalkanBg to DibatalkanTeks
        else -> KremTua to TeksGelap
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(dimensionResource(R.dimen.tinggi_badge))
            .background(warnaLatar, RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)))
            .padding(horizontal = dimensionResource(R.dimen.padding_kecil))
    ) {
        Text(text = status, style = MaterialTheme.typography.labelMedium, color = warnaTeks)
    }
}

// Bintang rating
@Composable
fun BintangRating(
    rating: Int,
    modifier: Modifier = Modifier,
    ukuran: Dp = dimensionResource(R.dimen.ukuran_ikon_kecil),
    onPilih: ((Int) -> Unit)? = null
) {
    val deskripsi = stringResource(R.string.cd_rating, rating)
    val modifierBaris = if (onPilih == null) {
        modifier.clearAndSetSemantics { contentDescription = deskripsi }
    } else {
        modifier
    }
    Row(modifier = modifierBaris) {
        for (nilai in ZonaViewModel.RATING_MIN..ZonaViewModel.RATING_MAKS) {
            val terisi = nilai <= rating
            val ikon = if (terisi) Icons.Filled.Star else Icons.Filled.StarBorder
            val warna = if (terisi) KuningBintang else TeksAbu
            if (onPilih != null) {
                IconButton(onClick = { onPilih(nilai) }, modifier = Modifier.size(ukuran)) {
                    Icon(
                        imageVector = ikon,
                        contentDescription = stringResource(R.string.cd_bintang, nilai),
                        tint = warna,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Icon(imageVector = ikon, contentDescription = null, tint = warna, modifier = Modifier.size(ukuran))
            }
        }
    }
}

// Dialog konfirmasi Ya / Batal
@Composable
fun DialogKonfirmasi(
    judul: String,
    pesan: String,
    onYa: () -> Unit,
    onBatal: () -> Unit,
    warnaYa: Color = MaterialTheme.colorScheme.primary
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(text = judul, style = MaterialTheme.typography.titleLarge) },
        text = { Text(text = pesan, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onYa) {
                Text(text = stringResource(R.string.btn_ya), color = warnaYa)
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) {
                Text(text = stringResource(R.string.btn_batal), color = TeksAbu)
            }
        },
        containerColor = Putih,
        shape = RoundedCornerShape(dimensionResource(R.dimen.sudut_besar))
    )
}


@Composable
fun KartuTixZoo(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bentuk = RoundedCornerShape(dimensionResource(R.dimen.sudut_kartu))
    val garis = BorderStroke(dimensionResource(R.dimen.garis_tipis), GarisKrem)
    val warna = CardDefaults.cardColors(containerColor = Putih)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier.fillMaxWidth(), shape = bentuk, colors = warna, border = garis, content = content)
    } else {
        Card(modifier = modifier.fillMaxWidth(), shape = bentuk, colors = warna, border = garis, content = content)
    }
}

// Kotak pesan error validasi
@Composable
fun PesanError(pesan: String, modifier: Modifier = Modifier) {
    Text(
        text = pesan,
        style = MaterialTheme.typography.bodyMedium,
        color = MerahError,
        modifier = modifier
            .fillMaxWidth()
            .background(MerahPucat, RoundedCornerShape(dimensionResource(R.dimen.sudut_kecil)))
            .padding(dimensionResource(R.dimen.padding_sedang))
    )
}

// Tampilan saat data sedang dimuat
@Composable
fun TampilanLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = HijauTua)
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        Text(text = stringResource(R.string.memuat), style = MaterialTheme.typography.bodyMedium, color = TeksAbu)
    }
}

// Tampilan saat gagal memuat data + tombol Coba Lagi
@Composable
fun TampilanError(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_layar)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = MerahError,
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_tile))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyLarge,
            color = TeksGelap,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_section)))
        TombolKedua(teks = stringResource(R.string.btn_coba_lagi), onClick = onCobaLagi)
    }
}

// Tampilan saat data kosong
@Composable
fun TampilanKosong(pesan: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_besar)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.Inbox,
            contentDescription = null,
            tint = TeksAbu,
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_tile))
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.jarak_item)))
        Text(
            text = pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = TeksAbu,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun BarisInfo(label: String, nilai: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TeksAbu)
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.padding_sedang)))
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TeksGelap,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

@Composable
fun JudulBagian(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.titleMedium,
        color = HijauTua,
        modifier = modifier
    )
}


data class ItemNavigasi(
    @StringRes val label: Int,
    val ikon: ImageVector
)

// Navigasi bawah
@Composable
fun BarNavigasiBawah(
    daftarItem: List<ItemNavigasi>,
    indeksAktif: Int,
    onPilih: (Int) -> Unit
) {
    NavigationBar(containerColor = Putih) {
        daftarItem.forEachIndexed { indeks, item ->
            NavigationBarItem(
                selected = indeks == indeksAktif,
                onClick = { onPilih(indeks) },
                icon = { Icon(imageVector = item.ikon, contentDescription = null) },
                label = { Text(text = stringResource(item.label), style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Putih,
                    selectedTextColor = HijauTua,
                    indicatorColor = HijauTua,
                    unselectedIconColor = TeksAbu,
                    unselectedTextColor = TeksAbu
                )
            )
        }
    }
}

// Nama jenis tiket untuk ditampilkan ("Anak" -> "Tiket Anak", "Dewasa" -> "Tiket Dewasa")
@Composable
fun namaJenisTiket(jenis: String): String = when (jenis) {
    KelolaTiketViewModel.JENIS_ANAK -> stringResource(R.string.tiket_anak)
    KelolaTiketViewModel.JENIS_DEWASA -> stringResource(R.string.tiket_dewasa)
    else -> jenis
}

@Composable
fun IkonLogout(
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    var tampilDialog by rememberSaveable { mutableStateOf(false) }
    val sedangLogout = viewModel.logoutUiState is UiState.Loading

    IconButton(onClick = { tampilDialog = true }, enabled = !sedangLogout) {
        if (sedangLogout) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon)),
                color = MerahError,
                strokeWidth = dimensionResource(R.dimen.garis_tebal)
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = stringResource(R.string.btn_logout),
                tint = MerahError
            )
        }
    }

    // Konfirmasi logout
    if (tampilDialog) {
        DialogKonfirmasi(
            judul = stringResource(R.string.judul_konfirmasi_logout),
            pesan = stringResource(R.string.pesan_konfirmasi_logout),
            onYa = {
                tampilDialog = false
                viewModel.logout()
            },
            onBatal = { tampilDialog = false },
            warnaYa = MerahError
        )
    }
}