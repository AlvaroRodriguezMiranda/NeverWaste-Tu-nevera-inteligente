# Desarrollo y comprobaciones

## Preparación en Windows / PowerShell

Abre la raíz en Android Studio y sincroniza. Usa el Wrapper versionado, no una instalación global de Gradle. Requisitos declarados y configuración: [README](../README.md). No cambies versiones para sortear un problema sin identificar primero la causa.

```powershell
git status --short
java -version
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
```

El daemon está fijado a JDK 25 en `gradle/gradle-daemon-jvm.properties`. La compatibilidad Java 11 de `app/build.gradle.kts` es otra configuración: no equivale al JDK que ejecuta Gradle. La configuración del IDE referencia JBR 25. No se ha certificado aquí una versión mínima de Android Studio compatible.

El BoM 34.16.0 compiló con las versiones actuales del proyecto. El BoM 35.2.0 incorpora Firebase Auth 25.0.0, cuyo formato de metadatos Kotlin 2.4 rechazó el compilador del proyecto. [Versiones de Firebase Android](https://firebase.google.com/support/release-notes/android)

Si el terminal usa otro Java y ya tienes el JBR de Android Studio, puedes ajustar **solo esa sesión** (adapta la ruta a tu instalación):

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
& "$env:JAVA_HOME\bin\java.exe" -version
```

Si `GRADLE_USER_HOME` apunta a una ubicación no escribible, usa una carpeta local ignorada, teniendo en cuenta que inicia otra caché:

```powershell
$env:GRADLE_USER_HOME = Join-Path $PWD '.gradle-user-home'
```

`--offline` solo evita la resolución remota de dependencias por Gradle: el Wrapper aún intenta descargar su distribución si falta. Una primera ejecución requiere red y los componentes del SDK; no asumir que una caché existente está completa. No instalar ni elevar permisos automáticamente.

## Configurar Firebase

1. Abre Firebase Console y crea o selecciona el proyecto del equipo. En **Configuración del proyecto → Tus apps**, registra una app Android con el identificador exacto `com.example.fridgemanager`. Descarga el `google-services.json` de esa app. [Guía oficial de configuración Android](https://firebase.google.com/docs/android/setup)
2. Copia el archivo en `FridgeManager/app/google-services.json` y sincroniza Gradle. Git ignora ese archivo. Al detectarlo, el módulo aplica Google Services y genera los recursos que identifican el proyecto. Sin el archivo, «Mi nevera» muestra un mensaje de configuración pendiente.
3. En **Authentication → Método de inicio de sesión**, habilita **Correo electrónico/contraseña**. Ese proveedor permite el registro, el acceso y el correo de recuperación. [Guía oficial de cuentas con contraseña](https://firebase.google.com/docs/auth/android/password-auth)
4. En **Firestore Database**, crea la base **(default)** de Cloud Firestore en modo producción. En la pestaña **Reglas**, publica el contenido de [firestore.rules](../firestore.rules). Si el proyecto ya contiene reglas de otras colecciones, integra el bloque de alimentos y revisa permisos más amplios que puedan coincidir con la misma ruta. [Guía de reglas de Firestore](https://firebase.google.com/docs/firestore/security/get-started)
5. Para Google, ejecuta `.gradlew.bat :app:signingReport` y añade la huella **SHA-1** de la variante que vas a instalar en **Configuración del proyecto → Tus apps → NeverWaste para Android**. Habilita **Google** en Authentication, selecciona el correo de asistencia si la consola lo solicita y descarga el `google-services.json` actualizado. Sustituye el de `app/` y vuelve a instalar la app. Usa un dispositivo o un emulador con Google Play para probar el selector. [Configuración oficial de Google en Android](https://firebase.google.com/docs/auth/android/google-signin)
6. Prueba crear una cuenta, cerrar sesión, iniciar de nuevo y solicitar la recuperación con un correo propio. Verifica que Google abre el selector y que dos cuentas ven inventarios distintos. Si actualizas una instalación con alimentos anónimos, usa «Crear cuenta» para vincularla y comprobar que conserva su UID.

Los ejemplos se renderizan en Preview. Para verificar el alta con Firebase configurado, abre «+», completa el nombre, la categoría, la cantidad y la fecha, y pulsa «Guardar». Comprueba que el alimento aparece al cerrarse el formulario, sigue presente después de volver a abrir la app y tiene un documento bajo el UID correspondiente en la [ruta de Firestore](ARCHITECTURE.md#documentos-de-alimentos).

Para verificar la edición, publica las reglas actualizadas, abre «Cambiar cantidad» en una ficha y guarda un valor distinto. Vuelve a abrir la app y comprueba que la cantidad nueva sigue en el mismo documento. Después guarda `0` y confirma el motivo. La ficha debe salir de «Mi nevera» y, si elegiste «Lo tiré», el contador de desperdicio debe aumentar y conservarse al volver a abrir la app.

Para comprobar la compra, publica el bloque de reglas de `shopping` de [firestore.rules](../firestore.rules). En una cuenta de prueba, apunta un producto en «Compra» y reabre la app para confirmar que sigue allí. Pulsa «Pasar a la nevera», completa categoría, cantidad y caducidad y comprueba que el pendiente desaparece y aparece la ficha. Retira esa ficha con cantidad cero, activa «Añadir a la lista de la compra» y confirma el motivo. Comprueba que vuelve a «Compra».

## Comprobar el escaneo

- En el teléfono, usa un dispositivo con Google Play Services actualizado. En el emulador, elige una imagen con Google Play y configura una cámara utilizable. Si la cámara virtual no puede enfocar un código real, ejecuta las pruebas instrumentadas del flujo simulado.
- Publica las reglas actualizadas en un **proyecto Firebase de prueba**. Con una cuenta de prueba, escanea un EAN conocido desde la nevera y desde el formulario. Comprueba nombre y foto cuando existan, conservación de cantidad y caducidad al volver a escanear y que los datos solo se guardan al confirmar.
- Registra el mismo código con dos fechas. Reabre la app y verifica que hay dos fichas, cada una con su ID. Prueba también un alta manual, un producto sin foto y el traslado de una compra.
- Cancela desde la cámara, prueba un código ausente y repite con la red desactivada tras descargar el módulo. El formulario manual sigue disponible. Comprueba ambas apariencias y el enlace de atribución.

## Pruebas y evidencias

Para comprobar los avisos, entra con una cuenta de prueba, pulsa «Activar avisos de caducidad» si aparece y concede el permiso. Añade tres alimentos con fechas de hoy, mañana y dentro de tres días. Revisa el panel de notificaciones. Añade un cuarto con fecha de dentro de dos días y vuelve a abrir la app. El cuarto debe quedar sin aviso y los tres primeros no deben repetirse en el mismo día.

Para probar la ruta en segundo plano, deja la sesión de prueba abierta y pulsa Inicio en el emulador. Desde otro dispositivo con esa misma cuenta, añade un alimento que caduque hoy. Sin volver a abrir la app en el emulador, ejecuta `adb shell cmd jobscheduler run -f com.example.fridgemanager 28` y revisa su panel de notificaciones. El trabajo periódico necesita red y su horario real depende de Android.

```powershell
# Emulador iniciado o dispositivo autorizado, API 24 o superior:
.\gradlew.bat :app:connectedDebugAndroidTest
# Instalar debug en un dispositivo conectado:
.\gradlew.bat :app:installDebug
git diff --check
git diff --stat
```

`installDebug` instala pero no abre la app; para ejecutar usa Run en Android Studio. Tras un `assembleDebug` correcto, el APK se genera normalmente en `app/build/outputs/apk/debug/app-debug.apk`.

Informes tras tareas correctas: tests JVM en `app/build/reports/tests/testDebugUnitTest/index.html`, Lint en `app/build/reports/lint-results-debug.html` e instrumentación en `app/build/reports/androidTests/connected/`.

`ExpirationStatusTest` comprueba los límites de caducidad, el cambio de año, el día bisiesto y la conservación del día al convertir la fecha a UTC. Los tests de plantilla verifican una suma y el nombre del paquete. Las vistas previas de Compose permiten inspeccionar la lista y el estado vacío.

`FoodFormTest` comprueba que el alta exige todos los campos y una fecha, y que limpia espacios al preparar el alimento.

`FridgeViewModelTest` prueba en Android las respuestas simuladas de guardado. Cubre la confirmación, las pulsaciones repetidas, el error y el reintento. La escritura real se verifica en Firebase.

En la integración inicial pasaron la compilación debug, cuatro pruebas unitarias, Lint y la prueba instrumentada de plantilla en API 37. En ese emulador se comprobó que la pantalla sin JSON muestra el aviso de configuración pendiente y arranca sin alimentos de ejemplo. Las operaciones y las reglas de Firebase requieren un proyecto configurado para su validación.

Al crear lógica de caducidad, usar funciones deterministas que reciban la fecha de referencia; evitar leer el reloj dentro de cada comprobación. Probar ayer, hoy, mañana, el límite acordado, cambio de mes/año y año bisiesto. Preferir una fecha de calendario para caducidades sin hora y separar formato de presentación del valor almacenado. Con minSdk 24, revisar compatibilidad antes de usar `java.time` (su uso en todas las versiones puede requerir desugaring); todavía no está configurado. No añadir librerías de testing si JUnit basta.

## Ciclo ligero con Codex

Comprender → revisar código → proponer una solución sencilla → implementar → comprobar → explicar → actualizar documentación. Las reglas permanentes están en [AGENTS.md](../AGENTS.md).

Una petición útil especifica resultado, límites y criterio de aceptación:

```text
Implementa [una funcionalidad pequeña].
Resultado observable: [qué puede hacer el usuario].
Límites: [qué queda fuera].
Aceptación: [casos concretos, incluidos errores].
Respeta AGENTS.md, ejecuta las comprobaciones disponibles y explica el código para la defensa.
```

También puedes pedir: «Revisa los últimos cambios y señala errores con archivo y ubicación», «Explica MainActivity para la defensa» o «Actualiza la documentación para que describa únicamente lo implementado».

## Qué documentación actualizar

| Cambio | Documento |
| --- | --- |
| Capacidades o requisitos | README |
| Responsabilidades o recorrido de datos | ARCHITECTURE |
| Clases, funciones y explicación académica | CODE_EXPLANATION |
| Estado de tareas | ROADMAP |
| Decisión con impacto en estructura, dependencias o comportamiento | DECISIONS |
| Reglas del producto o diseño | PROJECT_SCOPE / DESIGN |

## Herramientas y Git

Mantener las inspecciones existentes del IDE y Android Lint; no se añaden Detekt ni ktlint. Las plantillas de PR e incidencia ayudan a registrar aceptación, validación y defensa. No hay CI: primero hay que obtener una compilación local reproducible con SDK 37 y esta combinación de herramientas; después se podrá automatizar el mismo comando sin secretos de firma.

No se crean skills locales: aún no hay un proceso específico repetido que las justifique. `AGENTS.md` concentra las reglas y enlaza detalles, siguiendo la [guía oficial de OpenAI sobre instrucciones del repositorio](https://developers.openai.com/cookbook/examples/codex/iterating-development-workflows-with-codex).

Antes de compartir: revisar `git diff`, `git status --short` y los archivos nuevos. `.gitignore` no deja de versionar archivos ya seguidos. La selección de despliegue de `.idea/deploymentTargetSelector.xml` estaba versionada; ahora está ignorada para nuevas copias, pero retirarla del índice queda pendiente de una acción explícita de Git. Se conserva la configuración compartida y el Wrapper. No incluir SDK local, logs, datos personales ni claves. No hay licencia declarada: acordarla antes de presentar el proyecto como reutilizable bajo una licencia concreta.
