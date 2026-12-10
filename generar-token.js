// Crea un token, lo muestra por consola y guarda solo su hash en .env
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const token = crypto.randomBytes(16).toString('hex');
const hash = crypto.createHash('sha256').update(token).digest('hex');

fs.writeFileSync(path.join(__dirname, '.env'), 'API_TOKEN_HASH=' + hash + '\n');

console.log('Tu token (cópialo, no se vuelve a mostrar): ' + token);
