// ============================================================
// API REST DecaSport Clubs - Reto 2 PSP
// ============================================================
const express = require('express');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const pc = require('picocolors');

const app = express();
const port = process.env.PORT || 3000;

// Rutas a los ficheros
const RUTA_COMERCIALES = path.join(__dirname, 'DATOS_API', 'comerciales.json');
const RUTA_PARTNERS = path.join(__dirname, 'DATOS_API', 'partners.json');
const RUTA_CATEGORIAS = path.join(__dirname, 'DATOS_API', 'categorias.json');
const RUTA_PRODUCTOS = path.join(__dirname, 'DATOS_API', 'productos.json');
const RUTA_PEDIDOS = path.join(__dirname, 'DATOS_API', 'pedidos.json');
const RUTA_CONTADORES = path.join(__dirname, 'DATOS_API', 'contadores.json');

// Importamos los ficheros JSON
const comerciales = require(RUTA_COMERCIALES);
const partners = require(RUTA_PARTNERS);
const categorias = require(RUTA_CATEGORIAS);
const productos = require(RUTA_PRODUCTOS);
const pedidos = require(RUTA_PEDIDOS);
const contadores = require(RUTA_CONTADORES); // último id usado de cada recurso

// Guardar un fichero: escribimos en uno temporal y después le cambiamos el
// nombre. Si falla a mitad, el fichero bueno no se queda corrupto.
function guardar(ruta, datos) {
  fs.writeFileSync(ruta + '.tmp', JSON.stringify(datos, null, 2));
  try {
    fs.renameSync(ruta + '.tmp', ruta);
  } catch {
    // OneDrive puede tener el fichero bloqueado un instante: lo copiamos encima
    fs.copyFileSync(ruta + '.tmp', ruta);
  }
}

// Guardar todos los ficheros de una operación. Antes de escribir copiamos lo
// que hay en disco; si falla alguno, volvemos a dejar los ficheros y los datos
// en memoria como estaban, para que no queden a medias.
// Uso: guardarTodo([RUTA_PEDIDOS, pedidos], [RUTA_PARTNERS, partners])
function guardarTodo(...ficheros) {
  const copias = ficheros.map(([ruta]) => fs.readFileSync(ruta, 'utf8'));
  let escritos = 0;

  try {
    for (const [ruta, datos] of ficheros) {
      guardar(ruta, datos);
      escritos++;
    }
  } catch (err) {
    ficheros.forEach(([ruta, datos], i) => {
      // Los datos en memoria vuelven a estar como antes
      const original = JSON.parse(copias[i]);
      if (Array.isArray(datos)) {
        datos.splice(0, datos.length, ...original);
      } else {
        Object.assign(datos, original); // contadores es un objeto, no un array
      }
      // Y los ficheros que ya se habían escrito, también
      if (i < escritos) {
        fs.writeFileSync(ruta, copias[i]);
      }
    });
    throw err; // lo recoge el manejador de errores del final: responde 500
  }
}

// Número mayor o igual que 0. null y '' no valen (Number(null) daría 0).
function esNumeroValido(valor) {
  return valor !== null && valor !== '' && Number(valor) >= 0;
}

// Fecha con formato AAAA-MM-DD y que exista de verdad (2026-02-30 no vale)
function esFechaValida(fecha) {
  if (typeof fecha !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(fecha)) {
    return false;
  }
  const d = new Date(fecha);
  return !isNaN(d) && d.toISOString().slice(0, 10) === fecha;
}

// Comprueba el email si llega en un PUT: 409 si ya lo tiene otro registro
function emailRepetido(lista, email, id) {
  return email !== undefined && lista.some(r => r.email === email && r.id !== id);
}

// ============================================================
// MIDDLEWARE (antes de las rutas)
// ============================================================

// Logger: método, URL y código de estado con colores
app.use((req, res, next) => {
  res.on('finish', () => {
    const status = res.statusCode;
    const statusColor = status < 400 ? pc.green(status) : pc.red(status);
    const metodo = pc.bold(pc.cyan(req.method));
    const url = pc.white(req.originalUrl);

    console.log(`[${metodo}] ${url} -> Estado: ${statusColor}`);
  });

  next();
});

// Permitir recibir JSON en el body
app.use(express.json());

// Middleware del token. No va con app.use: se pone solo en POST, PUT y DELETE.
// Cabecera:  Authorization: Bearer <token>
function comprobarToken(req, res, next) {
  const cabecera = req.headers.authorization;

  if (!process.env.API_TOKEN_HASH) {
    return res.status(503).json({ error: 'El servidor no tiene token configurado' });
  }
  if (!cabecera || !cabecera.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Falta el token' });
  }

  // El servidor no guarda el token, solo su hash: comparamos los hashes.
  // timingSafeEqual tarda lo mismo acierte o falle, así no se puede adivinar
  // el hash midiendo cuánto tarda la respuesta (con !== sí se podría).
  const token = cabecera.slice(7); // quitamos 'Bearer '
  const hash = crypto.createHash('sha256').update(token).digest();
  const hashGuardado = Buffer.from(process.env.API_TOKEN_HASH, 'hex');

  if (hash.length !== hashGuardado.length || !crypto.timingSafeEqual(hash, hashGuardado)) {
    return res.status(403).json({ error: 'Token no válido' });
  }

  next();
}

// ============================================================
// 1. COMERCIALES
// ============================================================

app.get('/api/comerciales', (req, res) => {
  res.json(comerciales);
});

app.get('/api/comerciales/:id', (req, res) => {
  const id = Number(req.params.id);
  const comercial = comerciales.find(c => c.id === id);

  if (!comercial) {
    return res.status(404).json({ error: 'Comercial no encontrado' });
  }

  res.json(comercial);
});

app.get('/api/comerciales/codigo/:codigo', (req, res) => {
  const comercial = comerciales.find(c => c.codigo === req.params.codigo);

  if (!comercial) {
    return res.status(404).json({ error: 'Comercial no encontrado' });
  }

  res.json(comercial);
});

app.post('/api/comerciales', comprobarToken, (req, res) => {
  if (!req.body || !req.body.nombre || !req.body.email || !req.body.delegacion) {
    return res.status(400).json({ error: 'Faltan datos: nombre, email y delegacion' });
  }
  if (comerciales.some(c => c.email === req.body.email)) {
    return res.status(409).json({ error: 'Ya existe un comercial con ese email' });
  }

  const id = contadores.comerciales + 1;
  const nuevoComercial = {
    id: id,
    codigo: 'COM' + String(id).padStart(3, '0'),
    nombre: req.body.nombre,
    email: req.body.email,
    telefono: req.body.telefono,
    delegacion: req.body.delegacion,
    activo: true
  };

  comerciales.push(nuevoComercial);
  contadores.comerciales = id;

  guardarTodo([RUTA_CONTADORES, contadores], [RUTA_COMERCIALES, comerciales]);

  res.status(201).json(nuevoComercial);
});

app.put('/api/comerciales/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = comerciales.findIndex(c => c.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Comercial no encontrado' });
  }
  if (!req.body) {
    return res.status(400).json({ error: 'Faltan los datos' });
  }
  if (emailRepetido(comerciales, req.body.email, id)) {
    return res.status(409).json({ error: 'Ya existe un comercial con ese email' });
  }

  // ?? = si no llega el campo, se queda el que había
  comerciales[index] = {
    id: id,
    codigo: comerciales[index].codigo,
    nombre: req.body.nombre ?? comerciales[index].nombre,
    email: req.body.email ?? comerciales[index].email,
    telefono: req.body.telefono ?? comerciales[index].telefono,
    delegacion: req.body.delegacion ?? comerciales[index].delegacion,
    activo: comerciales[index].activo
  };

  guardarTodo([RUTA_COMERCIALES, comerciales]);

  res.json(comerciales[index]);
});

app.delete('/api/comerciales/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = comerciales.findIndex(c => c.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Comercial no encontrado' });
  }
  if (partners.some(p => p.comercialId === id)) {
    return res.status(409).json({ error: 'El comercial tiene partners asignados' });
  }
  if (pedidos.some(p => p.comercialId === id && p.estado === 'Pendiente')) {
    return res.status(409).json({ error: 'El comercial tiene pedidos pendientes' });
  }

  comerciales.splice(index, 1);
  guardarTodo([RUTA_COMERCIALES, comerciales]);

  res.json({ mensaje: 'Comercial eliminado correctamente' });
});

// ============================================================
// 2. PARTNERS
// ============================================================

app.get('/api/partners', (req, res) => {
  res.json(partners);
});

app.get('/api/partners/:id', (req, res) => {
  const id = Number(req.params.id);
  const partner = partners.find(p => p.id === id);

  if (!partner) {
    return res.status(404).json({ error: 'Partner no encontrado' });
  }

  res.json(partner);
});

app.get('/api/partners/codigo/:codigo', (req, res) => {
  const partner = partners.find(p => p.codigo === req.params.codigo);

  if (!partner) {
    return res.status(404).json({ error: 'Partner no encontrado' });
  }

  res.json(partner);
});

// Pedidos de un partner
app.get('/api/partners/:id/pedidos', (req, res) => {
  const id = Number(req.params.id);
  const partner = partners.find(p => p.id === id);

  if (!partner) {
    return res.status(404).json({ error: 'Partner no encontrado' });
  }

  res.json(pedidos.filter(p => p.partnerId === id));
});

app.post('/api/partners', comprobarToken, (req, res) => {
  if (!req.body || !req.body.nombre || !req.body.direccion || !req.body.telefono || !req.body.email) {
    return res.status(400).json({ error: 'Faltan datos: nombre, direccion, telefono y email' });
  }

  const comercialId = Number(req.body.comercialId);
  const comercial = comerciales.find(c => c.id === comercialId);

  if (!comercial) {
    return res.status(404).json({ error: 'El comercial no existe' });
  }
  if (!comercial.activo) {
    return res.status(409).json({ error: 'El comercial no está activo' });
  }
  if (partners.some(p => p.email === req.body.email)) {
    return res.status(409).json({ error: 'Ya existe un partner con ese email' });
  }

  const id = contadores.partners + 1;
  const nuevoPartner = {
    id: id,
    codigo: 'PAR' + String(id).padStart(3, '0'),
    nombre: req.body.nombre,
    direccion: req.body.direccion,
    telefono: req.body.telefono,
    email: req.body.email,
    comercialId: comercialId,
    activo: true,
    pedidosPendientes: 0
  };

  partners.push(nuevoPartner);
  contadores.partners = id;

  guardarTodo([RUTA_CONTADORES, contadores], [RUTA_PARTNERS, partners]);

  res.status(201).json(nuevoPartner);
});

app.put('/api/partners/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = partners.findIndex(p => p.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Partner no encontrado' });
  }
  if (!req.body) {
    return res.status(400).json({ error: 'Faltan los datos' });
  }

  const comercialId = Number(req.body.comercialId ?? partners[index].comercialId);
  const comercial = comerciales.find(c => c.id === comercialId);

  if (!comercial) {
    return res.status(404).json({ error: 'El comercial no existe' });
  }
  // Igual que en el POST: no se asigna un partner a un comercial inactivo
  if (comercialId !== partners[index].comercialId && !comercial.activo) {
    return res.status(409).json({ error: 'El comercial no está activo' });
  }
  if (emailRepetido(partners, req.body.email, id)) {
    return res.status(409).json({ error: 'Ya existe un partner con ese email' });
  }

  partners[index] = {
    id: id,
    codigo: partners[index].codigo,
    nombre: req.body.nombre ?? partners[index].nombre,
    direccion: req.body.direccion ?? partners[index].direccion,
    telefono: req.body.telefono ?? partners[index].telefono,
    email: req.body.email ?? partners[index].email,
    comercialId: comercialId,
    activo: partners[index].activo,
    pedidosPendientes: partners[index].pedidosPendientes
  };

  guardarTodo([RUTA_PARTNERS, partners]);

  res.json(partners[index]);
});

app.delete('/api/partners/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = partners.findIndex(p => p.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Partner no encontrado' });
  }
  if (pedidos.some(p => p.partnerId === id && p.estado === 'Pendiente')) {
    return res.status(409).json({ error: 'El partner tiene pedidos pendientes' });
  }

  partners.splice(index, 1);
  guardarTodo([RUTA_PARTNERS, partners]);

  res.json({ mensaje: 'Partner eliminado correctamente' });
});

// ============================================================
// 3. CATEGORÍAS
// ============================================================

app.get('/api/categorias', (req, res) => {
  res.json(categorias);
});

app.get('/api/categorias/:id', (req, res) => {
  const id = Number(req.params.id);
  const categoria = categorias.find(c => c.id === id);

  if (!categoria) {
    return res.status(404).json({ error: 'Categoría no encontrada' });
  }

  res.json(categoria);
});

app.get('/api/categorias/codigo/:codigo', (req, res) => {
  const categoria = categorias.find(c => c.codigo === req.params.codigo);

  if (!categoria) {
    return res.status(404).json({ error: 'Categoría no encontrada' });
  }

  res.json(categoria);
});

app.post('/api/categorias', comprobarToken, (req, res) => {
  if (!req.body || !req.body.nombre) {
    return res.status(400).json({ error: 'Falta el nombre' });
  }
  if (categorias.some(c => c.nombre === req.body.nombre)) {
    return res.status(409).json({ error: 'Ya existe esa categoría' });
  }

  const id = contadores.categorias + 1;
  const nuevaCategoria = {
    id: id,
    codigo: 'CAT' + String(id).padStart(3, '0'),
    nombre: req.body.nombre
  };

  categorias.push(nuevaCategoria);
  contadores.categorias = id;

  guardarTodo([RUTA_CONTADORES, contadores], [RUTA_CATEGORIAS, categorias]);

  res.status(201).json(nuevaCategoria);
});

app.put('/api/categorias/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = categorias.findIndex(c => c.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Categoría no encontrada' });
  }
  if (!req.body) {
    return res.status(400).json({ error: 'Faltan los datos' });
  }

  categorias[index] = {
    id: id,
    codigo: categorias[index].codigo,
    nombre: req.body.nombre ?? categorias[index].nombre
  };

  guardarTodo([RUTA_CATEGORIAS, categorias]);

  res.json(categorias[index]);
});

app.delete('/api/categorias/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = categorias.findIndex(c => c.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Categoría no encontrada' });
  }
  if (productos.some(p => p.categoriaId === id)) {
    return res.status(409).json({ error: 'La categoría tiene productos' });
  }

  categorias.splice(index, 1);
  guardarTodo([RUTA_CATEGORIAS, categorias]);

  res.json({ mensaje: 'Categoría eliminada correctamente' });
});

// ============================================================
// 4. PRODUCTOS
// ============================================================

app.get('/api/productos', (req, res) => {
  res.json(productos);
});

app.get('/api/productos/:id', (req, res) => {
  const id = Number(req.params.id);
  const producto = productos.find(p => p.id === id);

  if (!producto) {
    return res.status(404).json({ error: 'Producto no encontrado' });
  }

  res.json(producto);
});

app.get('/api/productos/codigo/:codigo', (req, res) => {
  const producto = productos.find(p => p.codigo === req.params.codigo);

  if (!producto) {
    return res.status(404).json({ error: 'Producto no encontrado' });
  }

  res.json(producto);
});

app.post('/api/productos', comprobarToken, (req, res) => {
  if (!req.body || !req.body.nombre || !esNumeroValido(req.body.precio) || !esNumeroValido(req.body.existencias)) {
    return res.status(400).json({ error: 'Faltan datos: nombre, precio y existencias' });
  }

  const categoriaId = Number(req.body.categoriaId);

  if (!categorias.some(c => c.id === categoriaId)) {
    return res.status(404).json({ error: 'La categoría no existe' });
  }
  if (productos.some(p => p.nombre === req.body.nombre)) {
    return res.status(409).json({ error: 'Ya existe un producto con ese nombre' });
  }

  const id = contadores.productos + 1;
  const nuevoProducto = {
    id: id,
    codigo: 'ART' + String(id).padStart(3, '0'),
    nombre: req.body.nombre,
    imagen: req.body.imagen,
    precio: Number(req.body.precio),
    existencias: Number(req.body.existencias),
    categoriaId: categoriaId
  };

  productos.push(nuevoProducto);
  contadores.productos = id;

  guardarTodo([RUTA_CONTADORES, contadores], [RUTA_PRODUCTOS, productos]);

  res.status(201).json(nuevoProducto);
});

app.put('/api/productos/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = productos.findIndex(p => p.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Producto no encontrado' });
  }
  if (!req.body) {
    return res.status(400).json({ error: 'Faltan los datos' });
  }

  const precio = req.body.precio ?? productos[index].precio;
  const existencias = req.body.existencias ?? productos[index].existencias;
  const categoriaId = Number(req.body.categoriaId ?? productos[index].categoriaId);

  if (!esNumeroValido(precio) || !esNumeroValido(existencias)) {
    return res.status(400).json({ error: 'El precio y las existencias no pueden ser negativos' });
  }
  if (!categorias.some(c => c.id === categoriaId)) {
    return res.status(404).json({ error: 'La categoría no existe' });
  }

  productos[index] = {
    id: id,
    codigo: productos[index].codigo,
    nombre: req.body.nombre ?? productos[index].nombre,
    imagen: req.body.imagen ?? productos[index].imagen,
    precio: Number(precio),
    existencias: Number(existencias),
    categoriaId: categoriaId
  };

  guardarTodo([RUTA_PRODUCTOS, productos]);

  res.json(productos[index]);
});

app.delete('/api/productos/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = productos.findIndex(p => p.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Producto no encontrado' });
  }
  if (pedidos.some(p => p.estado === 'Pendiente' && p.lineas.some(l => l.productoId === id))) {
    return res.status(409).json({ error: 'El producto está en un pedido pendiente' });
  }

  productos.splice(index, 1);
  guardarTodo([RUTA_PRODUCTOS, productos]);

  res.json({ mensaje: 'Producto eliminado correctamente' });
});

// ============================================================
// 5. PEDIDOS
// ============================================================

app.get('/api/pedidos', (req, res) => {
  res.json(pedidos);
});

app.get('/api/pedidos/:id', (req, res) => {
  const id = Number(req.params.id);
  const pedido = pedidos.find(p => p.id === id);

  if (!pedido) {
    return res.status(404).json({ error: 'Pedido no encontrado' });
  }

  res.json(pedido);
});

app.get('/api/pedidos/codigo/:codigo', (req, res) => {
  const pedido = pedidos.find(p => p.codigo === req.params.codigo);

  if (!pedido) {
    return res.status(404).json({ error: 'Pedido no encontrado' });
  }

  res.json(pedido);
});

app.post('/api/pedidos', comprobarToken, (req, res) => {
  if (!req.body || !req.body.fecha || !Array.isArray(req.body.lineas) || req.body.lineas.length === 0) {
    return res.status(400).json({ error: 'Faltan datos: fecha y lineas' });
  }
  if (!esFechaValida(req.body.fecha)) {
    return res.status(400).json({ error: 'La fecha debe tener el formato AAAA-MM-DD' });
  }

  // 1. Comprobamos que existen el partner y el comercial, y que están activos
  const partner = partners.find(p => p.id === Number(req.body.partnerId));
  const comercial = comerciales.find(c => c.id === Number(req.body.comercialId));

  if (!partner) {
    return res.status(404).json({ error: 'El partner no existe' });
  }
  if (!comercial) {
    return res.status(404).json({ error: 'El comercial no existe' });
  }
  if (!partner.activo || !comercial.activo) {
    return res.status(409).json({ error: 'El partner o el comercial no está activo' });
  }

  // 2. Comprobamos TODAS las líneas antes de cambiar nada
  const lineas = [];
  let total = 0;

  for (const linea of req.body.lineas) {
    const producto = productos.find(p => p.id === Number(linea.productoId));
    const cantidad = Number(linea.cantidad);

    if (!producto) {
      return res.status(404).json({ error: 'El producto no existe' });
    }                       
    if (!Number.isInteger(cantidad) || cantidad <= 0) {
      return res.status(400).json({ error: 'La cantidad debe ser un entero mayor que 0' });
    }
    if (lineas.some(l => l.productoId === producto.id)) {
      return res.status(400).json({ error: 'El producto está repetido en el pedido' });
    }
    if (producto.existencias < cantidad) {
      return res.status(409).json({ error: 'No hay existencias suficientes de ' + producto.codigo });
    }

    const subtotal = Math.round(producto.precio * cantidad * 100) / 100;
    total = total + subtotal;

    lineas.push({
      productoId: producto.id,
      codigo: producto.codigo,
      cantidad: cantidad,
      precio: producto.precio,
      subtotal: subtotal,
      personalizacion: linea.personalizacion ?? []
    });
  }

  // 3. Todo correcto: creamos el pedido
  const id = contadores.pedidos + 1;
  const nuevoPedido = {
    id: id,
    codigo: 'PED' + String(id).padStart(3, '0'),
    fecha: req.body.fecha, // tal cual llega
    fechaPago: null,
    fechaEnvio: null,
    partnerId: partner.id,
    comercialId: comercial.id,
    delegacion: comercial.delegacion,
    estado: 'Pendiente',
    lineas: lineas,
    total: Math.round(total * 100) / 100
  };

  pedidos.push(nuevoPedido);
  contadores.pedidos = id;

  // 4. Actualizamos los recursos relacionados
  partner.pedidosPendientes = partner.pedidosPendientes + 1;
  for (const linea of lineas) {
    const producto = productos.find(p => p.id === linea.productoId);
    producto.existencias = producto.existencias - linea.cantidad;
  }

  // 5. Guardamos todos los ficheros afectados
  guardarTodo([RUTA_CONTADORES, contadores], [RUTA_PEDIDOS, pedidos], [RUTA_PRODUCTOS, productos], [RUTA_PARTNERS, partners]);

  res.status(201).json(nuevoPedido);
});

// Solo se pueden modificar las fechas de pago y de envío
app.put('/api/pedidos/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const pedido = pedidos.find(p => p.id === id);

  if (!pedido) {
    return res.status(404).json({ error: 'Pedido no encontrado' });
  }
  if (!req.body) {
    return res.status(400).json({ error: 'Faltan los datos' });
  }
  if ((req.body.fechaPago != null && !esFechaValida(req.body.fechaPago)) ||
      (req.body.fechaEnvio != null && !esFechaValida(req.body.fechaEnvio))) {
    return res.status(400).json({ error: 'Las fechas deben tener el formato AAAA-MM-DD' });
  }

  pedido.fechaPago = req.body.fechaPago ?? pedido.fechaPago;
  pedido.fechaEnvio = req.body.fechaEnvio ?? pedido.fechaEnvio;

  guardarTodo([RUTA_PEDIDOS, pedidos]);

  res.json(pedido);
});

// Cambio de estado: Pendiente -> Enviado
app.put('/api/pedidos/:codigo/enviar', comprobarToken, (req, res) => {
  const pedido = pedidos.find(p => p.codigo === req.params.codigo);

  if (!pedido) {
    return res.status(404).json({ error: 'Pedido no encontrado' });
  }
  if (pedido.estado !== 'Pendiente') {
    return res.status(409).json({ error: 'El pedido ya está ' + pedido.estado });
  }

  pedido.estado = 'Enviado';

  // Recurso relacionado: el partner tiene un pedido pendiente menos
  const partner = partners.find(p => p.id === pedido.partnerId);
  partner.pedidosPendientes = partner.pedidosPendientes - 1;

  guardarTodo([RUTA_PEDIDOS, pedidos], [RUTA_PARTNERS, partners]);

  res.json(pedido);
});

// Cambio de estado: Pendiente -> Cancelado
app.put('/api/pedidos/:codigo/cancelar', comprobarToken, (req, res) => {
  const pedido = pedidos.find(p => p.codigo === req.params.codigo);

  if (!pedido) {
    return res.status(404).json({ error: 'Pedido no encontrado' });
  }
  if (pedido.estado !== 'Pendiente') {
    return res.status(409).json({ error: 'El pedido ya está ' + pedido.estado });
  }

  pedido.estado = 'Cancelado';

  // Recursos relacionados: un pendiente menos y se devuelven las existencias
  const partner = partners.find(p => p.id === pedido.partnerId);
  partner.pedidosPendientes = partner.pedidosPendientes - 1;

  for (const linea of pedido.lineas) {
    const producto = productos.find(p => p.id === linea.productoId);
    producto.existencias = producto.existencias + linea.cantidad;
  }

  guardarTodo([RUTA_PEDIDOS, pedidos], [RUTA_PRODUCTOS, productos], [RUTA_PARTNERS, partners]);

  res.json(pedido);
});

// Solo se pueden borrar los pedidos cancelados
app.delete('/api/pedidos/:id', comprobarToken, (req, res) => {
  const id = Number(req.params.id);
  const index = pedidos.findIndex(p => p.id === id);

  if (index === -1) {
    return res.status(404).json({ error: 'Pedido no encontrado' });
  }
  if (pedidos[index].estado !== 'Cancelado') {
    return res.status(409).json({ error: 'No se puede borrar un pedido ' + pedidos[index].estado });
  }

  pedidos.splice(index, 1);
  guardarTodo([RUTA_PEDIDOS, pedidos]);

  res.json({ mensaje: 'Pedido eliminado correctamente' });
});

// ============================================================
// RUTA NO ENCONTRADA (404) Y ERRORES: siempre al final
// ============================================================
app.use((req, res) => {
  res.status(404).json({ error: 'Ruta no encontrada' });
});

// Por ejemplo, 400 si el JSON del body está mal escrito
app.use((err, req, res, next) => {
  res.status(err.status || 500).json({ error: 'Error al procesar la petición' });
});

app.listen(port, () => {
  console.log(pc.green(`Servidor escuchando en http://localhost:${port}`));
});
