# DecaSport · pantallas 4, 5 y 6

Desde el menú de un comercial, abre **Partners**. La lista muestra lo guardado en SQLite
mientras consulta `GET /partners` en segundo plano. Pulsa sobre el aviso para reintentar.
La ficha abre el marcador o un borrador de email, consulta sus pedidos por ID,
permite editar/eliminar y abre el catálogo con el partner elegido. El alta valida
el email al escribir, guarda localmente con fecha de hoy y simula la confirmación.

## API de prueba

Desde la carpeta del proyecto, ejecuta `python demo/api_partners.py` en el PC y mantenlo
abierto. En el emulador, ejecuta la variante `debug` y entra en **Partners**.
Los cinco ejemplos del PDF y los dos pedidos de Txori llegan de esa API por HTTP.
Para comprobar el modo sin conexión, detén el servidor y pulsa el estado de sincronización.
En una instalación nueva, la lista no tiene datos hasta el primer GET correcto o un alta local.

No hay API oficial configurada. Para integrarla, pon su URL base HTTPS en
`app/src/main/res/values/partners.xml` y en la variante debug si también debe usarla.
La respuesta esperada es una lista o un objeto `{"partners": [...]}`:
`id`, `nombre` y, opcionalmente, `direccion`, `municipio`, `telefono`, `email`,
`comercial`, `nuevo`, `fecha_alta`, y `pedidos` (con `numero`, `fecha`, `estado`
e `importe_centimos`). Los cambios locales se conservan al sincronizar y el
envío de bienvenida no manda correos reales.

El botón de nuevo pedido abre el catálogo con el club seleccionado. Desde el carrito,
«Ver resumen del pedido» abre la pantalla 10, que guarda el pedido al confirmar.

## Pantallas 10, 11 y 12

- **10 · Resumen** (`ResumenPedidoActivity`): al confirmar guarda en `pedidos`, `lineas_pedido`
  y `jugadores` dentro de una transacción, vacía el carrito y vuelve al menú.
- **11 · Agenda** (`AgendaActivity`): tarjeta Agenda del menú. Visitas del comercial por día.
- **12 · Nueva visita** (`NuevaVisitaActivity`): fecha, hora, partner, tipo y notas; INSERT en `visitas`.

La base `decasport_partners.db` pasa a la versión 2: `onUpgrade` añade las tablas nuevas sin borrar datos.

## Pruebas en el emulador

`PartnersFlujoTest` comprueba el buscador, la ficha, el historial, el catálogo,
la validación, el alta, la edición y la eliminación. Con la API encendida ejecuta
`listaFichaAltaYGestion`. Para `cacheSinApi`, sincroniza primero y detén la API;
pasa el argumento de instrumentación `partnersOffline=true` al ejecutar ese método.
## Pantalla 13

- **13 · Enviar a delegación** (`EnviarActivity`): tarjeta Enviar del menú. Lee de SQLite los pedidos
  de hoy del comercial (con líneas y jugadores) y los partners que ha dado de alta hoy
  (`PartnersDb.pedidosDelDia` y `partnersNuevosDelDia`). `Exportador` genera
  `pedidos_AAAA-MM-DD` y `partners_nuevos_AAAA-MM-DD` en JSON o CSV (`;` y decimales con coma)
  dentro de `getExternalFilesDir("exportaciones")`.
- El botón abre el correo con `ACTION_SEND_MULTIPLE`: destinatario `deleg_email`, asunto, cuerpo
  con el resumen y los dos ficheros adjuntos mediante el `FileProvider` declarado en el Manifest
  (`res/xml/rutas_exportacion.xml`). Si hoy no hay nada que enviar, el botón queda desactivado.

## Ajustes para que la app coincida con el mockup

- **Login** (`LoginActivity`): valida contra la tabla `comerciales` de SQLite (versión 3 de
  `decasport_partners.db`), con la contraseña guardada como hash SHA-256. Usuarios de prueba:
  `admin/admin` y cada comercial con su nombre en minúsculas (`marko/marko`...). Se oculta el
  acceso de cliente del Reto 1: el enunciado dice que solo entran comerciales.
- **Tarjeta Pedidos** del menú: abre un diálogo para elegir el partner (`ElegirPartner`) y luego
  el catálogo, igual que el botón «Nuevo pedido» de la ficha. Antes abría la lista del Reto 1.
- **Gestión** (`GestionActivity`): «Gestionar partners» abre la pantalla 4 (alta, edición, baja y
  consulta). Para pedidos: lista de los guardados, detalle con sus líneas, cambiar estado,
  eliminar (con sus líneas y jugadores) y «+ Nuevo pedido».
- Los textos de catálogo, ficha y carrito pasan de los layouts a `strings_pantallas_7_9.xml`.
