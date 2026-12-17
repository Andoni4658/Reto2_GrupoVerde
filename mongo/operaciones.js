// ============================================================
// operaciones.js — Añadir, borrar y consultar en MongoDB Atlas
// ============================================================
// Uso (desde la carpeta mongo):
//   npm run anadir      -> inserta un partner de prueba (PAR900)
//   npm run borrar      -> borra ese partner
//   npm run consultas   -> consultas por criterio
// ============================================================

const { conectar, cerrar } = require('./conexion');

// Partner de prueba para la demo. Tiene los mismos campos que los de la API.
const PARTNER_PRUEBA = {
    id: 900,
    codigo: 'PAR900',
    nombre: 'Club de Prueba Acceso a Datos',
    direccion: 'Calle de Prueba 1, Donostia',
    telefono: '943000900',
    email: 'prueba@clubes.example',
    comercialId: 1,
    activo: true,
    pedidosPendientes: 0
};

// ---------- AÑADIR: insertOne ----------
async function anadir(db) {
    try {
        const r = await db.collection('partners').insertOne(PARTNER_PRUEBA);
        // insertedId es el _id que Mongo genera automáticamente (ObjectId).
        console.log(`Partner ${PARTNER_PRUEBA.codigo} añadido. _id: ${r.insertedId}`);
    } catch (err) {
        // 11000 = clave duplicada: el índice único de id/codigo lo impide.
        if (err.code === 11000) {
            console.log(`El partner ${PARTNER_PRUEBA.codigo} ya existe (índice único). Bórralo antes con npm run borrar.`);
        } else {
            throw err;
        }
    }
}

// ---------- BORRAR: deleteOne ----------
async function borrar(db) {
    // Misma regla que la API: no se borra un partner con pedidos pendientes.
    const pendientes = await db.collection('pedidos').countDocuments({
        partnerId: PARTNER_PRUEBA.id, estado: 'Pendiente'
    });
    if (pendientes > 0) {
        console.log(`No se borra: tiene ${pendientes} pedidos pendientes.`);
        return;
    }
    const r = await db.collection('partners').deleteOne({ codigo: PARTNER_PRUEBA.codigo });
    // deletedCount dice cuántos documentos se han borrado (0 si no existía).
    console.log(r.deletedCount === 1
        ? `Partner ${PARTNER_PRUEBA.codigo} borrado.`
        : `No había ningún partner ${PARTNER_PRUEBA.codigo}.`);
}

// ---------- CONSULTAS POR CRITERIO ----------
async function consultas(db) {
    // 1. Pedidos pendientes: filtro de igualdad.
    const pendientes = await db.collection('pedidos')
        .find({ estado: 'Pendiente' })
        .project({ _id: 0, codigo: 1, fecha: 1, partnerId: 1, total: 1 })
        .toArray();
    console.log('\n1. Pedidos pendientes  { estado: "Pendiente" }');
    console.table(pendientes);

    // 2. Partners activos de un comercial: dos condiciones a la vez (AND).
    const deAne = await db.collection('partners')
        .find({ comercialId: 1, activo: true })
        .project({ _id: 0, codigo: 1, nombre: 1 })
        .sort({ nombre: 1 })
        .toArray();
    console.log('\n2. Partners activos del comercial 1  { comercialId: 1, activo: true }');
    console.table(deAne);

    // 3. Productos con poco stock: operador de comparación $lt (menor que).
    const pocoStock = await db.collection('productos')
        .find({ existencias: { $lt: 5 } })
        .project({ _id: 0, codigo: 1, nombre: 1, existencias: 1 })
        .toArray();
    console.log('\n3. Productos con menos de 5 unidades  { existencias: { $lt: 5 } }');
    console.table(pocoStock);

    // 4. Productos en un rango de precio, del más barato al más caro ($gte y $lte).
    const rango = await db.collection('productos')
        .find({ precio: { $gte: 15, $lte: 25 } })
        .project({ _id: 0, codigo: 1, nombre: 1, precio: 1 })
        .sort({ precio: 1 })
        .toArray();
    console.log('\n4. Productos entre 15 € y 25 €  { precio: { $gte: 15, $lte: 25 } }');
    console.table(rango);

    // 5. Agregación: importe total de pedidos por partner (como GROUP BY en SQL).
    //    $lookup une con la colección partners para sacar el nombre (como un JOIN).
    const porPartner = await db.collection('pedidos').aggregate([
        { $match: { estado: { $ne: 'Cancelado' } } },
        { $group: { _id: '$partnerId', pedidos: { $sum: 1 }, importe: { $sum: '$total' } } },
        { $lookup: { from: 'partners', localField: '_id', foreignField: 'id', as: 'partner' } },
        { $project: { _id: 0, partner: { $first: '$partner.nombre' }, pedidos: 1, importe: 1 } },
        { $sort: { importe: -1 } }
    ]).toArray();
    console.log('\n5. Importe de pedidos (no cancelados) por partner  aggregate $group + $lookup');
    console.table(porPartner);
}

const ACCIONES = { anadir, borrar, consultas };

async function main() {
    const accion = process.argv[2];
    if (!ACCIONES[accion]) {
        console.log('Uso: node --env-file=.env operaciones.js anadir | borrar | consultas');
        return;
    }
    const db = await conectar();
    await ACCIONES[accion](db);
}

main()
    .catch(err => { console.error('Error:', err.message); process.exitCode = 1; })
    .finally(cerrar);
