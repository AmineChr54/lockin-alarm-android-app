package app.lockinalarm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.common.HybridBinarizer
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * QR codes as tags, for phones without NFC. A code's content is never kept as its ID: the tag ID is "qr:" plus a
 * hash of it, so the rest of the app treats it like any NFC tag.
 */
object Qr {
    const val PREFIX = "qr:"

    fun uid(content: String): String =
        PREFIX + MessageDigest.getInstance("SHA-256").digest(content.toByteArray()).take(16).joinToString("") { "%02x".format(it) }

    fun isQr(uid: String) = uid.startsWith(PREFIX)

    /** A new code nobody else has. */
    fun newCode(): String {
        val abc = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val r = SecureRandom()
        return "LOCKIN-" + (1..20).map { abc[r.nextInt(abc.length)] }.joinToString("")
    }

    fun cameraAllowed(ctx: Context) = ctx.checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private val hints = mapOf(DecodeHintType.TRY_HARDER to true, DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE))

    /** Reads a QR code from a camera frame's brightness plane, null if there is none. */
    fun decode(y: ByteArray, rowStride: Int, width: Int, height: Int): String? = try {
        QRCodeReader().decode(BinaryBitmap(HybridBinarizer(PlanarYUVLuminanceSource(y, rowStride, height, 0, 0, width, height, false))), hints)
            .text?.takeIf { it.isNotEmpty() }
    } catch (_: ReaderException) { null }

    /** A page to print: the code, big, with its name under it. */
    fun printable(content: String, name: String): Bitmap {
        val size = 1200
        val m = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 2))
        val b = Bitmap.createBitmap(size, size + 260, Bitmap.Config.ARGB_8888)
        b.eraseColor(Color.WHITE)
        val px = IntArray(size * size) { if (m[it % size, it / size]) Color.BLACK else Color.WHITE }
        b.setPixels(px, 0, size, 0, 0, size, size)
        val c = Canvas(b)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; textAlign = Paint.Align.CENTER }
        p.textSize = 72f; p.typeface = Typeface.DEFAULT_BOLD
        c.drawText(name, size / 2f, size + 90f, p)
        p.textSize = 40f; p.typeface = Typeface.DEFAULT
        c.drawText("Lock In Alarm: scan this to stop the alarm", size / 2f, size + 170f, p)
        return b
    }
}
