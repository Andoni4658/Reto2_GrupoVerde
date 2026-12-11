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

El botón de nuevo pedido abre el catálogo con el club seleccionado; no se implementa
el resto del flujo de pedidos de las diapositivas siguientes.

## Pruebas en el emulador

`PartnersFlujoTest` comprueba el buscador, la ficha, el historial, el catálogo,
la validación, el alta, la edición y la eliminación. Con la API encendida ejecuta
`listaFichaAltaYGestion`. Para `cacheSinApi`, sincroniza primero y detén la API;
pasa el argumento de instrumentación `partnersOffline=true` al ejecutar ese método.