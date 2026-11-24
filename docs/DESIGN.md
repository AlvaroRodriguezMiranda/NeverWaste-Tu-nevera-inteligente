# Guía visual propuesta

Esta guía orienta futuras pantallas; no se ha aplicado un rediseño. La paleta actual es la morada de plantilla, con colores dinámicos en Android 12+.

- **Identidad:** alimentación y sostenibilidad; proponer verde como acento y superficies neutras. Validar contraste en claro/oscuro antes de fijar colores. Decidir explícitamente cómo convivirá la marca con los colores dinámicos.
- **Navegación:** inventario y compra como destinos fáciles de reconocer; mantener visible la acción de añadir. Introducir navegación solo cuando existan varias pantallas.
- **Inventario:** nombre como información principal; cantidad, categoría y fecha legibles. Estado vacío con explicación y acción «Añadir alimento».
- **Caducidades:** «Mi nevera» usa etiquetas de texto y fondos rojo, amarillo y verde según la regla documentada en [alcance](PROJECT_SCOPE.md).
- **Formularios:** pocos campos, etiquetas permanentes, cantidades con unidad clara, selector de fecha y errores junto al campo. Conservar entradas al corregir un error y evitar borrados accidentales.
- **Accesibilidad:** usar componentes Material 3, objetivos táctiles de al menos 48 dp, texto escalable y descripciones para iconos con acción. Probar TalkBack, fuente grande y contraste; no comunicar nada solo mediante color.
- **Móvil:** respetar insets y teclado, permitir desplazamiento cuando haga falta y comprobar pantallas pequeñas, orientación y modo oscuro. Centralizar textos visibles en recursos al crear funcionalidades.

Para aceptar una pantalla: captura real tras implementación, recorrido de la acción principal, estado vacío, error y comprobación de fuente grande. No crear capturas ficticias.
