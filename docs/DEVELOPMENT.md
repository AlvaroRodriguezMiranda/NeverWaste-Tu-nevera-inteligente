# Desarrollo y comprobaciones

Consulta los [requisitos y comandos para Windows y macOS](../README.md#requisitos-para-reproducir-el-proyecto). Ejecuta el Wrapper desde la raíz. Gradle usa JDK 25 para el daemon. Configura el JDK desde Android Studio o mediante `JAVA_HOME` para la sesión del terminal. El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Configurar Firebase

1. Abre Firebase Console y crea o selecciona el proyecto del equipo. En **Configuración del proyecto → Tus apps**, registra una app Android con el identificador exacto `com.example.fridgemanager`. Descarga el `google-services.json` de esa app. [Guía oficial de configuración Android](https://firebase.google.com/docs/android/setup)
2. Copia el archivo en `app/google-services.json` y sincroniza Gradle. Git ignora ese archivo. Al detectarlo, el módulo aplica Google Services y genera los recursos que identifican el proyecto. Sin el archivo, «Mi nevera» muestra un mensaje de configuración pendiente.
3. En **Authentication → Método de inicio de sesión**, habilita **Correo electrónico/contraseña**. Ese proveedor permite el registro, el acceso y el correo de recuperación. [Guía oficial de cuentas con contraseña](https://firebase.google.com/docs/auth/android/password-auth)
4. En **Firestore Database**, crea la base **(default)** de Cloud Firestore en modo producción. En la pestaña **Reglas**, publica el contenido de [firestore.rules](../firestore.rules). Si el proyecto ya contiene reglas de otras colecciones, integra los bloques de alimentos y compra y revisa permisos más amplios que puedan coincidir con la misma ruta. [Guía de reglas de Firestore](https://firebase.google.com/docs/firestore/security/get-started)
5. Para Google, ejecuta `:app:signingReport` con el Wrapper de tu sistema y añade la huella **SHA-1** de la variante que vas a instalar en **Configuración del proyecto → Tus apps → NeverWaste para Android**. Habilita **Google** en Authentication, selecciona el correo de asistencia si la consola lo solicita y descarga el `google-services.json` actualizado. Sustituye el de `app/` y vuelve a instalar la app. Usa un dispositivo o un emulador con Google Play para probar el selector. [Configuración oficial de Google en Android](https://firebase.google.com/docs/auth/android/google-signin)
6. Prueba crear una cuenta, cerrar sesión, iniciar de nuevo y solicitar la recuperación con un correo propio. Verifica que Google abre el selector y que dos cuentas ven inventarios distintos. Si actualizas una instalación con alimentos anónimos, usa «Crear cuenta» para vincularla y comprobar que conserva su UID.

Si el selector de Google se abre pero falla al volver, compara la SHA-1 de la variante instalada con la registrada para el paquete en Firebase. Tras corregirla, descarga el JSON actualizado y vuelve a compilar. Para obtenerla, usa `.\gradlew.bat :app:signingReport` en PowerShell o `bash ./gradlew :app:signingReport` en macOS.

## Demostración

1. **Acceso.** Usa una cuenta de prueba. Muestra el inicio de sesión con correo y contraseña o Google. El botón de recuperación envía un correo si existe la cuenta.
2. **Mi nevera.** Añade alimentos de distintas categorías, uno con caducidad próxima y otro con fecha más lejana. Activa «Caducan pronto» y cambia una cantidad. Reabre la app para comprobar que se recupera el inventario.
3. **Estadísticas.** Comprueba los grupos por caducidad y categoría. Pon la cantidad de un alimento a cero, marca «Lo tiré» y activa la reposición. Comprueba el incremento del recuento de descartes.
4. **Compra.** Comprueba que aparece el pendiente. Trasládalo a la nevera completando el formulario. Verifica que desaparece el pendiente y aparece la ficha. Prueba también quitar un pendiente manual.
5. **Ajustes.** Alterna claro, oscuro y sistema. Selecciona oscuro, cambia de pestaña y reabre la app para comprobar la preferencia.
6. **Avisos y cuentas.** Concede permiso si Android lo pide y crea un alimento que caduque hoy. Comprueba el aviso con la app abierta. Cierra sesión y prueba con otra cuenta para verificar que cada una recupera su inventario. La ejecución en segundo plano depende de Android.

## Pruebas y evidencias

| Tipo | Cobertura de las pruebas existentes |
| --- | --- |
| JVM | `FoodFormTest` comprueba campos obligatorios y limpieza de texto. `ZeroQuantityTest` distingue cantidades cero. `ExpirationStatusTest` verifica límites, orden, filtro, cambio de año, año bisiesto y conversión a UTC. `ExpirationReminderTest` comprueba qué fichas y días generan avisos. `InventoryStatisticsTest` comprueba recuentos, agrupación y estado vacío. |
| Instrumentadas | `InventoryNavigationTest` verifica navegación, estado del filtro, compra, selección de categoría y confirmación de retirada. `FridgeViewModelTest` usa respuestas simuladas para comprobar guardado, reintento, retirada, reposición, traslado desde Compra y descarte de respuestas de otra sesión. Hay también pruebas básicas de plantilla en ambos conjuntos. |

Ejecuta `:app:testDebugUnitTest` para JVM, `:app:lintDebug` para análisis estático y `:app:connectedDebugAndroidTest` con un emulador o dispositivo conectado. Los [comandos completos](../README.md#compilar-y-ejecutar) incluyen ambos sistemas.

**Resultados confirmados el 13 de diciembre de 2026**

| Tareas | Resultado | Entorno |
| --- | --- | --- |
| `clean`, `assembleDebug`, `testDebugUnitTest`, `lintDebug` | `BUILD SUCCESSFUL` en **46 s** | Ejecución local |
| `connectedDebugAndroidTest` | `BUILD SUCCESSFUL` en **1 min 46 s** | **Medium Phone API 37** |

Informes en `app/build/reports/tests/testDebugUnitTest/`, `app/build/reports/lint-results-debug.html` y `app/build/reports/androidTests/connected/`. Las pruebas con respuestas simuladas cubren el comportamiento local. La configuración de Google, los permisos de Firestore y la entrega real de notificaciones se comprueban mediante la demostración.
