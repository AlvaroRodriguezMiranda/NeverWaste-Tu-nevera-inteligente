# Auditoría de preparación — 2026-11-10

Este documento conserva el diagnóstico de la etapa inicial. Sus resultados y pendientes corresponden a esa fecha. La evidencia de la entrega del 13 de diciembre de 2026 está en [Desarrollo y comprobaciones](DEVELOPMENT.md#pruebas-y-evidencias) y las limitaciones vigentes en [Alcance](PROJECT_SCOPE.md#limitaciones).

## Método y estado inicial

Se revisaron los archivos versionados, estructura local, scripts Gradle, catálogo, Wrapper, configuración JVM/IDE, todo el código Kotlin, Manifest, XML de recursos, reglas R8 y tests. Se inventariaron los iconos de plantilla; no se realizó una revisión visual de la aplicación. No había README, AGENTS, docs ni plantillas de colaboración. Git estaba limpio y el historial local mostraba un commit inicial. El remoto origin apunta a `AlvaroRodriguezMiranda/NeverWaste-Tu-nevera-inteligente`; no se consultó ni modificó su estado remoto.

## Hallazgos

| Área | Evidencia y actuación |
| --- | --- |
| Producto | Solo saludo `Hello Android!`; inventario, compra, modelos y persistencia pendientes |
| Tecnología | Kotlin, Compose y Material 3; conservados sin nuevas dependencias |
| Versiones | AGP 9.4.1, Gradle 9.6.0, plugin Compose 2.2.10, BOM 2026.02.01; valores declarados, no resolución completa verificada |
| SDK | min 24 y compile/target 37; disponibilidad local y compilación completa sin certificar |
| JVM | Terminal Java 27; JBR instalado 25.0.3; daemon 25; compatibilidad Java del módulo 11. No son valores equivalentes |
| IDE | `.idea/compiler.xml` indica bytecode 25 frente al 11 del módulo; revisar si causa advertencias. Gradle no se modifica preventivamente |
| Recursos | Nombre FridgeManager, iconos Android y paleta morada de plantilla; marca del producto pendiente de aplicar en otra tarea |
| Código | Import `android.app.Activity` sin uso en Theme.kt; comentarios y recursos de plantilla. No se limpian archivos ajenos a esta preparación |
| Tests | Una suma en JVM y comprobación del paquete en Android; ninguna prueba de negocio o UI |
| Backup | Activado en Manifest con reglas de ejemplo; revisar al introducir persistencia |
| Git | Wrapper JAR y propiedades versionados, checksum fijado; configuración compartida de IDE conservada |
| Estado local IDE | deploymentTargetSelector.xml ya versionado: añadirlo al ignore no lo retira del índice. Retirada futura explícita, sin manipular Git automáticamente |
| Privacidad | No aparecen archivos locales de SDK, firmas o credenciales en el inventario versionado; la revisión no constituye auditoría exhaustiva del historial de secretos |
| Licencia | No hay archivo de licencia; no se asigna una sin decisión del autor |

`.gitignore` ya excluía builds, cachés, SDK local y firmas habituales. Se amplía para caché Gradle local de comprobación, selección de despliegue, logs, temporales, variables privadas y contenedores de firma adicionales. Se mantiene la posibilidad de versionar `.env.example` sin secretos. No se ignora el Wrapper.

## Comprobaciones de compilación intentadas

1. Wrapper con entorno original: falla antes de configurar el proyecto al intentar crear el lock en `C:\.gradle`, ubicación no escribible en esta sesión.
2. Wrapper con JBR 25 y `GRADLE_USER_HOME` dentro del proyecto: intenta descargar la distribución; la red restringida devuelve `Permission denied: getsockopt`. `--offline` no impide la descarga inicial del Wrapper.
3. Gradle 9.6.0 ya instalado en la caché del usuario, ejecutado directamente con JBR 25 y caché de usuario aislada en `.gradle-user-home`, en modo offline: arranca, pero falla en `settings.gradle.kts:14` porque el plugin Foojay resolver 1.0.0 no está disponible en esa caché.

En los tres intentos se solicitaron `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug`. Ninguna tarea llegó a ejecutarse: no hay evidencia de compilación correcta, tests pasados ni informe Lint. El fallo de resolución offline no demuestra que la versión del plugin sea incorrecta. No se cambian versiones para ocultarlo.

No se ejecutan tests instrumentados ni revisión visual: no se ha obtenido un APK en esta sesión ni se ha validado un dispositivo disponible. No se instala software, no se conceden permisos adicionales y no se modifica configuración global. La caché generada para el intento está ignorada.

## Resultado y continuación

Validación estática final: 22 enlaces internos resueltos, 12 documentos/plantillas sin archivos vacíos, espacios finales ni marcadores de conflicto; `git diff --check` correcto. Se comprobó con Git que fuentes, recursos, scripts Gradle y Wrapper no tienen cambios, que el Wrapper sigue versionado y que los nuevos patrones de ignore cubren los ejemplos previstos. Git avisa de la conversión habitual LF → CRLF por `core.autocrlf=true`; no es un fallo de contenido.

Se crean README, AGENTS, documentación técnica/académica y plantillas de PR/incidencia; solo se modifica `.gitignore` entre los archivos existentes. No se tocan fuentes, recursos ni configuración de compilación. La preparación documental está realizada; la validación ejecutable sigue pendiente del entorno.

Primero: sincronizar y ejecutar los comandos de [DEVELOPMENT](DEVELOPMENT.md) desde un entorno autorizado con red, SDK y caché disponibles. Después: acordar los campos del alimento y las reglas de caducidad antes de implementar el modelo y sus tests. No comenzar por una infraestructura compleja.
