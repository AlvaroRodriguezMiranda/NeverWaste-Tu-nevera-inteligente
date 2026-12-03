# Roadmap

Estados: **pendiente** = sin implementar; **en curso** = trabajo iniciado sin aceptación completa; **completado** = evidencia identificable.

| Fase | Estado | Tarea pequeña | Verificación / evidencia |
| --- | --- | --- | --- |
| 0 | Completado | Base de entrada Compose y tema | MainActivity.kt y ui/theme; existencia comprobada, ejecución no certificada |
| 0 | Completado | Instrucciones y documentación del proyecto | README, AGENTS y docs |
| 0 | Completado | Ejecutar compilación, tests y Lint locales | Wrapper con JBR 25: assembleDebug, testDebugUnitTest y lintDebug correctos |
| 0 | Pendiente | Resolver avisos reales de Lint | Revisar informe, cambios pequeños sin alterar funciones |
| 0 | Pendiente | Aplicar marca NeverWaste al nombre visible | Revisar launcher y ejecución; conservar applicationId salvo decisión explícita |
| 0 | Pendiente | Retirar del índice el estado local de despliegue del IDE | Revisar cambio de Git autorizado; conservar configuración compartida |
| 1 | Pendiente | Acordar unidades y categorías del formulario | Ejemplos aceptados en PROJECT_SCOPE |
| 1 | Pendiente | Modelo y validaciones Kotlin simples | Tests de datos válidos e inválidos |
| 1 | Completado | Función determinista de estado de caducidad | ExpirationStatusTest: límites, cambio de año y febrero bisiesto |
| 2 | En curso | Inventario con estado vacío | Lista de ejemplo y aviso comprobados en la primera versión. La versión conectada requiere un proyecto Firebase para verificar carga y estado vacío. |
| 2 | En curso | Formulario para añadir alimentos | Confirmación, doble pulsación y reintento comprobados en emulador con respuestas simuladas. Falta verificar el alta y su recuperación con Firebase configurado. |
| 2 | Pendiente | Editar y eliminar alimentos | Elemento correcto y cancelación verificadas |
| 2 | En curso | Ordenar, filtrar y destacar caducidades | Reglas y límites verificados en pruebas unitarias. La comprobación visual del filtro queda pendiente. |
| 3 | Completado | Elegir Firebase como backend | D04 en DECISIONS.md |
| 3 | En curso | Configurar Firebase para Android | BoM y plugin incluidos. Falta añadir el JSON del proyecto y comprobar el arranque conectado. |
| 3 | En curso | Incorporar cuentas y recuperación por correo | Código de registro, acceso con correo o Google, recuperación y cierre de sesión. Falta verificar los proveedores con un proyecto configurado. |
| 3 | En curso | Proteger los datos con Firebase Security Rules | Reglas escritas. Falta publicarlas y comprobar propietario, otra cuenta y solicitudes sin sesión. |
| 3 | En curso | Conectar «Mi nevera» a Cloud Firestore | Lectura y formulario de alta conectados. Falta verificar ambas operaciones con el backend. |
| 4 | Pendiente | Lista de compra: añadir, marcar y eliminar | Flujo completo y entradas vacías tratadas |
| 4 | Pendiente | Guardar la lista de la compra en Cloud Firestore | Recuperación tras reinicio y aislamiento por cuenta |
| 5 | Pendiente | Accesibilidad, tema y estados de error | Tamaño de fuente, contraste, TalkBack y modo oscuro |
| 5 | Pendiente | Demostración del MVP y defensa | Flujo completo, tests de negocio y explicación actualizada |
| 5 | Completado | Barra inferior y estadísticas del inventario | `InventoryNavigationTest` comprueba el inicio, el regreso y el estado vacío en API 37. `InventoryStatisticsTest` cubre recuentos, umbrales y categorías. |
| Posterior | Pendiente, opcional | Historial de consumo y desperdicio, notificaciones | Registrar descartes antes de calcular desperdicio real o tendencias. |

Cada fila funcional debe poder entregarse como un cambio independiente. No iniciar todas las fases a la vez. Las tareas opcionales no son compromisos del MVP.
