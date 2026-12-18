package com.example.tixzoo.utils


import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    private const val FORMAT_API = "yyyy-MM-dd"

    // Format tanggal yang tampil di layar
    private const val FORMAT_TAMPIL = "EEEE, d MMMM yyyy"

    // Batas pemilihan tanggal kunjungan: hari ini sampai H+10
    const val MAKS_HARI = 10

    private val zonaUtc: TimeZone = TimeZone.getTimeZone("UTC")

    private val localeIndonesia: Locale = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()

    private fun formatApi() = SimpleDateFormat(FORMAT_API, Locale.ROOT).apply {
        timeZone = zonaUtc
        isLenient = false
    }

    private fun formatTampil() = SimpleDateFormat(FORMAT_TAMPIL, localeIndonesia).apply {
        timeZone = zonaUtc
    }

    // Tanggal lokal HP (hari ini + tambahHari) diubah ke milidetik UTC tengah malam
    private fun millisTanggalLokal(tambahHari: Int): Long {
        val lokal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, tambahHari)
        }
        return Calendar.getInstance(zonaUtc).apply {
            clear()
            set(
                lokal.get(Calendar.YEAR),
                lokal.get(Calendar.MONTH),
                lokal.get(Calendar.DAY_OF_MONTH)
            )
        }.timeInMillis
    }

    // Batas awal (hari ini) dan batas akhir (H+10)
    fun millisHariIni(): Long = millisTanggalLokal(0)
    fun millisBatasAkhir(): Long = millisTanggalLokal(MAKS_HARI)

    // Tanggal hari
    fun hariIni(): String = keFormatApi(millisHariIni())

    // Milidetik dari DatePicker -> "YYYY-MM-DD"
    fun keFormatApi(millis: Long): String = formatApi().format(Date(millis))

    // "YYYY-MM-DD" -> milidetik (null jika format salah)
    fun keMillis(tanggal: String): Long? = try {
        formatApi().parse(tanggal)?.time
    } catch (e: ParseException) {
        null
    }

    fun keFormatTampil(tanggal: String): String {
        val millis = keMillis(tanggal) ?: return tanggal
        return formatTampil().format(Date(millis))
    }

    // Validasi: tanggal berada di rentang hari ini sampai H+10
    fun dalamRentang(millis: Long): Boolean =
        millis in millisHariIni()..millisBatasAkhir()

    fun dalamRentang(tanggal: String): Boolean {
        val millis = keMillis(tanggal) ?: return false
        return dalamRentang(millis)
    }

    // Validasi: tanggal kunjungan sudah lewat (sebelum hari ini)
    fun sudahLewat(tanggal: String): Boolean {
        val millis = keMillis(tanggal) ?: return false
        return millis < millisHariIni()
    }
}

// Aturan DatePicker: hanya tanggal hari ini sampai H+10 yang bisa dipilih
@OptIn(ExperimentalMaterial3Api::class)
object TanggalKunjunganSelectable : SelectableDates {

    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        DateUtils.dalamRentang(utcTimeMillis)

    override fun isSelectableYear(year: Int): Boolean {
        val awal = Calendar.getInstance().get(Calendar.YEAR)
        val akhir = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, DateUtils.MAKS_HARI)
        }.get(Calendar.YEAR)
        return year in awal..akhir
    }
}