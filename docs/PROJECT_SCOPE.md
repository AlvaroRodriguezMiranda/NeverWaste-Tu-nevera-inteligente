# Alcance del producto

NeverWaste ayuda a saber qué alimentos hay disponibles, cuáles conviene consumir pronto y qué comprar. El MVP guardará los datos de cada cuenta en Firebase y debe ser cómodo en móvil y fácil de explicar en una defensa académica.

## MVP previsto

«Mi nevera» se abre después del acceso y consulta el inventario de la cuenta activa. Estos son los criterios completos del MVP.

| Funcionalidad | Evidencia mínima para aceptarla |
| --- | --- |
| Añadir y consultar alimentos | Un alimento válido aparece en el inventario; estado vacío comprensible |
| Editar y eliminar | Los cambios afectan al alimento correcto; cancelación sin pérdida accidental |
| Cantidades y categorías | Datos guardados, mostrados y validados con reglas documentadas |
| Fecha de caducidad | Selección y presentación claras, sin depender de comparar textos |
| Próximos a caducar | Regla acordada y tests de límites: ayer, hoy y umbral |
| Lista de la compra | Añadir, marcar y eliminar elementos |
| Cuenta de usuario | Registro y acceso con correo y contraseña, acceso con Google, recuperación por correo y cierre de sesión |
| Guardado en Cloud Firestore | El inventario y la compra de la cuenta se recuperan al volver a abrir la aplicación |
| Protección de datos | Las reglas de seguridad de Firebase permiten el acceso al propietario y rechazan lecturas y escrituras de otras cuentas o sin sesión |

«Mi nevera» ordena por fecha de caducidad, de la más antigua a la más lejana. Destaca en rojo los alimentos caducados o que caducan hoy, en naranja los que caducan en 1–3 días, en amarillo los de 4–10 días y en verde los de 11 días o más. El filtro «Caducan pronto» muestra los que caducan entre hoy y dentro de 10 días, ambos incluidos. Queda por acordar cómo validará el formulario los campos, las cantidades, las categorías y las fechas pasadas.

## Estadísticas del inventario

La barra inferior alterna entre «Mi nevera» y «Estadísticas». Las gráficas cuentan los alimentos de la cuenta: caducados, con caducidad entre hoy y 10 días, con más de 10 días y por categoría. El historial de consumo y descartes queda pendiente.

## Opciones posteriores al MVP

Historial de productos consumidos o desperdiciados, notificaciones y mejoras de experiencia.

## Fuera del alcance actual

Servicios de pago, IA y almacenamiento local persistente como solución principal.

## Criterio de entrega

El flujo debe poder demostrarse con una cuenta, datos recuperables de Firestore y acceso aislado por usuario. Debe tratar los errores previsibles y mantener una interfaz accesible. Cada funcionalidad debe incluir una explicación que los estudiantes comprendan. Las reglas de caducidad y de acceso requieren pruebas.
