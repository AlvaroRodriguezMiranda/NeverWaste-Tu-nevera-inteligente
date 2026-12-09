# Decisiones técnicas

## D07 — Escáner delegado y catálogo externo

NeverWaste usa Google Code Scanner para que Google Play Services gestione la cámara. Usa una consulta HTTPS a la API pública de Open Food Facts para sugerir datos del producto y Coil para cargar y cachear las fotos. El catálogo es opcional para el alta. El código y la URL se guardan como campos opcionales bajo el UID y el ID del lote. La atribución y las condiciones de reutilización se documentan en el [README](../README.md#escaneo-de-productos).

Registro ligero. Añadir entradas solo cuando cambien estructura, dependencias o comportamiento; indicar contexto, decisión, motivo y consecuencias.

## D01 — Conservar la base existente (2026-11-10, adoptada)

**Contexto:** plantilla con una Activity, Kotlin, Compose y Material 3.
**Decisión:** mantener tecnología, módulo, paquetes y configuración Gradle en esta preparación.
**Motivo:** evitar migraciones sin una necesidad funcional y facilitar la defensa.
**Consecuencia:** los nombres técnicos y recursos de plantilla continúan como FridgeManager; el cambio de marca en la app será una tarea separada.

## D02 — Arquitectura mínima por necesidad (2026-11-10, criterio adoptado)

**Decisión:** no introducir capas, frameworks, DI ni módulos adicionales por anticipado. Separar reglas puras de UI al implementarlas.
**Motivo:** poder probar y explicar el negocio sin mantener infraestructura vacía.
**Consecuencia:** la arquitectura evolucionará con tareas concretas. La elección del almacenamiento se recoge en D04.

## D03 — Herramientas existentes y documentación breve (2026-11-10, adoptada)

**Decisión:** AGENTS en raíz, documentación enlazada, plantillas de PR/incidencia; mantener JUnit, Lint e inspecciones del IDE. Posponer CI y skills locales.
**Motivo:** reglas y evidencias consistentes sin dependencias ni mantenimiento extra; la compilación todavía necesita validación en un entorno con componentes disponibles.
**Consecuencia:** la comprobación es local y sus limitaciones se declaran. Reconsiderar CI al demostrar reproducibilidad y skills cuando aparezca una tarea realmente repetitiva.

## D04 — Firebase como backend (2026-11-24, adoptada)

**Contexto.** El MVP guardará el inventario y la lista de la compra de cada usuario.

**Decisión.** Usar Firebase Authentication para la identidad, Cloud Firestore para los datos y Firebase Security Rules para limitar las lecturas y escrituras a su propietario. Mantener Kotlin, Compose y Material 3.

**Motivo.** La aplicación necesita identificar al usuario, guardar sus datos y aplicar el control de acceso en el backend.

**Consecuencia.** Firestore será el almacenamiento principal. «Mi nevera» conserva su entrada `List<Food>`. La integración inicial y su puesta en marcha se documentan en D05.

## D05 — Sesión anónima e inventario por UID

**Decisión.** En la primera integración, reutilizar la sesión de Firebase Authentication o iniciar sesión anónima. Guardar los alimentos en `users/{userId}/foods/{foodId}` y limitar el acceso en las reglas a las lecturas y creaciones de ese UID.

**Motivo.** Esto permite identificar al propietario del inventario antes de implementar un formulario de registro. Si se borra la sesión de la app o se cambia de dispositivo, la cuenta anónima por sí sola no permite recuperar el mismo UID.

**Consecuencia.** El código de Android y las reglas quedan en el repositorio. El JSON y la activación de servicios se gestionan por entorno. Los ejemplos quedan en Preview y la interfaz solicita los datos a Firestore al abrirse.

## D06 — Inventarios asociados a cuentas recuperables

**Decisión.** Pedir una cuenta con correo y contraseña o Google antes de mostrar la nevera. Firebase envía el correo de recuperación y Credential Manager obtiene el token para Google.

**Motivo.** Cada usuario puede volver a su inventario al cambiar de móvil. El UID sigue siendo el propietario de los datos en Firestore.

**Consecuencia.** Se deja de crear sesiones anónimas para instalaciones nuevas. Las instalaciones anteriores pueden conservar el UID al vincular su sesión a credenciales nuevas. El cambio entre cuentas requiere vaciar el estado de interfaz de la sesión anterior.
