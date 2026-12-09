# NeverWaste — Tu nevera inteligente

Una aplicación Android en desarrollo para organizar alimentos, controlar su caducidad y reducir el desperdicio alimentario.

> **Estado actual.** «Mi nevera» consulta el inventario de cada cuenta cuando Firebase está configurado. El proyecto local y el identificador de aplicación siguen siendo `FridgeManager` y `com.example.fridgemanager`.

## Propósito

Olvidar qué alimentos tenemos y cuándo caducan provoca compras duplicadas y desperdicio. NeverWaste pretende ofrecer un inventario local sencillo y una lista de la compra, con una interfaz clara.

Es un proyecto académico: buscamos un producto funcional, atractivo y fácil de explicar. Priorizamos Kotlin legible, cambios pequeños y una arquitectura mínima suficiente.

## Funcionalidades

| Disponible en el código | Previsto para el MVP |
| --- | --- |
| «Mi nevera» con alta por categoría, cambio de cantidad, retiro al llegar a cero y filtro «Caducan pronto» | Historial de retiradas con fechas |
| Barra inferior con «Mi nevera» como inicio, «Estadísticas», «Compra» y «Ajustes» | Tendencias de desperdicio por fecha |
| Avisos de caducidad a 3 días, 1 día y el mismo día | |
| Escaneo de códigos desde Mi nevera y el formulario, datos y foto de Open Food Facts | |
| Tema Material 3 verde con selector en «Ajustes → Apariencia». Permite elegir claro, oscuro o el del sistema y guarda la elección en el dispositivo. | Editar nombre, categoría y fecha de caducidad |
| Registro con correo y contraseña, acceso con Google, recuperación y cierre de sesión | |
| Lista de compra por cuenta, con reposición al retirar y traslado a la nevera | |
| Pruebas unitarias de caducidad y vistas previas con y sin productos | Verificación de la integración con un proyecto Firebase configurado |

Los alimentos de ejemplo se usan solo en las vistas previas. El botón «+» abre el formulario cuando la nevera está conectada. El alimento se incorpora a la lista cuando Firestore confirma el guardado. Las tareas pendientes están en el [alcance](docs/PROJECT_SCOPE.md) y el [roadmap](docs/ROADMAP.md).

Estadísticas presenta la caducidad en una gráfica de anillo y las categorías en barras. Ambas cuentan las fichas del inventario actual. «Desperdicio registrado» muestra el total de fichas marcadas como desechadas.

Para usar la nube, registra la app en Firebase Console, habilita **Correo electrónico/contraseña** y **Google**, configura Firestore y coloca el JSON actualizado en `app/google-services.json`. Las neveras anónimas existentes pueden vincularse a una cuenta nueva desde el formulario de registro. Consulta los [pasos de configuración](docs/DEVELOPMENT.md#configurar-firebase).

## Escaneo de productos

Desde **Mi nevera** o **Añadir alimento**, pulsa el icono de código de barras. Google Code Scanner necesita Google Play Services y puede descargar su módulo la primera vez. Lee códigos comerciales EAN-13, EAN-8, UPC-A y UPC-E. NeverWaste consulta Open Food Facts por HTTPS y sugiere el nombre y la categoría cuando encuentra una coincidencia clara. La foto frontal aparece si está disponible.

Revisa los datos, introduce la cantidad y la caducidad y confirma con **Guardar**. Si falta el producto, falla la consulta o el dispositivo no admite el escáner, puedes rellenar el formulario a mano. Para guardar códigos e imágenes en tu proyecto Firebase debes publicar primero las [reglas actualizadas](firestore.rules). Firestore guarda el código y la URL de la fotografía como campos opcionales.

**Datos e imágenes.** El formulario y las fichas enlazan con Open Food Facts. La base está bajo ODbL, sus contenidos bajo DbCL y las imágenes bajo CC BY-SA. La atribución y las obligaciones de compartir bajo licencia compatible son aplicables según cómo se reutilicen y redistribuyan los datos o las imágenes. [Licencias de Open Food Facts](https://openfoodfacts.github.io/documentation/docs/Product-Opener/api/tutorials/license-be-on-the-legal-side/) · [Condiciones de reutilización](https://world.openfoodfacts.org/terms-of-use)

## Tecnologías y configuración declaradas

| Elemento | Configuración del repositorio |
| --- | --- |
| Lenguaje e interfaz | Kotlin, Jetpack Compose, Material 3 |
| Android Gradle Plugin | 9.4.1 |
| Plugin del compilador Compose | 2.2.10, alias `kotlin` en el catálogo |
| Compose BOM | 2026.02.01 |
| Firebase BoM y plugin Google Services | 34.16.0 y 4.6.0 |
| Gradle Wrapper | 9.6.0, con SHA-256 fijado |
| Android | minSdk 24; compileSdk y targetSdk 37 |
| JVM | Daemon configurado para JDK 25; compatibilidad Java del módulo 11 |
| Pruebas | JUnit 4.13.2, AndroidX Test, Espresso y soporte de tests Compose |

AGP aporta el soporte Kotlin integrado. El número 2.2.10 del catálogo corresponde al plugin Compose.

## Abrir y ejecutar

1. Clona el repositorio o abre la copia local `FridgeManager` en Android Studio.
2. Usa una instalación de Android Studio compatible con la configuración Gradle declarada. La configuración del IDE del repositorio referencia `jbr-25`.
3. Comprueba que dispones de JDK 25 para el daemon y Android SDK Platform 37. Instala componentes faltantes mediante SDK Manager si decides hacerlo; esta preparación no instala herramientas.
4. Sincroniza Gradle. La primera sincronización necesita acceso a los repositorios y las distribuciones declaradas.
5. Configura el SDK local desde Android Studio; `local.properties` pertenece a cada equipo y está ignorado por Git.
6. Selecciona `app`, un emulador o dispositivo Android API 24 o superior y pulsa **Run**.

Desde PowerShell, en la raíz:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
# Requiere emulador o dispositivo conectado:
.\gradlew.bat :app:connectedDebugAndroidTest
```

Consulta la [guía de desarrollo](docs/DEVELOPMENT.md) para ejecutar las comprobaciones.

## Mapa del proyecto

```text
app/
  build.gradle.kts          Configuración del único módulo Android
  src/main/
    AndroidManifest.xml    Aplicación y Activity de entrada
    java/com/example/fridgemanager/
      MainActivity.kt      Activity e inicio de la consulta
      data/                Acceso a cuentas de Firebase y alimentos de Firestore
      food/                Modelo y validación en Food.kt, caducidades en Expiration.kt
      ui/fridge/           Pantalla, tarjetas, formulario y ViewModel
      ui/auth/             Acceso, registro y recuperación de cuenta
      ui/theme/            Colores, tema y tipografía Compose
    res/                   Textos, iconos, tema XML y reglas de backup
    keepRules/             Reglas R8 de plantilla
  src/test/                Prueba de ejemplo y pruebas de alimentos en food/
  src/androidTest/         Test instrumentado de ejemplo
gradle/                    Catálogo, daemon JVM y Wrapper
firestore.rules            Acceso a los alimentos por UID
docs/                      Documentación técnica y académica
AGENTS.md                  Instrucciones de trabajo para Codex
```

El ViewModel recibe los resultados de Firebase y expone datos Kotlin a la pantalla. Los detalles del recorrido y el esquema están en la [arquitectura](docs/ARCHITECTURE.md).

## Documentación y colaboración

- [Desarrollo, comprobaciones y tareas con Codex](docs/DEVELOPMENT.md)
- [Explicación del código para la defensa](docs/CODE_EXPLANATION.md)
- [Decisiones técnicas](docs/DECISIONS.md)
- [Guía visual propuesta](docs/DESIGN.md)
- [Auditoría y limitaciones verificadas](docs/AUDIT.md)

No se incluyen capturas porque no existen capturas del producto en el repositorio. No se realizan commits ni publicaciones automáticamente.
