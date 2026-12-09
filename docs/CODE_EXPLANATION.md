# Explicación para la defensa académica

## De la Activity a la pantalla

Android llama a `MainActivity.onCreate` al abrir la aplicación. La Activity inicializa Firebase y monta Compose. El estado de `AuthViewModel` indica si corresponde mostrar `AuthScreen` o «Mi nevera». Al cambiar el UID, `FridgeViewModel.selectAccount` vacía la lista y registra un nuevo número de sesión. Las respuestas asíncronas anteriores se descartan.

## Apariencia

Al abrir la aplicación, `MainActivity` lee la preferencia del dispositivo desde `SharedPreferences`. `ThemeMode` representa las tres opciones y, si falta el valor guardado, se usa `SYSTEM`. En este modo, `isSystemInDarkTheme()` decide qué paleta corresponde.

`SettingsScreen` recibe el modo actual y una función que comunica la opción elegida a `MainActivity` a través de `InventoryNavigation`. Al cambiar `mutableStateOf`, Compose actualiza `FridgeManagerTheme`, que envuelve las pantallas y los diálogos. La Activity también ajusta los iconos de las barras del sistema. El selector de fecha es un diálogo nativo y toma el modo efectivo del tema de Compose para elegir su estilo Android.

**¿Por qué se mantiene al cerrar la app?** `SharedPreferences` guarda el nombre de la opción en el dispositivo. `apply()` actualiza la preferencia en memoria y escribe en disco de forma asíncrona. La elección se comparte entre las cuentas que usen esa instalación.

## Alimentos y caducidad

`Food` es una `data class` Kotlin con ID, nombre, categoría, cantidad, fecha de caducidad y fecha de creación. La cantidad conserva su unidad como texto. El ID queda vacío antes del alta y la fecha de creación se obtiene del servidor. `ExpirationStatus` es un `enum class` con los cinco estados posibles.

`expirationStatus` recibe la fecha de caducidad y el día de referencia. `dayKey` convierte cada fecha en un entero AAAAMMDD para ordenar por año, mes y día. La hora queda fuera de la comparación. `dayKeyAfter` calcula los límites de 3 y 10 días con `Calendar.add`, que maneja los saltos de mes y año. `foodsByExpiration` devuelve una lista ordenada y aplica el filtro cuando está activo.

## Escanear un producto y guardarlo

1. El botón de **Mi nevera** y el del formulario pasan por `MainActivity.openBarcodeScanner`. El adaptador de Google Code Scanner abre la cámara de Google Play Services y devuelve el resultado. NeverWaste valida el dígito de control, amplía UPC-E a GTIN-12 y añade el cero inicial de UPC-A para consultar como EAN-13. El código se conserva como texto.
2. `FridgeViewModel` pide el producto a `OpenFoodFactsRepository`. Un GET asíncrono obtiene JSON. El parser lee nombre español o general, etiquetas de categorías y URL frontal. Un producto ausente puede registrarse a mano con el código. Si falla la red o se cancela la cámara, se puede seguir con el borrador existente.
3. `AddFoodDialog` reutiliza su lógica de validación. Solo sugiere una categoría cuando la correspondencia es única y conserva la cantidad y la fecha introducidas. Coil muestra la fotografía y reutiliza su caché. El usuario puede editar los campos sugeridos y confirma el alta con **Guardar**.
4. `FirebaseFoodStore` incluye el código y la URL cuando están disponibles. Firestore crea un ID independiente para cada lote. El campo `imageUrl` contiene una dirección HTTPS. Coil descarga y guarda sus copias de caché en el dispositivo.

**¿Cómo se comprueba sin cámara ni Internet?** La consulta y el parser están separados del escáner. Las pruebas proporcionan códigos, respuestas JSON y resultados de Firebase simulados.

**¿Por qué puede quedar vacía la categoría?** Open Food Facts admite categorías más detalladas y un producto puede pertenecer a varias. Solo se elige una categoría si las etiquetas reconocidas coinciden.

## Interfaz declarativa

- `FridgeScreen` aloja el contenido en un `Scaffold`. Aplica su padding para respetar las barras del sistema y usa `LazyColumn` para componer las filas según se necesiten al desplazarse.
- `FridgeHeader` reúne el título y el recuento. Dibuja el degradado verde y usa el singular o plural de los recursos. Muestra «Datos de ejemplo temporales» cuando recibe `showSampleLabel = true`.
- `FridgeManagerTheme` centraliza las paletas claras y oscuras. Material 3 usa los colores del tema en el botón de alta y el formulario.
- `FoodCard` muestra nombre, cantidad y fecha formateada. Pasa el estado calculado a `ExpirationBadge`, que representa cada estado mediante una etiqueta y un fondo de color.
- `EmptyFridge` explica qué se verá cuando haya alimentos. Aparece cuando la lista está vacía.
- `FridgePreview` y `EmptyFridgePreview` pasan datos de ejemplo y una lista vacía a la misma pantalla. Android Studio puede renderizarlas con `@Preview`.
- El botón «+» abre `AddFoodDialog`. `rememberSaveable` conserva los campos al cambiar la orientación. «Guardar» requiere tres textos completos y una fecha elegida con el selector del sistema.
- `FridgeViewModel.save` bloquea el envío mientras espera la confirmación de Firestore. Ante un error el diálogo sigue abierto con los valores escritos. Tras el éxito, `Food.copy` combina el borrador con el ID devuelto por Firestore y el ViewModel lo incorpora a la lista. La siguiente carga recupera la fecha de creación.

## Qué ocurre en Firebase

- El plugin Google Services convierte los datos de `app/google-services.json` en recursos Android para inicializar el SDK. El BoM alinea las versiones de Authentication y Firestore.
- `AuthViewModel` coordina las acciones y traduce sus resultados en mensajes. `FirebaseAccountStore` llama al SDK para registrar, iniciar y cerrar sesión. En la recuperación Firebase envía el enlace y gestiona el cambio de contraseña.
- `GoogleSignIn.kt` solicita un token mediante Credential Manager. El almacén de cuentas se lo entrega a Firebase como credencial de Google. Al registrar una sesión anónima anterior, el almacén puede vincular el correo o Google para conservar el UID.
- `GoogleSignInButton` muestra el logotipo oficial de Google y recibe el estado habilitado y la acción del formulario. `SignOutButton` muestra el icono de salida en la cabecera de «Mi nevera» y llama a la acción que recibe de `MainActivity`.
- `InventoryNavigation` guarda la pestaña activa con `rememberSaveable`. `SaveableStateProvider` conserva el filtro de «Mi nevera» al visitar estadísticas y volver. Al cambiar de cuenta, `MainActivity` usa el UID como clave de composición y empieza en «Mi nevera».
- `FoodCategoryDropdown` muestra el catálogo con el menú desplegable de Material 3. La opción elegida vuelve a `AddFoodDialog`, donde se guarda en el estado del formulario y pasa a `foodFromForm` al construir el alimento.
- `ChangeQuantityDialog` carga la cantidad actual. `FridgeViewModel.changeQuantity` valida el texto y pide a `FirebaseFoodStore.updateQuantity` que actualice ese campo en el documento existente. Tras la confirmación, el ViewModel actualiza la tarjeta por ID. Si el guardado falla, mantiene el diálogo abierto para reintentar.
- Cuando la cantidad es cero, el diálogo pide el motivo. El ViewModel espera a que Firestore confirme `outcome` antes de retirar la ficha. Al cargar, reconstruye la nevera con las fichas activas y cuenta las que tengan `DISCARDED`.
- `ShoppingViewModel` escucha los cambios de la lista de la cuenta. Al reponer un alimento retirado, `retireAndRestock` guarda en un lote el motivo y el pendiente. `storePurchase` usa una transacción para que dos dispositivos no puedan trasladar dos veces el mismo pendiente.
- `expirationReminder` compara la fecha del alimento con hoy, mañana y dentro de tres días. `ExpirationNotifications` crea el canal y registra un trabajo con `JobScheduler`. La interfaz comprueba también los avisos después de cargar o cambiar el inventario.
- `inventoryStatistics` reutiliza `expirationStatus`, agrupa las categorías ignorando mayúsculas y ordena sus recuentos. `StatisticsScreen` usa la fracción de cada grupo para calcular la longitud de las barras y el ángulo de los arcos. `ExpirationChart` dibuja el anillo con `Canvas`. Ambas pantallas reciben los mismos alimentos y se actualizan cuando Firestore confirma un alta.
- `FirebaseFoodStore` exige una cuenta activa para acceder al inventario. `signedInUid` obtiene su UID a través del almacén de cuentas o devuelve una tarea con error.
- `foodsFor` construye la colección del UID autenticado. `saveFood` comprueba los campos, envía el alimento con `add` y devuelve el ID generado. `toUtcDate` conserva el día de caducidad al convertirlo al timestamp que se guarda. `serverTimestamp` registra la fecha de creación en el servidor.
- `loadFoods` pide los documentos al servidor y construye una `List<Food>`. Una `Task` representa una operación asíncrona. `onSuccessTask` encadena pasos solo si el anterior tuvo éxito, y `addOnCompleteListener` permite mostrar la lista o un mensaje de error.
- `firestore.rules` usa el UID que llega con la autenticación. Permite leer y crear en la ruta propia. La creación exige los campos del modelo y el timestamp de la solicitud. Las reglas se evalúan en Firestore cuando se publican en el proyecto.

## Preguntas probables

| Pregunta | Respuesta |
| --- | --- |
| ¿Por qué clonar el calendario? | `Calendar` es mutable. La copia permite sumar días sin mover la fecha de referencia. |
| ¿Qué sucede en los límites? | El tercer día sigue siendo urgente. Del cuarto al décimo se muestra «Fecha de caducidad cercana». Desde el undécimo se muestra «Queda mucho». |
| ¿Por qué pasar `today` como parámetro? | Todas las tarjetas usan la misma referencia. Las pruebas pueden fijar fechas conocidas y repetibles. |
| ¿Qué hace un `Modifier`? | Encadena ajustes de tamaño, espaciado o accesibilidad sobre un componente. |
| ¿Qué pasa si se vacía la lista? | Compose selecciona la rama `EmptyFridge` cuando recibe una lista vacía. |
| ¿Qué protege el inventario si alguien cambia la ruta en el cliente? | Firestore compara el UID autenticado con el UID de la ruta. Una ruta ajena queda denegada aunque el cliente intente consultarla. |
| ¿Cuál es la diferencia entre caducidad y creación? | La caducidad es un día de calendario. La creación es el instante que registra el servidor. |
| ¿Cómo recupera alguien su nevera en otro móvil? | Al iniciar sesión con la misma cuenta, Firebase devuelve el mismo UID y la app consulta su ruta en Firestore. |
| ¿Cómo se evita ver datos de la cuenta anterior? | Las reglas controlan el acceso por UID en Firestore. El ViewModel vacía su estado al cambiar de cuenta e ignora las respuestas que lleguen tarde. |
| ¿Qué mide cada barra de Estadísticas? | Cada ficha cuenta como un alimento. La longitud es el recuento del grupo dividido por el total. Un alimento caducado señala riesgo y el desperdicio real requiere registrar su descarte. |
| ¿Estadísticas vuelve a consultar Firestore? | Usa la lista que ya cargó `FridgeViewModel`. Si el inventario cambia, Compose vuelve a calcular los recuentos sobre esa lista. |
| ¿Por qué un aviso puede aparecer más tarde? | Android decide cuándo ejecutar el trabajo periódico según la red y el estado del dispositivo. También se comprueba al abrir la nevera y al guardar un alimento. |
| ¿Por qué se pide caducidad al pasar una compra a la nevera? | El pendiente solo registra qué se quiere comprar. La ficha de la nevera necesita la caducidad del alimento que se compró. |

`ExpirationStatusTest` comprueba los límites de 3 y 10 días, el orden, el filtro y los cambios de año y mes bisiesto. Las vistas previas permiten inspeccionar las etiquetas desde Android Studio.
