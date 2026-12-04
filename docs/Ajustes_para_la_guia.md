# Párrafos para agregar a la guía diligenciada

**1. Matriz (columna Pantalla Nativa) – aclaración de arquitectura**
La pantalla nativa de contraste es el OutlinedTextField de Compose incrustado en la pantalla Info mediante un ComposeView; el resto de la app usa vistas XML (Fragments y BottomNavigationView). Compose se usa solo en el módulo web (PortalActivity y bloque "Portal web").

**2. Paso 1.4 – retorno a la app**
Para volver desde el navegador externo se usa el botón Atrás o la pantalla de Recientes; la app queda en segundo plano y conserva su estado.

**3. Paso 2.2 – riesgos de seguridad de JavaScript**
Con JavaScript habilitado, un origen no confiable podría ejecutar scripts maliciosos (XSS) dentro de la app. Aquí solo se cargan el HTML propio en assets y Wikipedia, y no se usa addJavascriptInterface. En producción convendría una lista blanca de dominios en shouldOverrideUrlLoading.
