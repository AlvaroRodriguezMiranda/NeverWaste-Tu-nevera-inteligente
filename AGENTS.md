# NeverWaste: instrucciones para Codex

Aplicación Android académica para gestionar alimentos, caducidades y compra, reduciendo desperdicio. Usa Kotlin, Jetpack Compose y Material 3 en el módulo `app`. «Mi nevera» está conectada al código de lectura de Firestore y muestra el estado de caducidad. Nombres técnicos actuales: `FridgeManager`, `com.example.fridgemanager`.

## Prioridades y límites

- Simplicidad, legibilidad y comprensión para la defensa antes que sofisticación. Solo código que los estudiantes puedan justificar.
- Respeta la estructura y las convenciones oficiales Kotlin. Nombres descriptivos, funciones pequeñas, errores previsibles gestionados y proyecto compilable.
- Evita funciones largas, abstracciones prematuras, patrones y dependencias innecesarios. Reutiliza y separa negocio de UI cuando simplifique la comprensión.
- No hagas refactorizaciones masivas sin autorización ni modifiques Gradle sin necesidad. Para cambiar tecnologías, justifica y pide aprobación.
- El backend elegido es Firebase. Firebase Authentication gestionará los usuarios, Cloud Firestore almacenará sus alimentos y listas de la compra, y las reglas de seguridad de Firebase limitarán las lecturas y escrituras a los datos del usuario autenticado.
- El SDK y la integración inicial ya están en el código. Cada entorno debe usar su `app/google-services.json` real y habilitar Firebase en la consola según [DEVELOPMENT](docs/DEVELOPMENT.md). No uses Room, SQLite ni otro almacenamiento local persistente como solución principal. Cualquier otro servicio externo, servicio de pago o función de IA requiere autorización.
- Mantén Compose independiente del SDK de Firebase. Pasa los alimentos como datos Kotlin a «Mi nevera» y conserva los datos de demostración en las vistas previas.
- Sigue el MVVM del módulo `app`. Las pantallas Compose viven en `ui/<funcionalidad>/` con su ViewModel. Los ViewModel coordinan operaciones y estado, `data/` concentra el acceso a Firebase y `food/` contiene las reglas y el modelo Kotlin de alimentos. Separa archivos cuando tengan responsabilidades distintas y usa comentarios para explicar decisiones que el código por sí solo no deja claras.
- No elimines código funcional por preferencias personales. No modifiques secretos ni credenciales. No realices commits ni pushes automáticamente.
- No instales herramientas, habilites permisos especiales ni modifiques la configuración global de Codex sin autorización. No crees subagentes salvo petición explícita.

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
