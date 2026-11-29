package app.lockinalarm.ui

import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.lockinalarm.Qr
import app.lockinalarm.TAG
import java.util.concurrent.Executors

/** The back camera, looking for QR codes. [onCode] gets each code's content (repeats included) on the main thread. */
@Composable
fun QrCamera(modifier: Modifier = Modifier, onCode: (String) -> Unit) {
    val ctx = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val latest by rememberUpdatedState(onCode)
    val exec = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose {
            try { ProcessCameraProvider.getInstance(ctx).get().unbindAll() } catch (e: Exception) { Log.w(TAG, "camera unbind: $e") }
            exec.shutdown()
        }
    }
    AndroidView({ c ->
        val view = PreviewView(c).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
        val future = ProcessCameraProvider.getInstance(c)
        future.addListener({
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(exec) { img ->
                    val text = try {
                        val plane = img.planes[0]
                        val buf = plane.buffer
                        val bytes = ByteArray(plane.rowStride * img.height)
                        buf.get(bytes, 0, minOf(buf.remaining(), bytes.size))
                        Qr.decode(bytes, plane.rowStride, img.width, img.height)
                    } catch (e: Exception) { Log.w(TAG, "qr frame: $e"); null } finally { img.close() }
                    if (text != null) view.post { latest(text) }
                }
                provider.unbindAll()
                provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            } catch (e: Exception) { Log.w(TAG, "camera: $e") }
        }, ContextCompat.getMainExecutor(c))
        view
    }, modifier)
}

/** Full-screen scanner: camera, a frame to aim with, a line of text and a way back. */
@Composable
fun QrScreen(title: String, message: String?, onBack: () -> Unit, onCode: (String) -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        QrCamera(Modifier.fillMaxSize(), onCode)
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(starred(title), style = T.serif(30), color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(250.dp).border(3.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(28.dp)))
            Spacer(Modifier.weight(1f))
            Column(
                Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(20.dp)).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(message ?: "Hold the code inside the frame", style = T.sans(15), color = Color.White, textAlign = TextAlign.Center)
                Pill("Back", color = Color.White, borderColor = Color.White.copy(alpha = 0.5f), onClick = onBack)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
