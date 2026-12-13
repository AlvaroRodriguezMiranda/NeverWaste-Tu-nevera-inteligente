# Guía visual

«Mi nevera» usa un encabezado verde bosque, superficies claras u oscuras según la opción de Apariencia y tarjetas con bordes suaves. El encabezado reúne el título, el recuento y la acción «Cerrar sesión», que se muestra con texto e icono cuando hay una sesión activa.

- **Identidad.** Paleta verde propia de NeverWaste en ambos modos. El tema Material 3 mantiene los colores de la app al cambiar el fondo de pantalla del móvil.
- **Acceso.** La pantalla destaca el título del formulario y separa el acceso con correo del botón blanco con la G oficial de Google. [Guía de marca de Google](https://developers.google.com/identity/branding-guidelines)
- **Navegación.** La barra inferior muestra «Mi nevera», «Estadísticas», «Compra» y «Ajustes» después de iniciar sesión. «Mi nevera» es el inicio y contiene la acción principal «Añadir alimento».
- **Ajustes.** La sección Apariencia usa un grupo de selección única para claro, oscuro y sistema. La opción activa se indica con un botón de radio.
- **Compra.** Cada pendiente muestra el nombre, la cantidad si se indicó y las acciones para pasarlo a la nevera o quitarlo de la lista.
- **Estadísticas.** La gráfica de anillo muestra la proporción de cada estado de caducidad, con el total en el centro y una leyenda con los recuentos. Las barras horizontales comparan las categorías. Las etiquetas y cifras permiten leer los datos sin depender del color.
- **Inventario:** nombre como información principal; cantidad, categoría y fecha legibles. Cada ficha ofrece «Cambiar cantidad». Al guardar cero, el diálogo pide confirmar consumo o descarte. El estado vacío explica cómo añadir un alimento.
- **Caducidades.** «Mi nevera» ordena por fecha y distingue los estados mediante texto y color. El filtro «Caducan pronto» muestra las caducidades desde hoy hasta dentro de 10 días. Consulta la [regla de caducidad](PROJECT_SCOPE.md).
- **Formularios:** pocos campos, etiquetas permanentes, desplegable de categorías, cantidades con unidad clara, selector de fecha y errores junto al campo. Conservar entradas al corregir un error y evitar borrados accidentales.
- **Accesibilidad:** usar componentes Material 3, objetivos táctiles de al menos 48 dp, texto escalable y descripciones para iconos con acción. Probar TalkBack, fuente grande y contraste; no comunicar nada solo mediante color.
- **Móvil:** respetar insets y teclado, permitir desplazamiento cuando haga falta y comprobar pantallas pequeñas, orientación y modo oscuro. Centralizar textos visibles en recursos al crear funcionalidades.

## Recursos y licencias

- Los iconos de navegación, tema, sesión y avisos están en `res/drawable/` como vectores Android. El icono de inicio utiliza recursos adaptativos y variantes WebP en `res/mipmap-*`. El repositorio no indica una licencia individual para estos recursos.
- `google_g.png` identifica el botón de acceso con Google. Su uso como marca se rige por la guía de identidad. [Guía de marca de Google](https://developers.google.com/identity/branding-guidelines).
- La tipografía usa estilos de Material 3 y `FontFamily.Default` en `ui/theme/Type.kt`. El proyecto no empaqueta archivos de fuentes.
- Los proyectos Kotlin, AndroidX y Firebase Android SDK publican sus fuentes bajo Apache 2.0. JUnit 4.13.2 declara Eclipse Public License 1.0. [Kotlin](https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt) · [AndroidX](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/LICENSE.txt) · [Firebase Android SDK](https://github.com/firebase/firebase-android-sdk/blob/main/LICENSE) · [JUnit 4](https://github.com/junit-team/junit4/blob/r4.13.2/LICENSE-junit.txt).
- El repositorio de NeverWaste carece de un archivo `LICENSE` que declare una licencia general del proyecto.

Las vistas que se deben fotografiar están en la [lista de capturas](../README.md#capturas-de-pantalla).
