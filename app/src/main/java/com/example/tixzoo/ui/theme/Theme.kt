package com.example.tixzoo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Skema warna TixZoo
private val SkemaWarnaTixZoo = lightColorScheme(
    // Warna utama: hijau tua
    primary = HijauTua,
    onPrimary = Putih,
    primaryContainer = HijauPucat,
    onPrimaryContainer = HijauTua,

    // Warna kedua: coklat
    secondary = Coklat,
    onSecondary = Putih,
    secondaryContainer = CoklatPucat,
    onSecondaryContainer = Coklat,

    // Warna ketiga: kuning (bintang rating)
    tertiary = KuningBintang,
    onTertiary = TeksGelap,

    // Latar halaman & kartu
    background = Krem,
    onBackground = TeksGelap,
    surface = Putih,
    onSurface = TeksGelap,
    surfaceVariant = KremTua,
    onSurfaceVariant = TeksAbu,

    // Latar dialog, DatePicker, dan menu (supaya tidak keunguan)
    surfaceContainerLowest = Putih,
    surfaceContainerLow = Putih,
    surfaceContainer = Putih,
    surfaceContainerHigh = Putih,
    surfaceContainerHighest = KremTua,

    // Garis tepi
    outline = GarisKrem,
    outlineVariant = GarisKrem,

    // Error
    error = MerahError,
    onError = Putih,
    errorContainer = MerahPucat,
    onErrorContainer = MerahError
)

// Tema aplikasi TixZoo
@Composable
fun TixZooTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SkemaWarnaTixZoo,
        typography = Typography,
        content = content
    )
}