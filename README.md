# Café Raíz 2.0 — proyecto Android

Proyecto fuente, **no es un APK compilado**. Configurado para Android 16 (API 36), mínimo Android 7 (API 24), AGP 8.13.2, Gradle 8.13, Java 17. Se conservan los 18 productos y la interfaz original móvil. No se ha probado en un dispositivo Android ni se ha obtenido aprobación de Google Play Protect.

## Compilación en GitHub (desde el navegador)
1. El código fuente está en este repositorio público por autorización del propietario. No subas claves privadas ni credenciales.
2. En la pestaña Actions habilita los flujos si se solicita. Selecciona **Compilar Cafe Raiz Android** y pulsa **Run workflow**.
3. Si finaliza correctamente, en la ejecución descarga el artefacto **Cafe-Raiz-2.0-prueba**. Extrae el APK del ZIP de resultados. El flujo comprueba la firma oficial y el target SDK; no publica en Google Play. Las cuotas de GitHub dependen de tu plan.
4. Este APK usa firma de depuración. No es una versión comercial, ni garantiza que Google Play Protect lo acepte. La firma anterior fue experimental y no se conservó su clave; no permite actualizar directamente esa instalación. Si estuviera instalada, exporta cualquier información que necesites y desinstálala antes de instalar una versión de prueba de firma diferente.

## Compilación local
Abre esta carpeta con Android Studio compatible con API 36 y AGP 8.13 (por ejemplo Narwhal 3 Feature Drop o posterior). Instala SDK 36 y Build Tools 36.0.0. Configura JDK 17. Usa Gradle 8.13 instalado o genera el wrapper con `gradle wrapper --gradle-version 8.13`. Compila mediante `gradle :app:assembleDebug :app:lintDebug` o Build APK(s). APK: `app/build/outputs/apk/debug/app-debug.apk`. Verifica con `apksigner verify --verbose --print-certs` y `aapt dump badging` del SDK instalado.

## Seguridad y publicación
- La app solo carga HTML local en un origen HTTPS virtual con WebViewAssetLoader. Bloquea solicitudes no previstas y abre los enlaces de Maps y WhatsApp externamente bajo acción del usuario. No solicita permisos explícitos; no usa un puente JavaScript nativo. El acceso a archivos está desactivado. El formulario de datos personales se mantiene únicamente durante la sesión.
- El teléfono del negocio, los precios y los datos comerciales son de demostración. Completa el número WA del HTML antes de usarlo comercialmente.
- Para distribución real, usa Generate Signed Bundle / APK en Android Studio, crea y conserva de forma segura una clave de firma de lanzamiento propia, genera el AAB, realiza pruebas de dispositivo e internas, prepara política de privacidad, ficha de seguridad de datos y demás requisitos de Play Console. No compartas claves privadas. El cumplimiento de target SDK es solo uno de los requisitos.
- Si Play Protect sigue mostrando un bloqueo, conserva la protección activa, revisa el texto exacto y utiliza los canales oficiales de revisión de Google si corresponde.

## Estado de validación
Se verificaron estáticamente los archivos XML, el nivel objetivo declarado y la sintaxis JavaScript. La compilación oficial no pudo ejecutarse en el entorno de ChatGPT: faltan SDK y Gradle y las descargas fallan por resolución DNS. El flujo de GitHub no ha sido ejecutado. Se requiere compilar y probar antes de distribuir.