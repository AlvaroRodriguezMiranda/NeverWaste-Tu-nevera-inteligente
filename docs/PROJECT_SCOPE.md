# Alcance del producto

NeverWaste ayuda a saber qué alimentos hay disponibles, cuáles conviene consumir pronto y qué comprar. El MVP guardará los datos de cada cuenta en Firebase y debe ser cómodo en móvil y fácil de explicar en una defensa académica.

## MVP previsto

La primera pantalla tiene preparada la consulta del inventario de la cuenta anónima. Los ejemplos aparecen en la vista previa. Estos son los criterios completos del MVP.

| Funcionalidad | Evidencia mínima para aceptarla |
| --- | --- |
| Añadir y consultar alimentos | Un alimento válido aparece en el inventario; estado vacío comprensible |
| Editar y eliminar | Los cambios afectan al alimento correcto; cancelación sin pérdida accidental |
| Cantidades y categorías | Datos guardados, mostrados y validados con reglas documentadas |
| Fecha de caducidad | Selección y presentación claras, sin depender de comparar textos |
| Próximos a caducar | Regla acordada y tests de límites: ayer, hoy y umbral |
| Lista de la compra | Añadir, marcar y eliminar elementos |
| Cuenta de usuario | Firebase Authentication inicia una sesión anónima y la reutiliza al volver a abrir la app |
| Guardado en Cloud Firestore | El inventario y la compra de la cuenta se recuperan al volver a abrir la aplicación |
| Protección de datos | Las reglas de seguridad de Firebase permiten el acceso al propietario y rechazan lecturas y escrituras de otras cuentas o sin sesión |

«Mi nevera» muestra en verde fechas a más de tres días de calendario, en amarillo fechas de uno a tres días y en rojo caducidades de hoy o anteriores. Queda por acordar cómo validará el formulario los campos, las cantidades, las categorías y las fechas pasadas. Las etiquetas de caducidad ayudan a organizar; no certifican la seguridad de un alimento.

## Opciones posteriores al MVP

Estadísticas, historial de productos consumidos/desperdiciados, notificaciones y mejoras de experiencia. Solo abordarlas tras validar el MVP y su defensa.

## Fuera del alcance actual

Servicios de pago, IA y almacenamiento local persistente como solución principal.

## Criterio de entrega

El flujo debe poder demostrarse con una cuenta, datos recuperables de Firestore y acceso aislado por usuario. Debe tratar los errores previsibles y mantener una interfaz accesible. Cada funcionalidad debe incluir una explicación que los estudiantes comprendan. Las reglas de caducidad y de acceso requieren pruebas.
