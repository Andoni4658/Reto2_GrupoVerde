# Acceso a Datos — MongoDB Atlas (Reto 2, DecaSport Clubs)

Los datos de la API de PSP (comerciales, partners, categorías, productos y pedidos) se guardan también en una base de datos **NoSQL en la nube**: MongoDB Atlas. Con estos scripts se puede:

| Script | Qué hace | Operación de Mongo |
|---|---|---|
| `npm run importar` | Carga los JSON de `DATOS_API` en Atlas, una colección por recurso | `bulkWrite` con `replaceOne` + `upsert`, `createIndex` |
| `npm run anadir` | Añade un partner de prueba (PAR900) | `insertOne` |
| `npm run borrar` | Borra ese partner (si no tiene pedidos pendientes) | `countDocuments` + `deleteOne` |
| `npm run consultas` | Cinco consultas por criterio | `find` con filtros, `$lt`, `$gte`/`$lte`, `sort`, `aggregate` |

## 1. Crear la base de datos en Atlas (una vez)

1. Entra en https://www.mongodb.com/cloud/atlas y crea una cuenta (o entra con Google).
2. **Create cluster** → plan **M0 (Free)** → proveedor y región cercanos (por ejemplo AWS, Frankfurt o Irlanda).
3. **Database Access** → **Add New Database User**: usuario y contraseña (apúntalos; no uses tu contraseña personal).
4. **Network Access** → **Add IP Address** → **Allow access from anywhere** (`0.0.0.0/0`). Para el reto vale; en una empresa se pondría solo la IP del servidor.
5. **Connect** → **Drivers** → copia la cadena `mongodb+srv://...`.

## 2. Configurar y ejecutar

En esta carpeta (`mongo`):

```
copy .env.ejemplo .env
```

Abre `.env` y pega la cadena de Atlas en `MONGODB_URI`, cambiando `<db_password>` por la contraseña del usuario del paso 3. **El `.env` no se sube a GitHub** (está en `.gitignore`).

```
npm install
npm run importar
npm run consultas
npm run anadir
npm run consultas
npm run borrar
```

Hace falta Node 20 o superior (por la opción `--env-file`).

## 3. Colecciones

| Colección | Qué guarda | Índices |
|---|---|---|
| `comerciales` | Comerciales de cada delegación | `id` y `codigo` únicos |
| `partners` | Clubes y colegios, con su `comercialId` | `id` y `codigo` únicos, `comercialId` |
| `categorias` | Tipos de producto | `id` y `codigo` únicos |
| `productos` | Catálogo, con precio, existencias y `categoriaId` | `id` y `codigo` únicos, `existencias` |
| `pedidos` | Pedidos con sus **líneas dentro del propio documento** | `id` y `codigo` únicos, `estado` |

Las líneas de cada pedido van **embebidas** en el documento del pedido (en SQL serían otra tabla con clave ajena). Se leen y se escriben siempre junto con el pedido, así que embeberlas evita un JOIN en cada consulta.

## 4. Consultas por criterio (`npm run consultas`)

| Nº | Consulta | Filtro |
|---|---|---|
| 1 | Pedidos pendientes | `{ estado: "Pendiente" }` |
| 2 | Partners activos de un comercial | `{ comercialId: 1, activo: true }` |
| 3 | Productos con poco stock | `{ existencias: { $lt: 5 } }` |
| 4 | Productos en un rango de precio, ordenados | `{ precio: { $gte: 15, $lte: 25 } }` + `sort({ precio: 1 })` |
| 5 | Importe de pedidos por partner | `aggregate`: `$match` → `$group` → `$lookup` → `$sort` |

## Preguntas típicas para la defensa

- **¿Por qué NoSQL aquí?** La API ya trabaja con JSON: los documentos se guardan tal cual, sin convertirlos a filas. Y el esquema es flexible: si mañana un producto necesita un campo nuevo, no hay que hacer un `ALTER TABLE`.
- **¿Qué es el `_id`?** El identificador que Mongo pone a cada documento (un `ObjectId`). Mantenemos además nuestro `id` numérico para que coincida con la API y con la app Android.
- **¿Para qué sirven los índices únicos?** Para que no se pueda repetir un `id` o un `codigo`. Si se intenta, Mongo da el error `11000` (clave duplicada), que `operaciones.js` controla.
- **¿Por qué la cadena de conexión no está en el código?** Porque lleva usuario y contraseña. Va en `.env`, que no se sube a GitHub.
