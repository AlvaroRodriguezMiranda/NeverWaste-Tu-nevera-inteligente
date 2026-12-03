# Arquitectura

NeverWaste usa un módulo Android, `app`, con Kotlin, Compose y Material 3.

## MVVM en el proyecto

- **Vista.** Los composables de `ui/auth`, `ui/fridge` y `ui/statistics` muestran el estado y envían las acciones del usuario.
- **ViewModel.** `AuthViewModel` y `FridgeViewModel` coordinan esas acciones, conservan el estado al girar el móvil y deciden qué mensajes mostrar.
- **Modelo y datos.** `food/` contiene el modelo y las reglas de Kotlin. `data/` concentra las llamadas a Firebase. La integración con el selector de cuentas de Google vive en `ui/auth/GoogleSignIn.kt` porque abre una interfaz Android.

## Recorrido al abrir «Mi nevera»

```text
MainActivity.onCreate()
  → FirebaseApp
  → AuthViewModel → AuthScreen o «Mi nevera»
  → FridgeViewModel.load()
  → FirebaseFoodStore.loadFoods()
  → Cloud Firestore: users/{userId}/foods
  → List<Food> → InventoryNavigation → FridgeScreen o StatisticsScreen
```

| Componente | Responsabilidad |
| --- | --- |
| `app/build.gradle.kts` | Aplica Google Services si encuentra `app/google-services.json`. El plugin genera los recursos que usa el SDK al inicializar la app. |
| `MainActivity.kt` | Inicializa Firebase y muestra el acceso o la nevera según la sesión. |
| `ui/auth/` | Formularios de acceso y recuperación, selección de cuenta de Google y estado de pantalla. |
| `ui/InventoryNavigation.kt` | Barra inferior de Material 3. Abre «Mi nevera» al iniciar sesión y conserva el estado de cada pestaña al alternar. |
| `ui/fridge/FridgeViewModel.kt` | Conserva la lista y el estado de la operación durante recreaciones de la Activity. |
| `ui/fridge/AddFoodDialog.kt` | Recoge los campos y la fecha de caducidad del nuevo alimento. |
| `data/FirebaseAccountStore.kt` | Centraliza sesión, registro, acceso y recuperación con Firebase Authentication. |
| `data/FirebaseFoodStore.kt` | Consulta el UID activo en `FirebaseAccountStore` y guarda o lee sus documentos. |
| `food/Food.kt` y `food/Expiration.kt` | Modelo y validación del alta, cálculo de caducidad, orden y filtro. Las pruebas usan el mismo paquete bajo `src/test`. |
| `food/InventoryStatistics.kt` y `ui/statistics/StatisticsScreen.kt` | Agrupan el inventario por caducidad y categoría y dibujan un anillo y barras, respectivamente. Comparten la lista de `FridgeViewModel` con «Mi nevera». |
| `ui/fridge/FridgeScreen.kt` | Muestra los alimentos por fecha, el filtro de caducidad, el recuento y los estados vacíos. Los ejemplos se usan solo en Preview. |
| `ui/fridge/FoodCard.kt` | Dibuja cada alimento y su etiqueta de caducidad. |
| `firestore.rules` | Permite leer y crear alimentos de la cuenta que posee la ruta. Los otros accesos quedan denegados por defecto. El archivo debe publicarse en la consola. |

Al cambiar o cerrar la cuenta, el ViewModel vacía el inventario y descarta las respuestas pendientes de la sesión anterior. Las sesiones anónimas creadas por versiones anteriores pueden vincularse desde «Crear cuenta» mediante `linkWithCredential`. Si Firebase confirma el vínculo, conserva el UID y los documentos que ya estaban bajo él. Cambiar a una cuenta existente abre su inventario.

## Documentos de alimentos

Cada documento vive en `users/{userId}/foods/{foodId}`. El SDK genera `foodId` al guardar. En Kotlin se expone como `Food.id`, obtenido del documento al leerlo.

| Campo de Firestore | Tipo y origen |
| --- | --- |
| `name` | Texto con el nombre. |
| `category` | Texto con la categoría. |
| `quantity` | Texto con la cantidad y la unidad, por ejemplo «500 g». |
| `expirationDate` | Timestamp que representa la medianoche UTC del día de caducidad. La lectura usa UTC para conservar ese día aunque cambie la zona horaria. |
| `createdAt` | Timestamp generado por el servidor al escribir. |

El botón «+» abre el formulario después de una carga correcta. `saveFood` crea un documento y devuelve su ID. Al confirmarse el alta, el ViewModel añade el alimento a la lista con ese ID y cierra el formulario. La siguiente lectura de Firestore recupera todos los campos, incluida la fecha de creación del servidor. Si falla el guardado, conserva el formulario abierto y muestra el error.

La conexión con un proyecto real requiere completar la [configuración de Firebase](DEVELOPMENT.md#configurar-firebase). La lista de la compra queda para otra fase.
