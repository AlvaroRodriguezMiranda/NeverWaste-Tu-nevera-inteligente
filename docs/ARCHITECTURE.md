# Arquitectura

NeverWaste usa un módulo Android `app` con Kotlin, Jetpack Compose y Material 3. `MainActivity.setContent` monta la interfaz y `InventoryNavigation` usa `NavigationBar` y `NavigationBarItem` de Material 3.

## MVVM en el proyecto

- **Model.** `Food` y `ShoppingItem` representan alimentos y pendientes de compra. Las funciones de `food/` validan el borrador y calculan caducidades, avisos y estadísticas.
- **View.** Los composables de `ui/auth`, `ui/fridge`, `ui/statistics`, `ui/shopping` y `ui/settings` leen el estado y envían las acciones del usuario. Los campos del formulario se mantienen con `rememberSaveable`.
- **ViewModel.** `AuthViewModel` observa la sesión y coordina acceso y recuperación. `FridgeViewModel` mantiene el inventario y los estados de carga y guardado. `ShoppingViewModel` observa los pendientes de la cuenta y coordina su alta y retirada. Los tres se obtienen mediante `ViewModelProvider`. Estadísticas deriva sus datos del inventario y de los descartes de `FridgeViewModel`.
- **Repository.** Los objetos `FirebaseAccountStore`, `FirebaseFoodStore` y `FirebaseShoppingStore` desempeñan este papel en `data/`. Abren las colecciones, convierten los documentos en datos Kotlin y ejecutan las escrituras. Authentication y Firestore se usan a través de estos objetos para las operaciones de las pantallas.

Los ViewModel usan tipos del SDK como `Task` y, en Compra, `ListenerRegistration`. Las pantallas Compose reciben modelos Kotlin, estados y acciones. `GoogleSignIn.kt` vive en `ui/auth/` porque Credential Manager abre el selector de cuentas de Android. `MainActivity` y `ExpirationReminderJob` inicializan Firebase en sus puntos de entrada.

## Entrada, navegación y datos

```mermaid
flowchart TD
    A["MainActivity · Firebase y tema global"] --> S{"Sesión de usuario"}
    S -->|Sin sesión| AUTH["Acceso · AuthViewModel"]
    S -->|Con sesión| NAV["InventoryNavigation"]
    NAV --> F["Mi nevera"]
    NAV --> E["Estadísticas"]
    NAV --> C["Compra"]
    NAV --> J["Ajustes"]
    AUTH --> FA["Firebase Authentication"]
    F --> FV["FridgeViewModel"]
    E --> FV
    C --> CV["ShoppingViewModel"]
    FV --> FS["FirebaseFoodStore"]
    CV --> CS["FirebaseShoppingStore"]
    FS --> DB["Cloud Firestore · colecciones por UID"]
    CS --> DB
    J --> P["MainActivity · SharedPreferences"]
```

La sesión determina qué interfaz se muestra. La navegación conserva el estado de cada pestaña y «Atrás» vuelve a Mi nevera desde cualquiera de las otras tres. Si Firebase no está configurado, la Activity muestra un aviso.

| Componente | Responsabilidad |
| --- | --- |
| `app/build.gradle.kts` | Aplica Google Services si encuentra `app/google-services.json`. El plugin genera los recursos que usa el SDK al inicializar la app. |
| `MainActivity.kt` | Inicializa Firebase, conecta los ViewModel con las pantallas, coordina el cambio de cuenta y solicita permisos de avisos. |
| `ui/auth/` | Formularios de acceso y recuperación, selección de cuenta de Google y estado de pantalla. |
| `ui/InventoryNavigation.kt` | Barra inferior de Material 3. Abre «Mi nevera» al iniciar sesión y conserva el estado de cada pestaña al alternar. |
| `ui/settings/SettingsScreen.kt` y `ui/theme/` | Ajustes muestra la opción activa y comunica los cambios. `MainActivity` lee y guarda `ThemeMode` en `SharedPreferences` y aplica `FridgeManagerTheme` por encima de la autenticación y de la navegación. |
| `ui/shopping/` y `data/FirebaseShoppingStore.kt` | Muestran los productos pendientes y observan la colección `users/{uid}/shopping` de la cuenta activa. |
| `ui/fridge/FridgeViewModel.kt` | Conserva la lista y el estado de la operación durante recreaciones de la Activity. |
| `ui/fridge/AddFoodDialog.kt` y `FoodCategoryDropdown.kt` | Recogen los campos y la fecha de caducidad del nuevo alimento. El selector usa el catálogo de `res/values/food_categories.xml`. |
| `data/FirebaseAccountStore.kt` | Centraliza sesión, registro, acceso y recuperación con Firebase Authentication. |
| `data/FirebaseFoodStore.kt` | Consulta el UID activo en `FirebaseAccountStore` y guarda o lee sus documentos. |
| `food/Food.kt` y `food/Expiration.kt` | Modelo y validación del alta, cálculo de caducidad, orden y filtro. Las pruebas usan el mismo paquete bajo `src/test`. |
| `food/InventoryStatistics.kt` y `ui/statistics/StatisticsScreen.kt` | Agrupan el inventario por caducidad y categoría y dibujan un anillo y barras, respectivamente. Comparten la lista de `FridgeViewModel` con «Mi nevera». |
| `ui/fridge/FridgeScreen.kt` | Muestra los alimentos por fecha, el filtro de caducidad, el recuento y los estados vacíos. Los ejemplos se usan solo en Preview. |
| `ui/fridge/FoodCard.kt` | Dibuja cada alimento y su etiqueta de caducidad. |
| `firestore.rules` | El propietario puede leer y crear alimentos, editar la cantidad o registrar una retirada en fichas activas. En Compra puede leer, crear y quitar pendientes. Las reglas surten efecto en Firebase tras publicarlas en la consola. |
| `reminders/` | Comprueba avisos con la lista de la nevera y con un trabajo periódico nativo de Android. El trabajo consulta Firestore con la cuenta activa y el dispositivo guarda solo los identificadores avisados ese día para evitar duplicados. |

Al cambiar o cerrar la cuenta, el ViewModel vacía el inventario y descarta las respuestas pendientes de la sesión anterior. Las sesiones anónimas creadas por versiones anteriores pueden vincularse desde «Crear cuenta» mediante `linkWithCredential`. Si Firebase confirma el vínculo, conserva el UID y los documentos que ya estaban bajo él. Cambiar a una cuenta existente abre su inventario.

## Ejemplo para la defensa. Añadir un alimento

1. «Añadir alimento» llama a `FridgeViewModel.openForm`. La vista abre `AddFoodDialog`, que recoge nombre, categoría, cantidad y fecha.
2. `foodFromForm` construye un `Food` con los datos completos. El botón «Guardar» llama a `FridgeViewModel.save(food)`.
3. El ViewModel marca `isSaving` y bloquea pulsaciones repetidas. Para el alta normal llama a `FirebaseFoodStore.saveFood`.
4. El repositorio obtiene el UID de la sesión, convierte la fecha a UTC y crea el documento en `users/{uid}/foods` con `FieldValue.serverTimestamp()` para `createdAt`. Firestore aplica las reglas y el SDK devuelve el ID tras la confirmación.
5. Si todo va bien, el ViewModel copia el ID al alimento, lo añade a su lista observable y cierra el diálogo. Compose vuelve a mostrar la lista y las estadísticas con el nuevo estado. Si falla, conserva el formulario y permite reintentar.

Las pruebas instrumentadas de `FridgeViewModelTest` sustituyen las funciones de acceso a datos por respuestas controladas. Así se comprueba la espera, el bloqueo de duplicados y el reintento sin escribir en Firebase. La verificación con un proyecto real se realiza por separado.

## Documentos de alimentos

Cada documento vive en `users/{userId}/foods/{foodId}`. El SDK genera `foodId` al guardar. En Kotlin se expone como `Food.id`, obtenido del documento al leerlo.

| Campo de Firestore | Tipo y origen |
| --- | --- |
| `name` | Texto con el nombre. |
| `category` | Texto con la categoría seleccionada. Los documentos previos conservan el texto que se escribió en el formulario antiguo. |
| `quantity` | Texto con la cantidad y la unidad, por ejemplo «500 g». |
| `expirationDate` | Timestamp que representa la medianoche UTC del día de caducidad. La lectura usa UTC para conservar ese día aunque cambie la zona horaria. |
| `createdAt` | Timestamp generado por el servidor al escribir. |
| `outcome` | Campo opcional. `CONSUMED` indica consumo y `DISCARDED` indica descarte. Su presencia retira la ficha del inventario activo. |

La reposición al retirar guarda el motivo y crea el pendiente en un lote atómico. Para trasladar una compra, una transacción verifica que el pendiente exista, crea el alimento con su caducidad y elimina el pendiente. La conexión con un proyecto real requiere publicar las reglas descritas en la [configuración de Firebase](DEVELOPMENT.md#configurar-firebase).
