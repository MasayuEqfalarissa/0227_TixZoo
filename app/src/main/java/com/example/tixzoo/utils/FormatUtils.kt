package com.example.tixzoo.utils


import androidx.annotation.DrawableRes
import com.example.tixzoo.R
import java.text.NumberFormat
import java.util.Locale

object FormatUtils {

    // pemisah ribuan memakai titik (50.000)
    private val localeIndonesia: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    // Kata kunci nama zona untuk memilih gambar dari drawable
    private const val KUNCI_AFRIKA = "afrika"
    private const val KUNCI_REPTIL = "reptil"
    private const val KUNCI_BURUNG = "burung"

    // Angka -> "50.000" (tanpa desimal)
    fun angka(nilai: Double): String =
        NumberFormat.getNumberInstance(localeIndonesia).apply {
            maximumFractionDigits = 0
        }.format(nilai)

    // Angka -> "Rp50.000" (prefix diambil dari strings.xml: R.string.prefix_rupiah)
    fun rupiah(nilai: Double, prefix: String): String = prefix + angka(nilai)

    @DrawableRes
    fun gambarZona(namaZona: String): Int {
        val nama = namaZona.lowercase(localeIndonesia)
        return when {
            nama.contains(KUNCI_AFRIKA) -> R.drawable.zona_afrika
            nama.contains(KUNCI_REPTIL) -> R.drawable.zona_reptil
            nama.contains(KUNCI_BURUNG) -> R.drawable.zona_burung
            else -> R.drawable.zona_umum
        }
    }
}