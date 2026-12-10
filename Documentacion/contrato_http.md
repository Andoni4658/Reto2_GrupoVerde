# Contrato HTTP del simulador (Reto 2 - DecaSport ERP)

Este documento define cómo se comunican la aplicación de escritorio (CRM + Ventas) y el simulador.
Las dos partes tienen que cumplirlo: si una ruta o un campo cambia, se cambia aquí primero.

## 1. Datos generales

| Concepto | Valor |
|---|---|
| Dirección base | `http://127.0.0.1:3001` |
| Formato | JSON (`Content-Type: application/json`) en peticiones y respuestas |
| Persistencia | Ninguna: los datos están en memoria y se pierden al parar el simulador |
| Datos iniciales | El simulador arranca con un usuario, 3 clientes, 5 productos, 2 oportunidades y 1 presupuesto de ejemplo |
| Fechas | Con hora, texto ISO: `"2026-12-04T10:30:00"`. Solo día (`fecha_cierre`, `fecha_validez`): `"2026-12-31"` (AAAA-MM-DD) |
| Importes | Número con 2 decimales: `19.95` |

### Códigos de respuesta

| Código | Cuándo |
|---|---|
| **200** OK | Consulta o modificación correcta |
| **201** Created | Alta correcta; devuelve el objeto creado con su `id` |
| **400** Bad Request | Falta un dato obligatorio o tiene un formato incorrecto |
| **401** Unauthorized | Email o contraseña incorrectos en el login |
| **404** Not Found | El `id` no existe |
| **409** Conflict | Dato duplicado, o el estado actual no permite la operación |

### Formato de los errores (400, 401, 404, 409)

Siempre el mismo objeto, para que la aplicación pueda marcar el campo que falla:

```json
{ "campo": "nif", "mensaje": "Ya existe un cliente con ese NIF" }
```

Si el error no es de un campo concreto, `campo` va vacío (`""`).

---

## 2. Rutas

| Método | Ruta | Para qué | Respuestas |
|---|---|---|---|
| POST | `/api/login` | Iniciar sesión | 200, 400, 401 |
| GET | `/api/clientes?texto=` | Listar clientes (filtra por nombre o NIF) | 200 |
| GET | `/api/clientes/{id}` | Ver un cliente | 200, 404 |
| POST | `/api/clientes` | Crear cliente | 201, 400, 409 |
| PUT | `/api/clientes/{id}` | Modificar cliente | 200, 400, 404, 409 |
| GET | `/api/productos?texto=` | Catálogo (solo consulta) | 200 |
| GET | `/api/productos/{id}` | Ver un producto | 200, 404 |
| GET | `/api/oportunidades?fase=&estado=&desde=&hasta=` | Listar oportunidades | 200 |
| GET | `/api/oportunidades/{id}` | Ver una oportunidad | 200, 404 |
| POST | `/api/oportunidades` | Crear oportunidad | 201, 400 |
| PUT | `/api/oportunidades/{id}` | Modificar o cambiar de fase | 200, 400, 404, 409 |
| POST | `/api/oportunidades/{id}/ganar` | Marcar como ganada | 200, 404, 409 |
| POST | `/api/oportunidades/{id}/perder` | Marcar como perdida (con motivo) | 200, 400, 404, 409 |
| POST | `/api/oportunidades/{id}/reabrir` | Recuperar una perdida | 200, 404, 409 |
| GET | `/api/oportunidades/{id}/actuaciones` | Seguimiento de una oportunidad | 200, 404 |
| POST | `/api/oportunidades/{id}/actuaciones` | Añadir una actuación | 201, 400, 404 |
| GET | `/api/documentos?tipo=&estado=&cliente_id=&oportunidad_id=` | Listar presupuestos y pedidos | 200 |
| GET | `/api/documentos/{id}` | Ver un documento con sus líneas | 200, 404 |
| POST | `/api/documentos` | Crear presupuesto con sus líneas | 201, 400, 404, 409 |
| PUT | `/api/documentos/{id}` | Editar presupuesto (solo en borrador) | 200, 400, 404, 409 |
| POST | `/api/documentos/{id}/confirmar` | Presupuesto → pedido (mismo `id`) | 200, 404, 409 |
| POST | `/api/documentos/{id}/cancelar` | Cancelar (no se borra) | 200, 404, 409 |

No hay rutas DELETE: como en Odoo, los documentos no se borran, se cancelan.

---

## 3. Detalle de cada recurso

### 3.1 Login

**POST `/api/login`**

Petición:
```json
{ "email": "ane@decasport.es", "password": "1234" }
```

Respuesta 200:
```json
{ "id": 1, "nombre": "Ane Lagos", "departamento": "Ventas" }
```

Errores:
- 400 `{ "campo": "email", "mensaje": "El email es obligatorio" }`
- 401 `{ "campo": "", "mensaje": "Email o contraseña incorrectos" }`

### 3.2 Clientes (datos maestros del CRM)

Objeto cliente:
```json
{
  "id": 1,
  "nombre": "Club Deportivo Urumea",
  "nif": "G20000001",
  "contacto": "Jon Etxeberria",
  "email": "urumea@clubes.es",
  "telefono": "943000001",
  "ciudad": "Donostia",
  "pais": "España",
  "usuario_comercial_id": 1
}
```

**POST `/api/clientes`** y **PUT `/api/clientes/{id}`**: se envía el objeto sin `id`.

`contacto` es la persona de contacto del cliente. Es opcional: si no viene, se guarda vacío (`""`), igual que `email`, `telefono`, `ciudad` y `pais`.

Validaciones:

| Campo | Regla | Error |
|---|---|---|
| `nombre` | Obligatorio | 400 |
| `nif` | Obligatorio | 400 |
| `nif` | No puede repetirse | 409 |
| `email` | Si viene, debe contener `@` | 400 |

### 3.3 Productos (solo consulta)

Objeto producto:
```json
{
  "id": 1,
  "codigo": "ART001",
  "nombre": "Camiseta de equipo",
  "tipo_producto": "Camisetas",
  "precio_venta": 19.95,
  "stock_actual": 40
}
```

No hay POST ni PUT: la aplicación solo consulta el catálogo y elige productos para las líneas de un presupuesto.

### 3.4 Oportunidades (CRM)

Objeto oportunidad:
```json
{
  "id": 1,
  "cliente_id": 1,
  "cliente_nombre": "Club Deportivo Urumea",
  "usuario_id": 1,
  "titulo": "Equipaciones temporada 2027",
  "fase": "propuesta",
  "estado": "abierta",
  "valor_estimado": 2500.00,
  "fecha_creacion": "2026-12-04T10:30:00",
  "fecha_cierre": "2026-12-31",
  "motivo_perdida": ""
}
```

- `fase` (el embudo, como las columnas del CRM de Odoo): `nueva` → `calificada` → `propuesta`
- `estado`: `abierta`, `ganada` o `perdida`
- `cliente_nombre` lo rellena el simulador; la aplicación no lo envía.
- `fecha_cierre`: fecha prevista de cierre (`AAAA-MM-DD`). Es opcional: vacía (`""`) si no se sabe.

**POST `/api/oportunidades`**: se envía `cliente_id`, `titulo` y `valor_estimado`; `fase` y `fecha_cierre` son opcionales. El simulador pone `estado = "abierta"`, `fase = "nueva"` si no viene, y `fecha_creacion` con la fecha actual.

**PUT `/api/oportunidades/{id}`**: permite cambiar `titulo`, `fase`, `valor_estimado` y `fecha_cierre` (si `fecha_cierre` no viene, se deja como estaba; con `""` se borra).

**POST `/api/oportunidades/{id}/perder`**:
```json
{ "motivo": "Precio demasiado alto" }
```

Filtros de la lista (`GET /api/oportunidades`):
- Sin `estado`: devuelve solo las **abiertas** (las perdidas no salen en la lista normal, como en Odoo).
- `estado=perdida`: devuelve solo las perdidas (para poder recuperarlas).
- `estado=todas`: devuelve todas (lo usa el informe).
- `desde` y `hasta` (`AAAA-MM-DD`): filtran por `fecha_creacion`.

El informe de oportunidades pide `estado=todas` y filtra en la aplicación, porque el usuario puede elegir la fecha del periodo: **fecha de creación** o **fecha prevista de cierre**.

Validaciones:

| Caso | Error |
|---|---|
| `titulo` vacío | 400 |
| `cliente_id` no existe | 400 `{ "campo": "cliente_id", ... }` |
| `valor_estimado` negativo | 400 |
| `fase` con un valor que no es de la lista | 400 |
| `fecha_cierre` que no tiene el formato `AAAA-MM-DD` | 400 `{ "campo": "fecha_cierre", ... }` |
| Ganar, perder o modificar una oportunidad que no está `abierta` | 409 |
| Perder sin `motivo` | 400 |
| Reabrir una oportunidad que no está `perdida` | 409 |

### 3.5 Actuaciones (seguimiento de una oportunidad)

Objeto actuación:
```json
{
  "id": 1,
  "oportunidad_id": 1,
  "tipo": "llamada",
  "fecha": "2026-12-05T09:00:00",
  "descripcion": "Llamada para presentar el catálogo de equipaciones",
  "usuario_id": 1
}
```

- `tipo`: `llamada`, `reunion` o `nota`

**POST `/api/oportunidades/{id}/actuaciones`**: se envía `tipo`, `fecha` y `descripcion`.

Validaciones: `tipo` de la lista y `descripcion` obligatoria (400). Si la oportunidad no existe, 404.

### 3.6 Documentos comerciales (Ventas): presupuestos y pedidos

Un mismo documento empieza como **presupuesto** y, al confirmarlo, pasa a ser **pedido** sin cambiar de `id` (como en Odoo, donde S00012 es el mismo número de presupuesto y de pedido).

Objeto documento:
```json
{
  "id": 1,
  "tipo": "presupuesto",
  "estado": "borrador",
  "cliente_id": 1,
  "cliente_nombre": "Club Deportivo Urumea",
  "oportunidad_id": 1,
  "usuario_id": 1,
  "fecha": "2026-12-04T11:00:00",
  "fecha_validez": "2027-01-03",
  "lineas": [
    {
      "producto_id": 1,
      "producto_nombre": "Camiseta de equipo",
      "descripcion": "Camiseta de equipo con el escudo del club",
      "cantidad": 20,
      "precio_unitario": 19.95,
      "iva": 21,
      "subtotal": 399.00
    }
  ],
  "base_imponible": 399.00,
  "total_iva": 83.79,
  "total": 482.79
}
```

Estados posibles:

| `tipo` | `estado` | Qué significa |
|---|---|---|
| `presupuesto` | `borrador` | Se puede editar |
| `pedido` | `confirmado` | Presupuesto confirmado; ya no se edita |
| `presupuesto` o `pedido` | `cancelado` | Anulado; se queda guardado y se puede consultar |

**POST `/api/documentos`**: se envía `cliente_id`, `oportunidad_id` (opcional), `fecha_validez` (opcional) y `lineas` con `producto_id`, `descripcion` (opcional), `cantidad`, `precio_unitario` e `iva`.
El simulador calcula `subtotal`, `base_imponible`, `total_iva` y `total`, y pone `tipo = "presupuesto"`, `estado = "borrador"` y `fecha` con la fecha actual.

- `fecha_validez`: hasta cuándo vale el presupuesto (`AAAA-MM-DD`). Si no viene, el simulador pone la `fecha` + 30 días. En el PUT, si no viene, se deja como estaba.
- `descripcion` de una línea: texto libre que sale en el documento. Si no viene o va vacía, el simulador pone el nombre del producto.
- **Un presupuesto por oportunidad:** si la oportunidad ya tiene otro documento que no está cancelado, POST y PUT responden 409 `{ "campo": "oportunidad_id", "mensaje": "Esta oportunidad ya tiene el presupuesto S00001" }`. Para buscarlo, la aplicación usa `GET /api/documentos?oportunidad_id={id}`.

Cálculos:
- `subtotal` = `cantidad` × `precio_unitario`
- `base_imponible` = suma de los `subtotal`
- `total_iva` = suma de `subtotal` × `iva` / 100
- `total` = `base_imponible` + `total_iva`

Validaciones:

| Caso | Error |
|---|---|
| `cliente_id` no existe | 400 |
| `oportunidad_id` viene y no existe | 400 |
| Sin líneas | 400 `{ "campo": "lineas", ... }` |
| `producto_id` de una línea no existe | 400 |
| `cantidad` ≤ 0 o `precio_unitario` < 0 | 400 |
| `iva` distinto de 0, 4, 10 o 21 | 400 |
| `descripcion` de una línea que no es texto | 400 |
| `fecha_validez` que no tiene el formato `AAAA-MM-DD` | 400 `{ "campo": "fecha_validez", ... }` |
| La oportunidad ya tiene otro presupuesto no cancelado | 409 `{ "campo": "oportunidad_id", ... }` |
| Editar (PUT) un documento que no está en `borrador` | 409 |
| Confirmar un documento que no está en `borrador` | 409 |
| Cancelar un documento que ya está `cancelado` | 409 |

---

## 4. Reglas de negocio (tomadas de Odoo)

1. **Ganar o perder una oportunidad no confirma ningún presupuesto.** Son operaciones separadas: el comercial marca la oportunidad como ganada en el CRM y confirma el presupuesto en Ventas.
2. **Confirmar convierte el presupuesto en pedido con el mismo `id`.** No se crea un documento nuevo.
3. **Solo se confirma o edita un presupuesto en `borrador`.** Si no lo está, el simulador responde 409.
4. **Cancelar no borra.** El documento queda con `estado = "cancelado"` y sigue apareciendo en las consultas.
5. **Las oportunidades perdidas no salen en la lista normal.** Se ven con el filtro `estado=perdida` y se pueden recuperar con `/reabrir`, que las vuelve a poner `abierta` en la misma fase.
6. **Una oportunidad tiene como mucho un presupuesto activo.** Desde la oportunidad se crea su presupuesto o, si ya existe, se abre. Si se cancela, se puede crear otro.
7. **Los productos no se dan de alta ni se modifican desde la aplicación.** Solo se consultan.
8. **Las altas y cambios se envían al simulador y después se vuelven a consultar.** La aplicación no da nada por guardado hasta que el simulador responde 200 o 201.

---

## 5. Qué hace la aplicación si falla la comunicación

| Situación | Qué ve el usuario |
|---|---|
| El simulador responde 400 o 409 | El `mensaje` del error junto al campo indicado en `campo`, que además recibe el foco |
| El simulador responde 404 | Aviso de que el registro ya no existe, y la lista se recarga |
| El simulador no está arrancado | Aviso: "No se puede conectar con el servidor. Compruebe que el simulador está en marcha." La aplicación no se cierra. |
