# Explicación para la defensa académica

## De la Activity a la pantalla

Android llama a `MainActivity.onCreate` al abrir la aplicación. La Activity obtiene la fecha local y monta Compose con `setContent`. En `onStart` verifica la configuración de Firebase y pide al `FridgeViewModel` que cargue los alimentos. El ViewModel actualiza su estado mediante `mutableStateOf`. Compose vuelve a dibujar la parte de la pantalla que lee ese estado.

## Alimentos y caducidad

`Food` es una `data class` Kotlin con ID, nombre, categoría, cantidad, fecha de caducidad y fecha de creación. La cantidad conserva su unidad como texto. El ID queda vacío antes del alta y la fecha de creación se obtiene del servidor. `ExpirationStatus` es un `enum class` con los cuatro estados posibles.

`expirationStatus` recibe la fecha de caducidad y el día de referencia. `dayKey` convierte cada fecha en un entero AAAAMMDD para ordenar por año, mes y día. La hora queda fuera de la comparación. Se calcula el límite de tres días con `Calendar.add`, que maneja los saltos de mes y año. Los días anteriores y hoy aparecen en rojo, los siguientes tres días en amarillo y los posteriores en verde. `Calendar` está disponible en el mínimo de Android que admite el proyecto.

## Interfaz declarativa

- `FridgeScreen` aloja el contenido en un `Scaffold`. Aplica su padding para respetar las barras del sistema y usa `LazyColumn` para componer las filas según se necesiten al desplazarse.
- `FridgeSummary` muestra el tamaño de la lista con el singular o plural de los recursos. Muestra «Datos de ejemplo temporales» cuando recibe `showSampleLabel = true`.
- `FoodCard` muestra nombre, cantidad y fecha formateada. Pasa el estado calculado a `ExpirationBadge`, que representa cada estado mediante una etiqueta y un fondo de color.
- `EmptyFridge` explica qué se verá cuando haya alimentos. Aparece cuando la lista está vacía.
- `FridgePreview` y `EmptyFridgePreview` pasan datos de ejemplo y una lista vacía a la misma pantalla. Android Studio puede renderizarlas con `@Preview`.
- El botón «+» abre `AddFoodDialog`. `rememberSaveable` conserva los campos al cambiar la orientación. «Guardar» requiere tres textos completos y una fecha elegida con el selector del sistema.
- `FridgeViewModel.save` bloquea el envío mientras espera la confirmación de Firestore. Ante un error el diálogo sigue abierto con los valores escritos. Tras el éxito, se cierra y se vuelve a cargar la lista.

## Qué ocurre en Firebase

- El plugin Google Services convierte los datos de `app/google-services.json` en recursos Android para inicializar el SDK. El BoM alinea las versiones de Authentication y Firestore.
- `signedInUser` comprueba `currentUser`. Si hay una sesión en curso, reutiliza la misma tarea. Cuando hace falta una sesión nueva, `signInAnonymously` obtiene un usuario con UID sin pedir credenciales.
- `foodsFor` construye la colección del UID autenticado. `saveFood` comprueba los campos, envía el alimento con `add` y devuelve el ID generado. `toUtcDate` conserva el día de caducidad al convertirlo al timestamp que se guarda. `serverTimestamp` registra la fecha de creación en el servidor.
- `loadFoods` pide los documentos al servidor y construye una `List<Food>`. Una `Task` representa una operación asíncrona. `onSuccessTask` encadena pasos solo si el anterior tuvo éxito, y `addOnCompleteListener` permite mostrar la lista o un mensaje de error.
- `firestore.rules` usa el UID que llega con la autenticación. Permite leer y crear en la ruta propia. La creación exige los campos del modelo y el timestamp de la solicitud. Las reglas se evalúan en Firestore cuando se publican en el proyecto.

## Preguntas probables

| Pregunta | Respuesta |
| --- | --- |
| ¿Por qué clonar el calendario? | `Calendar` es mutable. La copia permite sumar días sin mover la fecha de referencia. |
| ¿Qué sucede exactamente al tercer día? | Sigue dentro del intervalo amarillo. El cuarto día es verde. |
| ¿Por qué pasar `today` como parámetro? | Todas las tarjetas usan la misma referencia. Las pruebas pueden fijar fechas conocidas y repetibles. |
| ¿Qué hace un `Modifier`? | Encadena ajustes de tamaño, espaciado o accesibilidad sobre un componente. |
| ¿Qué pasa si se vacía la lista? | Compose selecciona la rama `EmptyFridge` cuando recibe una lista vacía. |
| ¿Qué protege el inventario si alguien cambia la ruta en el cliente? | Firestore compara el UID autenticado con el UID de la ruta. Una ruta ajena queda denegada aunque el cliente intente consultarla. |
| ¿Cuál es la diferencia entre caducidad y creación? | La caducidad es un día de calendario. La creación es el instante que registra el servidor. |
| ¿Qué diferencia hay entre cerrar la app y borrar sus datos? | Al cerrar y abrir, el SDK puede reutilizar la sesión. Borrar los datos de la app elimina la sesión local y el siguiente inicio anónimo puede obtener otro UID. |

`ExpirationStatusTest` comprueba ayer, hoy, mañana, tres y cuatro días cruzando de año. Su segunda prueba verifica el intervalo durante un febrero bisiesto. Las vistas previas sirven para inspeccionar el diseño desde Android Studio.
