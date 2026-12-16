package com.example.tixzoo.repositori

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class QrFileStorage(private val context: Context) {

    // Folder penyimpanan e-ticket di memori internal aplikasi
    private val folderQr: File
        get() = File(context.filesDir, NAMA_FOLDER).apply {
            if (!exists()) mkdirs()
        }

    private fun fileQr(bookingId: Int): File =
        File(folderQr, AWALAN_FILE + bookingId + EKSTENSI)

    // Menyimpan gambar QR e-ticket ke file
    suspend fun simpanQr(bookingId: Int, gambar: Bitmap): File = withContext(Dispatchers.IO) {
        val file = fileQr(bookingId)
        FileOutputStream(file).use { output ->
            gambar.compress(Bitmap.CompressFormat.PNG, KUALITAS, output)
        }
        file
    }

    // Membaca gambar QR dari file (null jika belum tersimpan)
    suspend fun ambilQr(bookingId: Int): Bitmap? = withContext(Dispatchers.IO) {
        val file = fileQr(bookingId)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }

    // Menghapus QR satu pesanan (saat pesanan dibatalkan)
    suspend fun hapusQr(bookingId: Int) = withContext(Dispatchers.IO) {
        fileQr(bookingId).delete()
    }

    // Menghapus semua QR (saat logout)
    suspend fun hapusSemuaQr() = withContext(Dispatchers.IO) {
        folderQr.listFiles()?.forEach { it.delete() }
    }

    companion object {
        private const val NAMA_FOLDER = "eticket"
        private const val AWALAN_FILE = "eticket_"
        private const val EKSTENSI = ".png"
        private const val KUALITAS = 100
    }
}