# Pruebas de la API

Ejecutadas el 30/11/2026 sobre una copia de los datos iniciales: **117 de 117 correctas.**

En la consola, el logger muestra los 2xx en verde y los 4xx en rojo.

| # | Prueba | Petición | Esperado | Obtenido | Resultado |
|---|---|---|---|---|---|
| 1 | Listado de comerciales, igual que el fichero | `GET /api/comerciales` | 200 | 200 | OK |
| 2 | comerciales: por id | `GET /api/comerciales/1` | 200 | 200 | OK |
| 3 | comerciales: id inexistente | `GET /api/comerciales/99` | 404 | 404 | OK |
| 4 | comerciales: por código | `GET /api/comerciales/codigo/COM001` | 200 | 200 | OK |
| 5 | comerciales: código inexistente | `GET /api/comerciales/codigo/XXX` | 404 | 404 | OK |
| 6 | comerciales: POST sin token | `POST /api/comerciales` | 401 | 401 | OK |
| 7 | comerciales: POST con token inválido | `POST /api/comerciales` | 403 | 403 | OK |
| 8 | comerciales: PUT sin token | `PUT /api/comerciales/1` | 401 | 401 | OK |
| 9 | comerciales: DELETE sin token | `DELETE /api/comerciales/1` | 401 | 401 | OK |
| 10 | comerciales: POST sin cuerpo | `POST /api/comerciales` | 400 | 400 | OK |
| 11 | comerciales: PUT inexistente | `PUT /api/comerciales/99` | 404 | 404 | OK |
| 12 | comerciales: PUT sin cuerpo | `PUT /api/comerciales/1` | 400 | 400 | OK |
| 13 | comerciales: DELETE inexistente | `DELETE /api/comerciales/99` | 404 | 404 | OK |
| 14 | Listado de partners, igual que el fichero | `GET /api/partners` | 200 | 200 | OK |
| 15 | partners: por id | `GET /api/partners/1` | 200 | 200 | OK |
| 16 | partners: id inexistente | `GET /api/partners/99` | 404 | 404 | OK |
| 17 | partners: por código | `GET /api/partners/codigo/PAR001` | 200 | 200 | OK |
| 18 | partners: código inexistente | `GET /api/partners/codigo/XXX` | 404 | 404 | OK |
| 19 | partners: POST sin token | `POST /api/partners` | 401 | 401 | OK |
| 20 | partners: POST con token inválido | `POST /api/partners` | 403 | 403 | OK |
| 21 | partners: PUT sin token | `PUT /api/partners/1` | 401 | 401 | OK |
| 22 | partners: DELETE sin token | `DELETE /api/partners/1` | 401 | 401 | OK |
| 23 | partners: POST sin cuerpo | `POST /api/partners` | 400 | 400 | OK |
| 24 | partners: PUT inexistente | `PUT /api/partners/99` | 404 | 404 | OK |
| 25 | partners: PUT sin cuerpo | `PUT /api/partners/1` | 400 | 400 | OK |
| 26 | partners: DELETE inexistente | `DELETE /api/partners/99` | 404 | 404 | OK |
| 27 | Listado de categorias, igual que el fichero | `GET /api/categorias` | 200 | 200 | OK |
| 28 | categorias: por id | `GET /api/categorias/1` | 200 | 200 | OK |
| 29 | categorias: id inexistente | `GET /api/categorias/99` | 404 | 404 | OK |
| 30 | categorias: por código | `GET /api/categorias/codigo/CAT001` | 200 | 200 | OK |
| 31 | categorias: código inexistente | `GET /api/categorias/codigo/XXX` | 404 | 404 | OK |
| 32 | categorias: POST sin token | `POST /api/categorias` | 401 | 401 | OK |
| 33 | categorias: POST con token inválido | `POST /api/categorias` | 403 | 403 | OK |
| 34 | categorias: PUT sin token | `PUT /api/categorias/1` | 401 | 401 | OK |
| 35 | categorias: DELETE sin token | `DELETE /api/categorias/1` | 401 | 401 | OK |
| 36 | categorias: POST sin cuerpo | `POST /api/categorias` | 400 | 400 | OK |
| 37 | categorias: PUT inexistente | `PUT /api/categorias/99` | 404 | 404 | OK |
| 38 | categorias: PUT sin cuerpo | `PUT /api/categorias/1` | 400 | 400 | OK |
| 39 | categorias: DELETE inexistente | `DELETE /api/categorias/99` | 404 | 404 | OK |
| 40 | Listado de productos, igual que el fichero | `GET /api/productos` | 200 | 200 | OK |
| 41 | productos: por id | `GET /api/productos/1` | 200 | 200 | OK |
| 42 | productos: id inexistente | `GET /api/productos/99` | 404 | 404 | OK |
| 43 | productos: por código | `GET /api/productos/codigo/ART001` | 200 | 200 | OK |
| 44 | productos: código inexistente | `GET /api/productos/codigo/XXX` | 404 | 404 | OK |
| 45 | productos: POST sin token | `POST /api/productos` | 401 | 401 | OK |
| 46 | productos: POST con token inválido | `POST /api/productos` | 403 | 403 | OK |
| 47 | productos: PUT sin token | `PUT /api/productos/1` | 401 | 401 | OK |
| 48 | productos: DELETE sin token | `DELETE /api/productos/1` | 401 | 401 | OK |
| 49 | productos: POST sin cuerpo | `POST /api/productos` | 400 | 400 | OK |
| 50 | productos: PUT inexistente | `PUT /api/productos/99` | 404 | 404 | OK |
| 51 | productos: PUT sin cuerpo | `PUT /api/productos/1` | 400 | 400 | OK |
| 52 | productos: DELETE inexistente | `DELETE /api/productos/99` | 404 | 404 | OK |
| 53 | Listado de pedidos, igual que el fichero | `GET /api/pedidos` | 200 | 200 | OK |
| 54 | pedidos: por id | `GET /api/pedidos/1` | 200 | 200 | OK |
| 55 | pedidos: id inexistente | `GET /api/pedidos/99` | 404 | 404 | OK |
| 56 | pedidos: por código | `GET /api/pedidos/codigo/PED001` | 200 | 200 | OK |
| 57 | pedidos: código inexistente | `GET /api/pedidos/codigo/XXX` | 404 | 404 | OK |
| 58 | pedidos: POST sin token | `POST /api/pedidos` | 401 | 401 | OK |
| 59 | pedidos: POST con token inválido | `POST /api/pedidos` | 403 | 403 | OK |
| 60 | pedidos: PUT sin token | `PUT /api/pedidos/1` | 401 | 401 | OK |
| 61 | pedidos: DELETE sin token | `DELETE /api/pedidos/1` | 401 | 401 | OK |
| 62 | pedidos: POST sin cuerpo | `POST /api/pedidos` | 400 | 400 | OK |
| 63 | pedidos: PUT inexistente | `PUT /api/pedidos/99` | 404 | 404 | OK |
| 64 | pedidos: PUT sin cuerpo | `PUT /api/pedidos/1` | 400 | 400 | OK |
| 65 | pedidos: DELETE inexistente | `DELETE /api/pedidos/99` | 404 | 404 | OK |
| 66 | Pedidos de un partner | `GET /api/partners/1/pedidos` | 200 | 200 | OK |
| 67 | Pedidos de un partner inexistente | `GET /api/partners/99/pedidos` | 404 | 404 | OK |
| 68 | Ruta inexistente | `GET /api/nada` | 404 | 404 | OK |
| 69 | JSON mal escrito | `POST /api/partners` | 400 | 400 | OK |
| 70 | Alta de partner: id 4 puesto por el servidor | `POST /api/partners` | 201 | 201 | OK |
| 71 | Partner con email repetido | `POST /api/partners` | 409 | 409 | OK |
| 72 | Partner con comercial inexistente | `POST /api/partners` | 404 | 404 | OK |
| 73 | Partner con comercial inactivo | `POST /api/partners` | 409 | 409 | OK |
| 74 | Alta de categoría | `POST /api/categorias` | 201 | 201 | OK |
| 75 | Categoría repetida | `POST /api/categorias` | 409 | 409 | OK |
| 76 | Alta de producto | `POST /api/productos` | 201 | 201 | OK |
| 77 | Producto con categoría inexistente | `POST /api/productos` | 404 | 404 | OK |
| 78 | Producto con precio negativo | `POST /api/productos` | 400 | 400 | OK |
| 79 | Alta de comercial | `POST /api/comerciales` | 201 | 201 | OK |
| 80 | Alta de pedido: resta existencias y suma un pendiente | `POST /api/pedidos` | 201 | 201 | OK |
| 81 | Pedido con partner inexistente | `POST /api/pedidos` | 404 | 404 | OK |
| 82 | Pedido con comercial inexistente | `POST /api/pedidos` | 404 | 404 | OK |
| 83 | Pedido con un producto inexistente | `POST /api/pedidos` | 404 | 404 | OK |
| 84 | Pedido de un partner inactivo | `POST /api/pedidos` | 409 | 409 | OK |
| 85 | Pedido sin existencias | `POST /api/pedidos` | 409 | 409 | OK |
| 86 | Pedido con producto repetido | `POST /api/pedidos` | 400 | 400 | OK |
| 87 | Pedido con cantidad 0 | `POST /api/pedidos` | 400 | 400 | OK |
| 88 | Los pedidos rechazados no cambian nada | `GET /api/pedidos` | 200 | 200 | OK |
| 89 | Modificar partner sin tocar campos no permitidos | `PUT /api/partners/4` | 200 | 200 | OK |
| 90 | Modificar partner con comercial inexistente | `PUT /api/partners/4` | 404 | 404 | OK |
| 91 | Modificar producto (existencias a 0) | `PUT /api/productos/5` | 200 | 200 | OK |
| 92 | Modificar producto con precio negativo | `PUT /api/productos/5` | 400 | 400 | OK |
| 93 | Modificar categoría | `PUT /api/categorias/5` | 200 | 200 | OK |
| 94 | Modificar comercial | `PUT /api/comerciales/4` | 200 | 200 | OK |
| 95 | Anotar fecha de pago | `PUT /api/pedidos/2` | 200 | 200 | OK |
| 96 | Borrar partner con pedido pendiente | `DELETE /api/partners/1` | 409 | 409 | OK |
| 97 | Borrar producto en pedido pendiente | `DELETE /api/productos/1` | 409 | 409 | OK |
| 98 | Borrar categoría con productos | `DELETE /api/categorias/1` | 409 | 409 | OK |
| 99 | Borrar comercial con partners | `DELETE /api/comerciales/1` | 409 | 409 | OK |
| 100 | Borrar pedido pendiente | `DELETE /api/pedidos/2` | 409 | 409 | OK |
| 101 | Cancelar pedido inexistente | `PUT /api/pedidos/PED999/cancelar` | 404 | 404 | OK |
| 102 | Enviar pedido inexistente | `PUT /api/pedidos/PED999/enviar` | 404 | 404 | OK |
| 103 | Cancelar pedido: devuelve existencias y resta un pendiente | `PUT /api/pedidos/PED002/cancelar` | 200 | 200 | OK |
| 104 | Cancelar por segunda vez | `PUT /api/pedidos/PED002/cancelar` | 409 | 409 | OK |
| 105 | Enviar pedido: resta un pendiente | `PUT /api/pedidos/PED001/enviar` | 200 | 200 | OK |
| 106 | Enviar por segunda vez | `PUT /api/pedidos/PED001/enviar` | 409 | 409 | OK |
| 107 | Borrar pedido cancelado | `DELETE /api/pedidos/2` | 200 | 200 | OK |
| 108 | El id borrado no se repite (PED003) | `POST /api/pedidos` | 201 | 201 | OK |
| 109 | Borrar partner | `DELETE /api/partners/4` | 200 | 200 | OK |
| 110 | Borrar producto | `DELETE /api/productos/5` | 200 | 200 | OK |
| 111 | Borrar categoría sin productos | `DELETE /api/categorias/5` | 200 | 200 | OK |
| 112 | Borrar comercial | `DELETE /api/comerciales/4` | 200 | 200 | OK |
| 113 | Tras reiniciar: el pedido nuevo sigue | `GET /api/pedidos/3` | 200 | 200 | OK |
| 114 | Tras reiniciar: el estado sigue cambiado | `GET /api/pedidos/1` | 200 | 200 | OK |
| 115 | Tras reiniciar: el partner sigue borrado | `GET /api/partners/4` | 404 | 404 | OK |
| 116 | Tras reiniciar: el id borrado no se repite (5) | `POST /api/partners` | 201 | 201 | OK |
| 117 | Servidor sin token configurado | `POST /api/partners` | 503 | 503 | OK |

## Pruebas de las correcciones

Ejecutadas el 11/12/2026 sobre una copia de los datos iniciales: **26 de 26 correctas.**

| # | Prueba | Petición | Esperado | Obtenido | Resultado |
|---|---|---|---|---|---|
| 118 | Producto con precio `null` | `POST /api/productos` | 400 | 400 | OK |
| 119 | Producto con existencias `""` | `POST /api/productos` | 400 | 400 | OK |
| 120 | Alta de producto correcta | `POST /api/productos` | 201 | 201 | OK |
| 121 | Modificar producto con precio `""` | `PUT /api/productos/1` | 400 | 400 | OK |
| 122 | Modificar producto sin precio (se queda el que había) | `PUT /api/productos/1` | 200 | 200 | OK |
| 123 | Modificar producto con precio -1 | `PUT /api/productos/1` | 400 | 400 | OK |
| 124 | Pedido con fecha `"ayer"` | `POST /api/pedidos` | 400 | 400 | OK |
| 125 | Pedido con fecha que no existe (2026-02-30) | `POST /api/pedidos` | 400 | 400 | OK |
| 126 | Fecha de pago con formato `31/12/2026` | `PUT /api/pedidos/1` | 400 | 400 | OK |
| 127 | Fecha de pago correcta | `PUT /api/pedidos/1` | 200 | 200 | OK |
| 128 | Comercial con el email de otro | `PUT /api/comerciales/2` | 409 | 409 | OK |
| 129 | Comercial con su propio email | `PUT /api/comerciales/1` | 200 | 200 | OK |
| 130 | Partner con el email de otro | `PUT /api/partners/2` | 409 | 409 | OK |
| 131 | Partner con su propio email | `PUT /api/partners/1` | 200 | 200 | OK |
| 132 | Pasar un partner a un comercial inactivo | `PUT /api/partners/2` | 409 | 409 | OK |
| 133 | Sin token | `POST /api/categorias` | 401 | 401 | OK |
| 134 | Token inválido (`timingSafeEqual`) | `POST /api/categorias` | 403 | 403 | OK |
| 135 | Token correcto | `POST /api/categorias` | 201 | 201 | OK |
| 136 | Pedido con `productos.json` de solo lectura (falla la 3.ª escritura) | `POST /api/pedidos` | 500 | 500 | OK |
| 137 | Tras el fallo: pedidos en memoria como antes | `GET /api/pedidos` | igual | igual | OK |
| 138 | Tras el fallo: existencias en memoria como antes | `GET /api/productos` | igual | igual | OK |
| 139 | Tras el fallo: partners en memoria como antes | `GET /api/partners` | igual | igual | OK |
| 140 | Tras el fallo: `contadores.json` en disco como antes | fichero | igual | igual | OK |
| 141 | Tras el fallo: `pedidos.json` en disco como antes | fichero | igual | igual | OK |
| 142 | Quitado el bloqueo, el pedido se crea | `POST /api/pedidos` | 201 | 201 | OK |
| 143 | Tras reiniciar: el pedido nuevo sigue | `GET /api/pedidos/codigo/PED002` | 200 | 200 | OK |
