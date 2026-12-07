# NeverWaste: instrucciones para Codex

Aplicación Android académica para gestionar alimentos, caducidades y compra, reduciendo desperdicio. El módulo `app` usa Kotlin, Jetpack Compose y Material 3 con MVVM sencillo. Nombres técnicos actuales: `FridgeManager`, `com.example.fridgemanager`.

## Prioridades y límites

- Simplicidad, legibilidad y comprensión para la defensa antes que sofisticación. Solo código que los estudiantes puedan justificar.
- Respeta la estructura y las convenciones oficiales Kotlin. Nombres descriptivos, funciones pequeñas, errores previsibles gestionados y proyecto compilable.
- Evita funciones largas, abstracciones prematuras, patrones y dependencias innecesarios. Reutiliza y separa negocio de UI cuando simplifique la comprensión.
- No hagas refactorizaciones masivas sin autorización ni modifiques Gradle sin necesidad. Para cambiar tecnologías, justifica y pide aprobación.
- Firebase Authentication gestiona las cuentas. Cloud Firestore almacena sus alimentos y listas de la compra. `firestore.rules` define las operaciones permitidas por UID. Justifica cualquier cambio de reglas y documenta si hace falta publicarlas.
- El SDK y la integración inicial ya están en el código. Cada entorno debe usar su `app/google-services.json` real y habilitar Firebase en la consola según [DEVELOPMENT](docs/DEVELOPMENT.md). No uses Room, SQLite ni otro almacenamiento local persistente como solución principal. Cualquier otro servicio externo, servicio de pago o función de IA requiere autorización.
- No elimines código funcional por preferencias personales. No modifiques secretos ni credenciales. No realices commits ni pushes automáticamente.
- No instales herramientas, habilites permisos especiales ni modifiques la configuración global de Codex sin autorización. No crees subagentes salvo petición explícita.

## Arquitectura del módulo

- **Model.** `food/` contiene los datos Kotlin (`Food`, `ShoppingItem`) y las funciones de validación, caducidad y estadísticas.
- **View.** Las pantallas y componentes Compose viven en `ui/<funcionalidad>/`. Renderizan datos Kotlin, conservan el estado local de los formularios y envían acciones a los ViewModel. Mantén las consultas y escrituras de Firebase fuera de los composables. Los datos de ejemplo pertenecen a las vistas previas.
- **ViewModel.** `AuthViewModel`, `FridgeViewModel` y `ShoppingViewModel` coordinan sus acciones, estado asíncrono y errores. Estadísticas reutiliza el inventario de `FridgeViewModel`.
- **Repository.** Los objetos concretos `FirebaseAccountStore`, `FirebaseFoodStore` y `FirebaseShoppingStore` en `data/` encapsulan las operaciones de Authentication y Firestore. Conserva sus nombres y reutilízalos para ampliar las funcionalidades.
- `MainActivity` inicializa Firebase y conecta el estado de sesión, la navegación y el ciclo de vida Android. `reminders/` implementa la programación y la publicación de avisos.
- Mantén esta separación con clases y funciones concretas. Justifica y explica antes cualquier cambio estructural importante. Añade interfaces, casos de uso, inyección con Hilt u otras capas solo ante una necesidad demostrada. Consulta [ARCHITECTURE](docs/ARCHITECTURE.md).

## Ciclo de cada tarea

1. Comprende la petición y lee el código relevante y la documentación aplicable; comprueba Git antes de editar y respeta cambios ajenos.
2. Explica brevemente en español la solución más sencilla y los archivos que cambiarán. Advierte si la complejidad excede lo razonable.
3. Implementa solo lo solicitado y lo imprescindible, en cambios pequeños y reversibles; evita archivos ajenos a la tarea.
4. Comprueba con las herramientas existentes: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`. Los tests instrumentados requieren dispositivo: `.\gradlew.bat :app:connectedDebugAndroidTest`. Detalles y límites en [DEVELOPMENT](docs/DEVELOPMENT.md).
5. Informa qué comprobaste, resultados y qué no pudiste ejecutar y por qué. No afirmes que funciona sin evidencia.
6. Resume y explica el código nuevo en español, adecuado a estudiantes de Kotlin/Android.
7. Actualiza los documentos afectados: README para capacidades/requisitos; ARCHITECTURE para estructura; CODE_EXPLANATION para defensa; ROADMAP para estado; DECISIONS solo para decisiones con impacto. No marques tareas completas sin evidencia.

## Cierre de implementaciones importantes

Explica: problema resuelto, archivos cambiados, clases y funciones, recorrido de datos, decisiones y motivos, conceptos que debemos dominar y preguntas probables del profesor con sus respuestas. Usa [CODE_EXPLANATION](docs/CODE_EXPLANATION.md) como base.

## Lecturas según la tarea

- [Estado auditado](docs/AUDIT.md), [alcance](docs/PROJECT_SCOPE.md), [roadmap](docs/ROADMAP.md).
- [Arquitectura real y evolución mínima](docs/ARCHITECTURE.md), [decisiones](docs/DECISIONS.md).
- [Desarrollo y pruebas](docs/DEVELOPMENT.md), [diseño propuesto](docs/DESIGN.md).

El código es la evidencia del estado actual. Corrige documentación desactualizada y distingue siempre lo implementado de lo previsto.
