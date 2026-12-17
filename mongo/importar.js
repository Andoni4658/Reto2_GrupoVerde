// ============================================================
// importar.js — Carga los datos de la API (DATOS_API/*.json)
// en MongoDB Atlas, una colección por recurso.
// ============================================================
// Se puede ejecutar las veces que haga falta: usa "upsert"
// (si el documento con ese id ya existe lo reemplaza, si no lo crea),
// así nunca se duplican los datos.
// ============================================================

const fs = require('fs');
const path = require('path');
const { conectar, cerrar } = require('./conexion');

// Carpeta con los JSON de la API de PSP (está un nivel por encima).
const CARPETA = process.env.DATOS_API || path.join(__dirname, '..', 'DATOS_API');

// Las cinco colecciones, con el mismo nombre que los recursos de la API.
const COLECCIONES = ['comerciales', 'partners', 'categorias', 'productos', 'pedidos'];

async function importar() {
    const db = await conectar();

    for (const nombre of COLECCIONES) {
        const fichero = path.join(CARPETA, nombre + '.json');
        const documentos = JSON.parse(fs.readFileSync(fichero, 'utf8'));
        const coleccion = db.collection(nombre);

        // Índices únicos: Mongo no deja guardar dos documentos con el
        // mismo id o el mismo código (como una PRIMARY KEY / UNIQUE en SQL).
        await coleccion.createIndex({ id: 1 }, { unique: true });
        await coleccion.createIndex({ codigo: 1 }, { unique: true });

        // bulkWrite: manda todas las operaciones en una sola petición a Atlas.
        const operaciones = documentos.map(doc => ({
            replaceOne: { filter: { id: doc.id }, replacement: doc, upsert: true }
        }));
        if (operaciones.length > 0) {
            const r = await coleccion.bulkWrite(operaciones);
            console.log(`${nombre}: ${documentos.length} documentos (nuevos: ${r.upsertedCount}, actualizados: ${r.modifiedCount})`);
        } else {
            console.log(`${nombre}: el fichero está vacío`);
        }
    }

    // Índices para las consultas por criterio (ver operaciones.js):
    // hacen que buscar por estado, comercial o existencias sea rápido.
    await db.collection('pedidos').createIndex({ estado: 1 });
    await db.collection('partners').createIndex({ comercialId: 1 });
    await db.collection('productos').createIndex({ existencias: 1 });
}

importar()
    .catch(err => { console.error('Error al importar:', err.message); process.exitCode = 1; })
    .finally(cerrar);
