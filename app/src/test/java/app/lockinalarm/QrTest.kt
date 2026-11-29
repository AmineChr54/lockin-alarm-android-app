package app.lockinalarm

import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QrTest {
    /** A camera frame's brightness plane with the code in it; [pad] extra bytes per row, like real row strides. */
    private fun frame(content: String, size: Int = 480, pad: Int = 32): Pair<ByteArray, Int> {
        val m = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val stride = size + pad
        val y = ByteArray(stride * size) { i -> val x = i % stride; if (x >= size) 0 else if (m[x, i / stride]) 20 else 235.toByte() }
        return y to stride
    }

    @Test fun readsWhatItMade() {
        val code = Qr.newCode()
        val (y, stride) = frame(code)
        assertEquals(code, Qr.decode(y, stride, 480, 480))
    }

    @Test fun emptyFrameIsNothing() = assertNull(Qr.decode(ByteArray(480 * 480) { 128.toByte() }, 480, 480, 480))

    @Test fun idsAreStableAndDistinct() {
        assertEquals(Qr.uid("hello"), Qr.uid("hello"))
        assertNotEquals(Qr.uid("hello"), Qr.uid("hello "))
        assertTrue(Qr.isQr(Qr.uid("x")))
        assertEquals(35, Qr.uid("x").length) // "qr:" + 32 hex
        assertTrue(!Qr.isQr("04a1b2c3d4e5f6"))
    }

    @Test fun newCodesDiffer() = assertEquals(200, (1..200).map { Qr.newCode() }.toSet().size)
}
