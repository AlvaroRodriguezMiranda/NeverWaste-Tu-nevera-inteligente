# Arquitectura

NeverWaste usa un módulo Android, `app`, con Kotlin, Compose y Material 3.

## Recorrido al abrir «Mi nevera»

```text
MainActivity.onStart()
  → FirebaseApp
  → FridgeViewModel.load()
  → FirebaseFoodStore.loadFoods()
  → Firebase Authentication: sesión actual o inicio anónimo
  → Cloud Firestore: users/{userId}/foods
  → List<Food> → FridgeScreen
```

| Componente | Responsabilidad |
| --- | --- |
| `app/build.gradle.kts` | Aplica Google Services si encuentra `app/google-services.json`. El plugin genera los recursos que usa el SDK al inicializar la app. |
| `MainActivity.kt` | Inicializa Firebase y muestra la pantalla y el formulario. |
| `ui/fridge/FridgeViewModel.kt` | Conserva la lista y el estado de la operación durante recreaciones de la Activity. |
| `ui/fridge/AddFoodDialog.kt` | Recoge los campos y la fecha de caducidad del nuevo alimento. |
| `data/FirebaseFoodStore.kt` | Reutiliza la sesión, obtiene el UID y crea o lee documentos bajo ese UID. |
| `food/Food.kt` | Define el modelo Kotlin, la validación y la regla de caducidad. Sus pruebas usan el mismo paquete bajo `src/test`. |
| `ui/fridge/FridgeScreen.kt` | Dibuja el recuento, las tarjetas, el estado vacío y los mensajes. Los ejemplos se usan solo en Preview. |
| `firestore.rules` | Permite leer y crear alimentos de la cuenta que posee la ruta. Los otros accesos quedan denegados por defecto. El archivo debe publicarse en la consola. |

## Documentos de alimentos

Cada documento vive en `users/{userId}/foods/{foodId}`. El SDK genera `foodId` al guardar. En Kotlin se expone como `Food.id`, obtenido del documento al leerlo.

| Campo de Firestore | Tipo y origen |
| --- | --- |
| `name` | Texto con el nombre. |
| `category` | Texto con la categoría. |
| `quantity` | Texto con la cantidad y la unidad, por ejemplo «500 g». |
| `expirationDate` | Timestamp que representa la medianoche UTC del día de caducidad. La lectura usa UTC para conservar ese día aunque cambie la zona horaria. |
| `createdAt` | Timestamp generado por el servidor al escribir. |

El botón «+» abre el formulario después de una carga correcta. `saveFood` crea un documento y devuelve su ID. Al confirmarse el alta, el ViewModel cierra el formulario y vuelve a consultar el servidor mediante `loadFoods`. Si falla el guardado, conserva los campos y muestra el error. Solo una lectura correcta sin documentos muestra el estado vacío.

La conexión con un proyecto real requiere completar la [configuración de Firebase](DEVELOPMENT.md#configurar-firebase). La lista de la compra queda para otra fase.
