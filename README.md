# API REST DecaSport Clubs — Reto 2 PSP

API con Node.js y Express para comerciales, partners, categorías, productos y pedidos. Los datos se guardan en ficheros JSON (`DATOS_API`).

## Puesta en marcha

1. `npm install`
2. `npm run token` — crea el token, lo muestra una vez y guarda su hash en `.env`
3. `npm start` — arranca en http://localhost:3000

Las peticiones de prueba están en `pruebas.http` (REST Client) y los resultados en [PRUEBAS.md](PRUEBAS.md).

## Endpoints

`:recurso` = `comerciales`, `partners`, `categorias`, `productos` o `pedidos`.

| Ruta | Respuestas |
|---|---|
| GET `/api/:recurso` | 200 |
| GET `/api/:recurso/:id` | 200, 404 |
| GET `/api/:recurso/codigo/:codigo` | 200, 404 |
| GET `/api/partners/:id/pedidos` | 200, 404 |
| POST `/api/:recurso` | 201, 400, 404, 409 |
| PUT `/api/:recurso/:id` | 200, 400, 404 |
| PUT `/api/pedidos/:codigo/enviar` | 200, 404, 409 |
| PUT `/api/pedidos/:codigo/cancelar` | 200, 404, 409 |
| DELETE `/api/:recurso/:id` | 200, 404, 409 |

POST, PUT y DELETE necesitan la cabecera `Authorization: Bearer <token>`: 401 si falta, 403 si no es válido y 503 si el servidor no tiene token configurado.

## Reglas de negocio

- **Crear pedido:** 404 si no existe el partner, el comercial o un producto; 409 si alguno está inactivo o no hay existencias. Resta existencias y suma 1 a `pedidosPendientes` del partner.
- **Enviar o cancelar:** solo si está Pendiente (si no, 409). Resta 1 a `pedidosPendientes`. Cancelar también devuelve las existencias.
- **Borrar da 409:** partner, producto o comercial con pedidos pendientes; comercial con partners; categoría con productos; pedido no cancelado.

## Explicaciones para la defensa

**¿Por qué el middleware va antes de las rutas?** Express ejecuta de arriba abajo. Si una ruta contesta, lo de debajo no se ejecuta: no habría log y `req.body` sería `undefined`.

**¿Por qué `res.on('finish')`?** Porque al pasar por el logger la ruta aún no ha contestado. Con `finish` se lee el código final, sin tocar la respuesta.

**¿Cómo funciona el token?** `comprobarToken` es un middleware que se pone solo en POST, PUT y DELETE. El servidor no guarda el token, guarda su hash SHA-256 (no se puede deshacer). Calcula el hash del token que llega y lo compara.

**¿Qué pasa con los ids al borrar?** No se repiten. Con `length + 1` se podría repetir un id después de borrar; por eso el último usado se guarda en `contadores.json`.

**¿Qué es `some()`?** Devuelve `true` si al menos un elemento cumple la condición. Sirve para saber si hay dependencias sin necesitar el elemento.

**¿Cómo se guarda sin corromper el JSON?** `guardar()` escribe primero un `.tmp` completo y luego lo renombra encima del bueno. Si falla al escribir, el bueno sigue intacto. Si OneDrive bloquea el renombrado, se copia encima; en ese caso concreto, un corte justo durante la copia sí podría dañarlo.

**¿Y si falla al guardar el segundo fichero?** Todos se guardan en la misma petición, uno detrás de otro, y todas las comprobaciones se hacen antes de cambiar nada. Si aun así fallara el segundo, los datos quedarían a medias. Para evitarlo habría que copiar antes los ficheros y, si algo falla, restaurarlos en un `catch`; con una base de datos se usaría una transacción.

**¿`require()` o `fs.readFileSync()`?** `require()` lee el JSON una vez y lo guarda en caché: si el fichero se cambia a mano, hay que reiniciar para verlo. `readFileSync` lo lee cada vez. Aquí vale `require` porque solo el servidor cambia los ficheros y el array en memoria se actualiza a la vez.

**¿Y la concurrencia?** Node tiene un solo hilo para nuestro JavaScript. Como cada ruta es síncrona, termina antes de que empiece otra, así que dos pedidos no pueden gastar las mismas existencias. Con varios procesos habría que sincronizarlos.

## Uso de IA

Se ha utilizado Claude Code para programar la API, las pruebas y esta documentación a partir del enunciado y la rúbrica.
