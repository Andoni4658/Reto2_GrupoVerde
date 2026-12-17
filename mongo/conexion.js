// ============================================================
// conexion.js — Conexión con MongoDB Atlas (Acceso a Datos)
// ============================================================
// La cadena de conexión NO se escribe en el código: lleva el
// usuario y la contraseña de la base de datos. Se guarda en el
// fichero .env (que está en .gitignore, así no se sube a GitHub)
// y Node la lee con la opción --env-file=.env (ver package.json).
//
//   MONGODB_URI=mongodb+srv://usuario:contraseña@cluster0.xxxxx.mongodb.net/
//   MONGODB_BD=decasport        (opcional, por defecto "decasport")
// ============================================================

const { MongoClient } = require('mongodb');

// Nombre de la base de datos dentro del cluster.
const NOMBRE_BD = process.env.MONGODB_BD || 'decasport';

// Un único cliente para todo el programa: MongoClient ya gestiona
// por dentro un "pool" de conexiones, no hace falta abrir una por consulta.
let cliente = null;

// Abre la conexión (si no estaba abierta) y devuelve la base de datos.
async function conectar() {
    if (!process.env.MONGODB_URI) {
        // Error claro en vez de un fallo raro del driver.
        throw new Error('Falta MONGODB_URI en el fichero .env (mira el README).');
    }
    if (!cliente) {
        cliente = new MongoClient(process.env.MONGODB_URI, {
            serverSelectionTimeoutMS: 8000 // si en 8 s no llega a Atlas, da error
        });
        await cliente.connect();
        // ping: comprueba que de verdad hay conexión con el servidor.
        await cliente.db('admin').command({ ping: 1 });
        console.log(`Conectado a MongoDB Atlas (base de datos "${NOMBRE_BD}")`);
    }
    return cliente.db(NOMBRE_BD);
}

// Cierra la conexión al terminar, para que el programa acabe.
async function cerrar() {
    if (cliente) {
        await cliente.close();
        cliente = null;
    }
}

module.exports = { conectar, cerrar, NOMBRE_BD };
