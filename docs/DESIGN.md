# Guía visual

«Mi nevera» usa un encabezado verde bosque, superficies claras u oscuras según el sistema y tarjetas con bordes suaves. El encabezado reúne el título, el recuento y la acción «Cerrar sesión», que se muestra con texto e icono cuando hay una sesión activa.

- **Identidad.** Paleta verde propia de NeverWaste en ambos modos. El tema Material 3 mantiene los colores de la app al cambiar el fondo de pantalla del móvil.
- **Acceso.** La pantalla destaca el título del formulario y separa el acceso con correo del botón blanco con la G oficial de Google. [Guía de marca de Google](https://developers.google.com/identity/branding-guidelines)
- **Navegación.** Una barra inferior muestra «Mi nevera» y «Estadísticas» después de iniciar sesión. «Mi nevera» es el inicio y contiene la acción principal «Añadir alimento».
- **Estadísticas.** La gráfica de anillo muestra la proporción de cada estado de caducidad, con el total en el centro y una leyenda con los recuentos. Las barras horizontales comparan las categorías. Las etiquetas y cifras permiten leer los datos sin depender del color.
- **Inventario:** nombre como información principal; cantidad, categoría y fecha legibles. Estado vacío con explicación y acción «Añadir alimento».
- **Caducidades.** «Mi nevera» ordena por fecha y distingue los estados mediante texto y color. El filtro «Caducan pronto» muestra las caducidades desde hoy hasta dentro de 10 días. Consulta la [regla de caducidad](PROJECT_SCOPE.md).
- **Formularios:** pocos campos, etiquetas permanentes, cantidades con unidad clara, selector de fecha y errores junto al campo. Conservar entradas al corregir un error y evitar borrados accidentales.
- **Accesibilidad:** usar componentes Material 3, objetivos táctiles de al menos 48 dp, texto escalable y descripciones para iconos con acción. Probar TalkBack, fuente grande y contraste; no comunicar nada solo mediante color.
- **Móvil:** respetar insets y teclado, permitir desplazamiento cuando haga falta y comprobar pantallas pequeñas, orientación y modo oscuro. Centralizar textos visibles en recursos al crear funcionalidades.

Para aceptar una pantalla: captura real tras implementación, recorrido de la acción principal, estado vacío, error y comprobación de fuente grande. No crear capturas ficticias.
