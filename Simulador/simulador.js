// =========================================================
// Simulador HTTP del ERP DecaSport (Reto 2 - Interfaces)
// Cumple Documentacion/contrato_http.md
// Los datos están en memoria: se pierden al parar el simulador.
// =========================================================
const express = require('express');
const crypto = require('crypto');

const app = express();
app.use(express.json());

const PUERTO = process.env.PUERTO || 3001;

// Valores permitidos (los mismos que en el contrato)
const FASES = ['nueva', 'calificada', 'propuesta'];
const TIPOS_ACTUACION = ['llamada', 'reunion', 'nota'];
const IVAS = [0, 4, 10, 21];

// ---------------------------------------------------------
// Datos en memoria
// ---------------------------------------------------------
const usuarios = [
  { id: 1, nombre: 'Ane Lagos', email: 'ane@decasport.es',
    password_hash: '03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4',
    departamento: 'Ventas', activo: true }
];

const clientes = [
  { id: 1, nombre: 'Club Deportivo Urumea', nif: 'G20000001', contacto: 'Jon Etxeberria', email: 'urumea@clubes.es',
    telefono: '943000001', ciudad: 'Donostia', pais: 'España', usuario_comercial_id: 1 },
  { id: 2, nombre: 'Gimnasio Anoeta', nif: 'B20000002', contacto: 'Maite Ugarte', email: 'info@anoeta.es',
    telefono: '943000002', ciudad: 'Donostia', pais: 'España', usuario_comercial_id: 1 },
  { id: 3, nombre: 'Colegio Txingudi', nif: 'Q20000003', contacto: 'Iker Sarasola', email: 'deportes@txingudi.eus',
    telefono: '943000003', ciudad: 'Irun', pais: 'España', usuario_comercial_id: 1 }
];

const productos = [
  { id: 1, codigo: 'ART001', nombre: 'Camiseta de equipo', tipo_producto: 'Camisetas', precio_venta: 19.95, stock_actual: 40 },
  { id: 2, codigo: 'ART002', nombre: 'Pantalón corto', tipo_producto: 'Pantalones', precio_venta: 14.50, stock_actual: 30 },
  { id: 3, codigo: 'ART003', nombre: 'Balón de fútbol', tipo_producto: 'Balones', precio_venta: 24.90, stock_actual: 15 },
  { id: 4, codigo: 'ART004', nombre: 'Medias deportivas', tipo_producto: 'Accesorios', precio_venta: 6.95, stock_actual: 80 },
  { id: 5, codigo: 'ART005', nombre: 'Chándal de club', tipo_producto: 'Chándals', precio_venta: 49.00, stock_actual: 12 }
];

const oportunidades = [
  { id: 1, cliente_id: 1, usuario_id: 1, titulo: 'Equipaciones temporada 2027', fase: 'propuesta',
    estado: 'abierta', valor_estimado: 2500.00, fecha_creacion: '2026-11-20T10:30:00', fecha_cierre: '2026-12-31', motivo_perdida: '' },
  { id: 2, cliente_id: 2, usuario_id: 1, titulo: 'Material para clases dirigidas', fase: 'nueva',
    estado: 'abierta', valor_estimado: 1200.00, fecha_creacion: '2026-12-01T12:00:00', fecha_cierre: '2027-01-31', motivo_perdida: '' }
];

const actuaciones = [
  { id: 1, oportunidad_id: 1, tipo: 'llamada', fecha: '2026-11-21T09:00:00',
    descripcion: 'Llamada para presentar el catálogo de equipaciones', usuario_id: 1 }
];

// Los documentos guardan solo los datos que se envían; los totales se calculan con calcularLineas()
const documentos = [
  { id: 1, tipo: 'presupuesto', estado: 'borrador', cliente_id: 1, oportunidad_id: 1, usuario_id: 1,
    fecha: '2026-11-25T11:00:00', fecha_validez: '2026-12-25',
    lineas: [
      { producto_id: 1, descripcion: 'Camiseta de equipo', cantidad: 20, precio_unitario: 19.95, iva: 21 },
      { producto_id: 3, descripcion: 'Balón de fútbol', cantidad: 5, precio_unitario: 24.90, iva: 21 }
    ] }
];

// Contadores para dar el siguiente id en las altas (hacen de AUTO_INCREMENT)
let siguienteIdCliente = 4;
let siguienteIdOportunidad = 3;
let siguienteIdActuacion = 2;
let siguienteIdDocumento = 2;

// ---------------------------------------------------------
// Funciones de ayuda
// ---------------------------------------------------------

// Devuelve un error con el formato del contrato: { campo, mensaje }
function error(res, codigo, campo, mensaje) {
  return res.status(codigo).json({ campo, mensaje });
}

// Fecha y hora actual en formato "2026-12-04T10:30:00" (hora local)
function ahora() {
  const d = new Date();
  d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
  return d.toISOString().slice(0, 19);
}

// Redondea a 2 decimales
function redondear(numero) {
  return Math.round(numero * 100) / 100;
}

function buscarCliente(id) {
  return clientes.find(c => c.id === Number(id));
}

function buscarProducto(id) {
  return productos.find(p => p.id === Number(id));
}

function buscarOportunidad(id) {
  return oportunidades.find(o => o.id === Number(id));
}

function buscarDocumento(id) {
  return documentos.find(d => d.id === Number(id));
}

// ---------------------------------------------------------
// Login
// ---------------------------------------------------------
app.post('/api/login', (req, res) => {
  const { email, password } = req.body;

  if (!email) return error(res, 400, 'email', 'El email es obligatorio');
  if (!password) return error(res, 400, 'password', 'La contraseña es obligatoria');

  const hash = crypto.createHash('sha256').update(password).digest('hex');
  const usuario = usuarios.find(u => u.email === email && u.password_hash === hash && u.activo);

  if (!usuario) return error(res, 401, '', 'Email o contraseña incorrectos');

  res.json({ id: usuario.id, nombre: usuario.nombre, departamento: usuario.departamento });
});

// ---------------------------------------------------------
// Clientes
// ---------------------------------------------------------
app.get('/api/clientes', (req, res) => {
  const texto = (req.query.texto || '').toLowerCase();
  const lista = clientes.filter(c =>
    c.nombre.toLowerCase().includes(texto) || c.nif.toLowerCase().includes(texto));
  res.json(lista);
});

app.get('/api/clientes/:id', (req, res) => {
  const cliente = buscarCliente(req.params.id);
  if (!cliente) return error(res, 404, '', 'El cliente no existe');
  res.json(cliente);
});

// Comprueba los datos de un cliente. Devuelve el error o null si está todo bien.
function validarCliente(datos, idActual) {
  if (!datos.nombre) return { codigo: 400, campo: 'nombre', mensaje: 'El nombre es obligatorio' };
  if (!datos.nif) return { codigo: 400, campo: 'nif', mensaje: 'El NIF es obligatorio' };
  if (datos.email && !datos.email.includes('@'))
    return { codigo: 400, campo: 'email', mensaje: 'El email no es válido' };
  if (clientes.some(c => c.nif === datos.nif && c.id !== idActual))
    return { codigo: 409, campo: 'nif', mensaje: 'Ya existe un cliente con ese NIF' };
  return null;
}

app.post('/api/clientes', (req, res) => {
  const fallo = validarCliente(req.body, 0);
  if (fallo) return error(res, fallo.codigo, fallo.campo, fallo.mensaje);

  const { nombre, nif, contacto, email, telefono, ciudad, pais, usuario_comercial_id } = req.body;
  const nuevo = { id: siguienteIdCliente++, nombre, nif, contacto: contacto || '', email: email || '', telefono: telefono || '',
                  ciudad: ciudad || '', pais: pais || '', usuario_comercial_id: usuario_comercial_id || 1 };
  clientes.push(nuevo);
  res.status(201).json(nuevo);
});

app.put('/api/clientes/:id', (req, res) => {
  const cliente = buscarCliente(req.params.id);
  if (!cliente) return error(res, 404, '', 'El cliente no existe');

  const fallo = validarCliente(req.body, cliente.id);
  if (fallo) return error(res, fallo.codigo, fallo.campo, fallo.mensaje);

  const { nombre, nif, contacto, email, telefono, ciudad, pais } = req.body;
  Object.assign(cliente, { nombre, nif, contacto: contacto || '', email: email || '', telefono: telefono || '',
                           ciudad: ciudad || '', pais: pais || '' });
  res.json(cliente);
});

// ---------------------------------------------------------
// Productos (solo consulta: no hay POST ni PUT)
// ---------------------------------------------------------
app.get('/api/productos', (req, res) => {
  const texto = (req.query.texto || '').toLowerCase();
  const lista = productos.filter(p =>
    p.nombre.toLowerCase().includes(texto) || p.codigo.toLowerCase().includes(texto));
  res.json(lista);
});

app.get('/api/productos/:id', (req, res) => {
  const producto = buscarProducto(req.params.id);
  if (!producto) return error(res, 404, '', 'El producto no existe');
  res.json(producto);
});

// ---------------------------------------------------------
// Oportunidades (CRM)
// ---------------------------------------------------------

// Prepara una oportunidad para enviarla: añade el nombre del cliente
function verOportunidad(o) {
  const cliente = buscarCliente(o.cliente_id);
  return {
    id: o.id,
    cliente_id: o.cliente_id,
    cliente_nombre: cliente ? cliente.nombre : '',
    usuario_id: o.usuario_id,
    titulo: o.titulo,
    fase: o.fase,
    estado: o.estado,
    valor_estimado: o.valor_estimado,
    fecha_creacion: o.fecha_creacion,
    fecha_cierre: o.fecha_cierre,
    motivo_perdida: o.motivo_perdida
  };
}

// Comprueba título, valor y fase. Si comprobarCliente es true, también el cliente (solo en el alta).
function validarOportunidad(datos, comprobarCliente) {
  if (comprobarCliente && !buscarCliente(datos.cliente_id))
    return { campo: 'cliente_id', mensaje: 'El cliente no existe' };
  if (!datos.titulo) return { campo: 'titulo', mensaje: 'El título es obligatorio' };
  if (datos.valor_estimado !== undefined &&
      (typeof datos.valor_estimado !== 'number' || datos.valor_estimado < 0))
    return { campo: 'valor_estimado', mensaje: 'El valor estimado debe ser un número mayor o igual que 0' };
  if (datos.fecha_cierre && !/^\d{4}-\d{2}-\d{2}$/.test(datos.fecha_cierre))
    return { campo: 'fecha_cierre', mensaje: 'La fecha de cierre debe tener el formato AAAA-MM-DD' };
  if (datos.fase !== undefined && !FASES.includes(datos.fase))
    return { campo: 'fase', mensaje: 'La fase debe ser: ' + FASES.join(', ') };
  return null;
}

// Filtros: estado (sin estado = solo abiertas; "todas" = todas), fase, desde y hasta (AAAA-MM-DD)
app.get('/api/oportunidades', (req, res) => {
  const { estado, fase, desde, hasta } = req.query;

  let lista = oportunidades;
  if (!estado) lista = lista.filter(o => o.estado === 'abierta');
  else if (estado !== 'todas') lista = lista.filter(o => o.estado === estado);
  if (fase) lista = lista.filter(o => o.fase === fase);
  if (desde) lista = lista.filter(o => o.fecha_creacion.slice(0, 10) >= desde);
  if (hasta) lista = lista.filter(o => o.fecha_creacion.slice(0, 10) <= hasta);

  res.json(lista.map(verOportunidad));
});

app.get('/api/oportunidades/:id', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');
  res.json(verOportunidad(oportunidad));
});

app.post('/api/oportunidades', (req, res) => {
  const fallo = validarOportunidad(req.body, true);
  if (fallo) return error(res, 400, fallo.campo, fallo.mensaje);

  const { cliente_id, usuario_id, titulo, fase, valor_estimado, fecha_cierre } = req.body;
  const nueva = {
    id: siguienteIdOportunidad++,
    cliente_id: Number(cliente_id),
    usuario_id: usuario_id || 1,
    titulo,
    fase: fase || 'nueva',
    estado: 'abierta',
    valor_estimado: redondear(valor_estimado || 0),
    fecha_creacion: ahora(),
    fecha_cierre: fecha_cierre || '',
    motivo_perdida: ''
  };
  oportunidades.push(nueva);
  res.status(201).json(verOportunidad(nueva));
});

// Solo se cambian título, fase y valor, y solo si la oportunidad está abierta
app.put('/api/oportunidades/:id', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');
  if (oportunidad.estado !== 'abierta')
    return error(res, 409, '', 'Solo se puede modificar una oportunidad abierta');

  const fallo = validarOportunidad(req.body, false);
  if (fallo) return error(res, 400, fallo.campo, fallo.mensaje);

  const { titulo, fase, valor_estimado, fecha_cierre } = req.body;
  oportunidad.titulo = titulo;
  if (fecha_cierre !== undefined) oportunidad.fecha_cierre = fecha_cierre;
  if (fase !== undefined) oportunidad.fase = fase;
  if (valor_estimado !== undefined) oportunidad.valor_estimado = redondear(valor_estimado);
  res.json(verOportunidad(oportunidad));
});

// Ganar NO confirma ningún presupuesto: son operaciones separadas (como en Odoo)
app.post('/api/oportunidades/:id/ganar', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');
  if (oportunidad.estado !== 'abierta')
    return error(res, 409, '', 'La oportunidad ya está ' + oportunidad.estado);

  oportunidad.estado = 'ganada';
  res.json(verOportunidad(oportunidad));
});

app.post('/api/oportunidades/:id/perder', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');
  if (oportunidad.estado !== 'abierta')
    return error(res, 409, '', 'La oportunidad ya está ' + oportunidad.estado);
  if (!req.body.motivo) return error(res, 400, 'motivo', 'Hay que indicar el motivo de la pérdida');

  oportunidad.estado = 'perdida';
  oportunidad.motivo_perdida = req.body.motivo;
  res.json(verOportunidad(oportunidad));
});

// Recupera una oportunidad perdida: vuelve a estar abierta en la misma fase
app.post('/api/oportunidades/:id/reabrir', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');
  if (oportunidad.estado !== 'perdida')
    return error(res, 409, '', 'Solo se puede reabrir una oportunidad perdida');

  oportunidad.estado = 'abierta';
  oportunidad.motivo_perdida = '';
  res.json(verOportunidad(oportunidad));
});

// ---------------------------------------------------------
// Actuaciones (seguimiento de una oportunidad)
// ---------------------------------------------------------
app.get('/api/oportunidades/:id/actuaciones', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');
  res.json(actuaciones.filter(a => a.oportunidad_id === oportunidad.id));
});

app.post('/api/oportunidades/:id/actuaciones', (req, res) => {
  const oportunidad = buscarOportunidad(req.params.id);
  if (!oportunidad) return error(res, 404, '', 'La oportunidad no existe');

  const { tipo, fecha, descripcion, usuario_id } = req.body;
  if (!TIPOS_ACTUACION.includes(tipo))
    return error(res, 400, 'tipo', 'El tipo debe ser: ' + TIPOS_ACTUACION.join(', '));
  if (!descripcion) return error(res, 400, 'descripcion', 'La descripción es obligatoria');

  const nueva = {
    id: siguienteIdActuacion++,
    oportunidad_id: oportunidad.id,
    tipo,
    fecha: fecha || ahora(),
    descripcion,
    usuario_id: usuario_id || 1
  };
  actuaciones.push(nueva);
  res.status(201).json(nueva);
});

// ---------------------------------------------------------
// Documentos comerciales (Ventas): presupuestos y pedidos
// ---------------------------------------------------------

// Calcula subtotales, base imponible, IVA y total a partir de las líneas
function calcularLineas(lineas) {
  let base = 0;
  let totalIva = 0;
  const resultado = lineas.map(l => {
    const producto = buscarProducto(l.producto_id);
    const subtotal = redondear(l.cantidad * l.precio_unitario);
    base += subtotal;
    totalIva += subtotal * l.iva / 100;
    return {
      producto_id: l.producto_id,
      producto_nombre: producto ? producto.nombre : '',
      descripcion: l.descripcion,
      cantidad: l.cantidad,
      precio_unitario: l.precio_unitario,
      iva: l.iva,
      subtotal
    };
  });
  base = redondear(base);
  totalIva = redondear(totalIva);
  return { lineas: resultado, base_imponible: base, total_iva: totalIva, total: redondear(base + totalIva) };
}

// Prepara un documento para enviarlo: nombre del cliente, líneas con nombre y totales
function verDocumento(d) {
  const cliente = buscarCliente(d.cliente_id);
  const calculo = calcularLineas(d.lineas);
  return {
    id: d.id,
    tipo: d.tipo,
    estado: d.estado,
    cliente_id: d.cliente_id,
    cliente_nombre: cliente ? cliente.nombre : '',
    oportunidad_id: d.oportunidad_id,
    usuario_id: d.usuario_id,
    fecha: d.fecha,
    fecha_validez: d.fecha_validez,
    lineas: calculo.lineas,
    base_imponible: calculo.base_imponible,
    total_iva: calculo.total_iva,
    total: calculo.total
  };
}

// Comprueba cliente, oportunidad y líneas. Devuelve el error o null.
function validarDocumento(datos) {
  if (!buscarCliente(datos.cliente_id)) return { campo: 'cliente_id', mensaje: 'El cliente no existe' };
  if (datos.oportunidad_id && !buscarOportunidad(datos.oportunidad_id))
    return { campo: 'oportunidad_id', mensaje: 'La oportunidad no existe' };
  if (!Array.isArray(datos.lineas) || datos.lineas.length === 0)
    return { campo: 'lineas', mensaje: 'El presupuesto tiene que tener al menos una línea' };

  for (const l of datos.lineas) {
    if (!buscarProducto(l.producto_id))
      return { campo: 'lineas', mensaje: 'El producto ' + l.producto_id + ' no existe' };
    if (typeof l.cantidad !== 'number' || l.cantidad <= 0)
      return { campo: 'lineas', mensaje: 'La cantidad debe ser mayor que 0' };
    if (l.precio_unitario !== undefined && (typeof l.precio_unitario !== 'number' || l.precio_unitario < 0))
      return { campo: 'lineas', mensaje: 'El precio no puede ser negativo' };
    if (l.descripcion !== undefined && typeof l.descripcion !== 'string')
      return { campo: 'lineas', mensaje: 'La descripción de la línea debe ser un texto' };
    if (l.iva !== undefined && !IVAS.includes(l.iva))
      return { campo: 'lineas', mensaje: 'El IVA debe ser: ' + IVAS.join(', ') };
  }
  if (datos.fecha_validez && !/^\d{4}-\d{2}-\d{2}$/.test(datos.fecha_validez))
    return { campo: 'fecha_validez', mensaje: 'La fecha de validez debe tener el formato AAAA-MM-DD' };
  return null;
}

// Un presupuesto por oportunidad: busca otro documento (no cancelado) de la misma oportunidad
function otroDocumentoDeOportunidad(oportunidadId, idActual) {
  if (!oportunidadId) return null;
  return documentos.find(d => d.oportunidad_id === Number(oportunidadId) &&
                              d.id !== idActual && d.estado !== 'cancelado');
}

// Suma días a una fecha y la devuelve como AAAA-MM-DD
function sumarDias(fecha, dias) {
  const f = new Date(fecha);
  f.setDate(f.getDate() + dias);
  return f.toISOString().slice(0, 10);
}

// Copia las líneas que llegan. Si no viene precio o IVA, usa el precio del catálogo y el 21 %.
function copiarLineas(lineas) {
  return lineas.map(l => ({
    producto_id: Number(l.producto_id),
    descripcion: l.descripcion ? l.descripcion : buscarProducto(l.producto_id).nombre,
    cantidad: l.cantidad,
    precio_unitario: l.precio_unitario !== undefined ? l.precio_unitario : buscarProducto(l.producto_id).precio_venta,
    iva: l.iva !== undefined ? l.iva : 21
  }));
}

// Filtros: tipo, estado y cliente_id
app.get('/api/documentos', (req, res) => {
  const { tipo, estado, cliente_id, oportunidad_id } = req.query;

  let lista = documentos;
  if (tipo) lista = lista.filter(d => d.tipo === tipo);
  if (estado) lista = lista.filter(d => d.estado === estado);
  if (cliente_id) lista = lista.filter(d => d.cliente_id === Number(cliente_id));
  if (oportunidad_id) lista = lista.filter(d => d.oportunidad_id === Number(oportunidad_id));

  res.json(lista.map(verDocumento));
});

app.get('/api/documentos/:id', (req, res) => {
  const documento = buscarDocumento(req.params.id);
  if (!documento) return error(res, 404, '', 'El documento no existe');
  res.json(verDocumento(documento));
});

// Siempre se crea como presupuesto en borrador
app.post('/api/documentos', (req, res) => {
  const fallo = validarDocumento(req.body);
  if (fallo) return error(res, 400, fallo.campo, fallo.mensaje);

  const otro = otroDocumentoDeOportunidad(req.body.oportunidad_id, 0);
  if (otro) return error(res, 409, 'oportunidad_id', 'Esta oportunidad ya tiene el presupuesto S' + String(otro.id).padStart(5, '0'));

  const { cliente_id, oportunidad_id, usuario_id, lineas, fecha_validez } = req.body;
  const fecha = ahora();
  const nuevo = {
    id: siguienteIdDocumento++,
    tipo: 'presupuesto',
    estado: 'borrador',
    cliente_id: Number(cliente_id),
    oportunidad_id: oportunidad_id ? Number(oportunidad_id) : null,
    usuario_id: usuario_id || 1,
    fecha,
    fecha_validez: fecha_validez || sumarDias(fecha, 30),
    lineas: copiarLineas(lineas)
  };
  documentos.push(nuevo);
  res.status(201).json(verDocumento(nuevo));
});

// Solo se edita un presupuesto en borrador
app.put('/api/documentos/:id', (req, res) => {
  const documento = buscarDocumento(req.params.id);
  if (!documento) return error(res, 404, '', 'El documento no existe');
  if (documento.estado !== 'borrador')
    return error(res, 409, '', 'Solo se puede editar un presupuesto en borrador');

  const fallo = validarDocumento(req.body);
  if (fallo) return error(res, 400, fallo.campo, fallo.mensaje);

  const otro = otroDocumentoDeOportunidad(req.body.oportunidad_id, documento.id);
  if (otro) return error(res, 409, 'oportunidad_id', 'Esta oportunidad ya tiene el presupuesto S' + String(otro.id).padStart(5, '0'));

  const { cliente_id, oportunidad_id, lineas, fecha_validez } = req.body;
  if (fecha_validez) documento.fecha_validez = fecha_validez;
  documento.cliente_id = Number(cliente_id);
  documento.oportunidad_id = oportunidad_id ? Number(oportunidad_id) : null;
  documento.lineas = copiarLineas(lineas);
  res.json(verDocumento(documento));
});

// Confirmar: el presupuesto pasa a pedido con el MISMO id (como en Odoo)
app.post('/api/documentos/:id/confirmar', (req, res) => {
  const documento = buscarDocumento(req.params.id);
  if (!documento) return error(res, 404, '', 'El documento no existe');
  if (documento.estado !== 'borrador')
    return error(res, 409, '', 'Solo se puede confirmar un presupuesto en borrador');

  documento.tipo = 'pedido';
  documento.estado = 'confirmado';
  res.json(verDocumento(documento));
});

// Cancelar: no se borra, se queda guardado como cancelado
app.post('/api/documentos/:id/cancelar', (req, res) => {
  const documento = buscarDocumento(req.params.id);
  if (!documento) return error(res, 404, '', 'El documento no existe');
  if (documento.estado === 'cancelado')
    return error(res, 409, '', 'El documento ya está cancelado');

  documento.estado = 'cancelado';
  res.json(verDocumento(documento));
});

// ---------------------------------------------------------
// Rutas que no existen y JSON mal escrito
// ---------------------------------------------------------
app.use((req, res) => {
  error(res, 404, '', 'La ruta ' + req.method + ' ' + req.url + ' no existe');
});

app.use((err, req, res, next) => {
  if (err.type === 'entity.parse.failed') return error(res, 400, '', 'El JSON enviado no es válido');
  console.error(err);
  error(res, 500, '', 'Error interno del simulador');
});

// ---------------------------------------------------------
// Arranque
// ---------------------------------------------------------
app.listen(PUERTO, '127.0.0.1', () => {
  console.log(`Simulador DecaSport en http://127.0.0.1:${PUERTO}`);
});
