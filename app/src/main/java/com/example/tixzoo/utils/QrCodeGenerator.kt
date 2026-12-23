package com.example.tixzoo.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object QrCodeGenerator {

    private const val MARGIN_QR = 1

    private const val CHARSET = "UTF-8"

    // Mengubah teks qr_code menjadi gambar QR
    suspend fun buatQr(isiQr: String, ukuranPx: Int): Bitmap? = withContext(Dispatchers.Default) {
        try {
            val pengaturan = mapOf(
                EncodeHintType.MARGIN to MARGIN_QR,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.CHARACTER_SET to CHARSET
            )

            // ZXing membuat pola kotak hitam/putih
            val matriks = QRCodeWriter().encode(
                isiQr,
                BarcodeFormat.QR_CODE,
                ukuranPx,
                ukuranPx,
                pengaturan
            )

            // Setiap kotak diubah menjadi piksel hitam atau putih
            val lebar = matriks.width
            val tinggi = matriks.height
            val piksel = IntArray(lebar * tinggi) { indeks ->
                val x = indeks % lebar
                val y = indeks / lebar
                if (matriks[x, y]) Color.BLACK else Color.WHITE
            }

            // Susun piksel menjadi gambar Bitmap
            Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888).apply {
                setPixels(piksel, 0, lebar, 0, 0, lebar, tinggi)
            }
        } catch (e: WriterException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }
}