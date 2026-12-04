# ECODOG 2.0 – Módulo web (Laboratorio Unidad 3, Bloque 1)

App Android (Kotlin) de ECODOG. La app usa vistas XML (Fragments + BottomNavigationView); **Jetpack Compose se usa solo en el módulo web**.

## Qué incluye el módulo web
| Pieza | Archivo |
|---|---|
| Recurso HTML5 con 4 controles táctiles | `app/src/main/assets/portal_movil.html` |
| Botón "Abrir en navegador externo" (Intent.ACTION_VIEW) y acceso al portal, dentro de la pantalla Info | `AccionesWeb.kt` (ComposeView en `fragment_info.xml`) |
| Portal Integrado: WebView en AndroidView, WebViewClient, BackHandler, Logcat | `PortalActivity.kt` |
| Permiso de red | `AndroidManifest.xml` (INTERNET) |

## Cómo probar
1. Abrir en Android Studio y ejecutar en un emulador o dispositivo.
2. Ir a la pestaña **Info** y usar los botones de la sección "Portal web".
3. En Logcat filtrar por `tag:LAB_WEBVIEW` (carga, errores, User-Agent).
4. Prueba C: activar Modo Avión y cargar la URL externa para ver `onReceivedError`.

## Documentación
- `docs/Guia_Laboratorio_3_1_diligenciada.pdf`: guía con matriz, análisis y evidencias.
- `docs/Ajustes_para_la_guia.md`: párrafos sugeridos adicionales.

## Rama de trabajo
`feature/modulo-web`
