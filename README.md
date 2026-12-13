# NeverWaste — Tu nevera inteligente

Trabajo final de **Programación de Aplicaciones Móviles Nativas (PAMN)**, Universidad de Las Palmas de Gran Canaria (ULPGC). [Escuela de Ingeniería Informática](https://www.eii.ulpgc.es/sites/default/files/2026-01/eii_examenes_ordinaria_2025_2026_v18_primersemestre_GII.pdf#page=2).

**Autores.** Álvaro Rodríguez Miranda y Pablo Santana González.

NeverWaste es una aplicación Android para organizar los alimentos de casa. Su objetivo es reducir el desperdicio y las compras duplicadas al hacer visibles el inventario, las fechas de caducidad y los productos que faltan.

## Funcionalidades

| Pantalla | Funciones implementadas |
| --- | --- |
| Mi nevera | Alta manual con nombre, categoría, cantidad y fecha. Orden y filtro por caducidad, cambio de cantidad y retirada por consumo o descarte. Opción de añadir el producto a Compra al retirarlo. |
| Estadísticas | Gráfica de anillo por estado de caducidad, barras por categoría y recuento de fichas descartadas. |
| Compra | Añadir y quitar pendientes. Trasladar a la nevera completando el formulario de alta. |
| Ajustes | Elegir modo claro, oscuro o predeterminado del sistema. El cambio se aplica al momento y se guarda en el dispositivo. |

El acceso admite registro e inicio de sesión con correo y contraseña, Google, recuperación por correo y cierre de sesión. El inventario y la compra se guardan por cuenta en Cloud Firestore. Hay avisos de caducidad a tres días, un día y el mismo día, sujetos a los permisos y a la planificación de Android.

## Capturas de pantalla

### Pestañas principales

| Mi nevera | Estadísticas | Compra | Ajustes |
| :---: | :---: | :---: | :---: |
| <img src="docs/capturas/02-nevera.png" width="170" alt="Inventario con alimentos y filtro de caducidad"> | <img src="docs/capturas/05-estadisticas.png" width="170" alt="Gráficas de caducidad y categorías, y recuento de descartes"> | <img src="docs/capturas/06-compra.png" width="170" alt="Lista de la compra con productos pendientes"> | <img src="docs/capturas/07-ajustes.png" width="170" alt="Selector de apariencia con el modo claro seleccionado"> |

### Acceso y gestión de alimentos

| Inicio de sesión | Alta de un alimento | Retirada de un alimento |
| :---: | :---: | :---: |
| <img src="docs/capturas/01-acceso.png" width="170" alt="Inicio de sesión por correo o con Google"> | <img src="docs/capturas/03-alta.png" width="170" alt="Formulario de alta con categoría, cantidad y fecha de caducidad"> | <img src="docs/capturas/04-retirada.png" width="170" alt="Confirmación de consumo o descarte con opción de reposición"> |

## Tecnologías y versiones

| Elemento | Configuración declarada |
| --- | --- |
| Módulo, paquete y versión | `:app`, `com.example.fridgemanager`, versión 1.0 (código 1) |
| Android SDK | `minSdk` 24, `compileSdk` 37 y `targetSdk` 37 |
| Compilación | Gradle Wrapper 9.6.0, Android Gradle Plugin 9.4.1, JDK 25 para el daemon, compatibilidad Java 11 en el módulo |
| Kotlin y Compose | Kotlin integrado en AGP, plugin del compilador Compose 2.2.10 y Compose BOM 2026.02.01 para UI, gráficos, previews, Material 3 y pruebas Compose |
| AndroidX | Activity Compose 1.8.0, Core KTX 1.10.1 y Lifecycle Runtime KTX 2.6.1 |
| Firebase | BoM 34.16.0 para Authentication y Cloud Firestore, plugin Google Services 4.6.0 |
| Acceso con Google | Credential Manager y su integración con Play Services 1.3.0, Google ID 1.1.1 |
| Pruebas | JUnit 4.13.2, AndroidX Test Ext JUnit 1.1.5, Espresso Core 3.5.1 y Compose UI Test según el BOM |

Las versiones se toman del [catálogo](gradle/libs.versions.toml), el [módulo](app/build.gradle.kts) y el [Wrapper](gradle/wrapper/gradle-wrapper.properties). Los BOM coordinan versiones de sus dependencias. Consulta [recursos y licencias](docs/DESIGN.md#recursos-y-licencias).

## Arquitectura

Un único módulo emplea MVVM. Compose presenta los datos y recoge acciones. Los ViewModel coordinan el estado y las operaciones asíncronas. Los repositorios de `data/` encapsulan Firebase, y las funciones de `food/` permiten probar las reglas de caducidad, validación y estadísticas sin red. Estadísticas reutiliza el inventario de Mi nevera. Esta separación reduce la lógica en pantalla y permite probarla sin añadir capas al proyecto. [Diagrama y modelo de datos](docs/ARCHITECTURE.md).

## Requisitos para reproducir el proyecto

- Windows o macOS con Android Studio compatible con las versiones declaradas. La configuración del repositorio referencia JBR 25 y el daemon requiere JDK 25. Instala Android SDK Platform 37 desde SDK Manager.
- Conexión para la primera sincronización de Gradle y para usar Firebase. Android Studio configura la ruta local al SDK, normalmente en `local.properties`.
- Emulador o dispositivo Android con API 24 o superior. Para probar Google, usa Google Play Services. El emulador usado en la verificación final fue Medium Phone API 37.

### Configurar Firebase

1. Registra la app Android `com.example.fridgemanager` en tu proyecto Firebase.
2. En Authentication, activa **Correo electrónico/contraseña** y **Google**. Registra la **SHA-1** de la variante instalada, obtenida con `:app:signingReport`.
3. Crea la base Cloud Firestore `(default)` y publica [firestore.rules](firestore.rules) en el proyecto elegido. Si comparte otras aplicaciones, revisa las reglas existentes antes de integrarlas.
4. Descarga el `google-services.json` actualizado y colócalo en `app/`. Ese archivo pertenece a cada entorno y está ignorado por Git. Sin él se puede compilar, pero el acceso y el inventario conectado requieren Firebase. [Configuración detallada](docs/DEVELOPMENT.md#configurar-firebase).

### Compilar y ejecutar

Abre la raíz en Android Studio, sincroniza Gradle, selecciona el módulo `app` y el dispositivo y pulsa **Run**. Alternativamente, desde la raíz usa estos comandos. `installDebug` requiere un dispositivo conectado e instala el APK. Después puedes abrirlo desde el lanzador.

**Windows (PowerShell)**

```powershell
.\gradlew.bat clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:installDebug
```

**macOS**

```bash
bash ./gradlew clean :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
bash ./gradlew :app:connectedDebugAndroidTest
bash ./gradlew :app:installDebug
```

## Verificación y demostración

El **13 de diciembre de 2026**, la compilación, las pruebas unitarias y Lint finalizaron correctamente en **46 s**. Las pruebas instrumentadas finalizaron correctamente en **1 min 46 s** en **Medium Phone API 37**. Consulta los [resultados y la cobertura](docs/DEVELOPMENT.md#pruebas-y-evidencias), el [guion de demostración](docs/DEVELOPMENT.md#demostración) y las [limitaciones](docs/PROJECT_SCOPE.md#limitaciones).
