# Alcance del producto

NeverWaste ayuda a saber qué alimentos hay disponibles, cuáles conviene consumir pronto y qué comprar. La versión de entrega guarda los datos de cada cuenta en Firebase.

## Funcionalidades de la entrega

«Mi nevera» se abre después del acceso y consulta el inventario de la cuenta activa. La tabla recoge el comportamiento que se debe poder demostrar.

| Funcionalidad | Evidencia mínima para aceptarla |
| --- | --- |
| Añadir y consultar alimentos | Un alimento válido aparece en el inventario; estado vacío comprensible |
| Cambiar cantidad y retirar | Se actualiza la ficha elegida. Al guardar cero se confirma consumo o descarte. |
| Cantidades y categorías | Datos guardados, mostrados y validados con reglas documentadas |
| Fecha de caducidad | Selección y presentación claras, sin depender de comparar textos |
| Próximos a caducar | Regla acordada y tests de límites: ayer, hoy y umbral |
| Lista de la compra | Apuntar, quitar, reponer al retirar y trasladar lo comprado a la nevera |
| Cuenta de usuario | Registro y acceso con correo y contraseña, acceso con Google, recuperación por correo y cierre de sesión |
| Guardado en Cloud Firestore | El inventario y la compra de la cuenta se recuperan al volver a abrir la aplicación |
| Protección de datos | Las reglas de seguridad de Firebase permiten el acceso al propietario y rechazan lecturas y escrituras de otras cuentas o sin sesión |

«Mi nevera» ordena por fecha de caducidad, de la más antigua a la más lejana. Destaca en rojo los alimentos caducados o que caducan hoy, en naranja los que caducan en 1–3 días, en amarillo los de 4–10 días y en verde los de 11 días o más. El filtro «Caducan pronto» muestra los que caducan entre hoy y dentro de 10 días, ambos incluidos.

El alta requiere elegir una categoría del desplegable. El catálogo incluye frutas, verduras, legumbres, carnes, pescados, huevos, lácteos, alternativas vegetales, cereales, frutos secos, aceites, condimentos, platos preparados, aperitivos, bebidas y «Otros». La cantidad sigue siendo texto con unidad.

## Estadísticas del inventario

La barra inferior permite alternar entre Mi nevera, Estadísticas, Compra y Ajustes. En Ajustes se elige un modo de apariencia que se conserva en el dispositivo. Las gráficas cuentan los alimentos activos de la cuenta por caducidad y categoría. Al cambiar una cantidad a cero, el usuario confirma si consumió o desechó el alimento. Estadísticas muestra el total de fichas desechadas.

## Avisos de caducidad

NeverWaste avisa si un alimento activo caduca en tres días, mañana o ese mismo día, cuando Android permite las notificaciones. Comprueba los avisos al cargar o cambiar el inventario y en segundo plano con conexión.

## Limitaciones

- El inventario carga desde el servidor y el uso conectado requiere acceso a Firebase. No se garantiza el funcionamiento completo sin conexión.
- En una ficha existente se puede cambiar la cantidad o registrar la retirada. Editar el nombre, la categoría o la fecha queda fuera de esta versión.
- La cantidad se guarda como texto libre con unidad. Las estadísticas cuentan fichas, sin calcular peso, volumen, coste ni tendencias por fecha. Tampoco hay una pantalla de historial de retiradas.
- Los avisos requieren permiso y disponibilidad de red para la comprobación en segundo plano. El trabajo se solicita cada seis horas y Android decide cuándo lo ejecuta, por lo que la app no garantiza una hora de entrega.

## Criterio de entrega

El flujo debe poder demostrarse con una cuenta, datos recuperables de Firestore y acceso aislado por usuario. Debe tratar los errores previsibles y mantener una interfaz accesible. Cada funcionalidad debe incluir una explicación que los estudiantes comprendan. Las reglas de caducidad y de acceso requieren pruebas.
