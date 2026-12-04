package com.universidadsanmateo.ecorecolecta

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/** Etiqueta para filtrar en Logcat: tag:LAB_WEBVIEW */
private const val TAG = "LAB_WEBVIEW"

/**
 * Pantalla "Portal Integrado": muestra contenido web dentro de la app.
 * AndroidView es el puente entre Compose y la vista clásica WebView.
 */
class PortalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EcoTheme {
                PortalScreen()
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PortalScreen() {
    var webView by remember { mutableStateOf<WebView?>(null) }
    var estado by remember { mutableStateOf("Listo") }
    var puedeVolver by remember { mutableStateOf(false) }

    // Paso 2.5: si el WebView tiene historial, el botón Atrás retrocede en la web
    // antes de cerrar la pantalla nativa.
    BackHandler(enabled = puedeVolver) {
        webView?.goBack()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
        ) {
            // Paso 2.4: alternar entre el recurso local y una URL externa HTTPS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { webView?.loadUrl(URL_LOCAL) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Portal local") }

                OutlinedButton(
                    onClick = { webView?.loadUrl(URL_EXTERNA) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("URL externa") }

                OutlinedButton(
                    onClick = { webView?.loadUrl(URL_XHTML) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("XHTML-MP") }
            }

            Text(
                text = estado,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )

            // Paso 2.1: contenedor AndroidView con WebView
            AndroidView(
                modifier = Modifier.weight(1f).fillMaxSize(),
                factory = { context ->
                    WebView(context).apply {
                        // Paso 2.2: configuración del motor
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true

                        // Prueba B: User-Agent del WebView
                        Log.d(TAG, "User-Agent WebView: ${settings.userAgentString}")

                        // Paso 2.3: cliente propio para que los enlaces no salgan a otro navegador
                        webViewClient = object : WebViewClient() {
                            private var inicio = 0L

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                inicio = SystemClock.elapsedRealtime()
                                Log.d(TAG, "onPageStarted url=$url")
                                estado = "Cargando…"
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                val ms = SystemClock.elapsedRealtime() - inicio
                                Log.d(TAG, "onPageFinished url=$url tiempo=${ms}ms")
                                estado = "Página cargada en $ms ms"
                                puedeVolver = view?.canGoBack() == true
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                // Solo la página principal; ignora imágenes o scripts sueltos
                                if (request?.isForMainFrame == true) {
                                    Log.e(
                                        TAG,
                                        "onReceivedError url=${request.url} " +
                                            "codigo=${error?.errorCode} descripcion=${error?.description}"
                                    )
                                    estado = "Error ${error?.errorCode}: ${error?.description}"
                                }
                            }

                            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                                puedeVolver = view?.canGoBack() == true
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                Log.d(TAG, "enlace dentro del WebView: ${request?.url}")
                                return false // false = cargarlo aquí mismo, no en el navegador del sistema
                            }
                        }

                        // Paso 2.4: carga inicial del recurso local
                        loadUrl(URL_LOCAL)
                        webView = this
                    }
                },
                // Libera el WebView al salir de la pantalla (evita fugas de memoria)
                onRelease = { it.destroy() }
            )
        }
    }
}
