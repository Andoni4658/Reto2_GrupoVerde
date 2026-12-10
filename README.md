# Reto 2 - Grupo Verde (DecaSport)

## Estructura

| Carpeta | Qué hay |
|---|---|
| `ERP_Escritorio/DecaSportERP` | Aplicación de escritorio ERP (VB.NET, Windows Forms, .NET 10): trabaja contra el simulador por HTTP, sin base de datos |
| `Simulador` | Simulador HTTP (Node + Express) con los datos en memoria; cumple `Documentacion/contrato_http.md` |
| `Documentacion` | Contrato HTTP y demás documentación del reto |

## Simulador: puesta en marcha

1. En `Simulador`, instalar dependencias: `npm install` (si PowerShell bloquea `npm`, usar `npm.cmd install`).
2. Arrancar: `npm start` (o `npm.cmd start`). Escucha en `http://127.0.0.1:3001`.
3. Las peticiones de prueba están en `Simulador/pruebas.http` (extensión REST Client de VS Code).
   Hay que lanzarlas en orden con el simulador recién arrancado, porque unas dependen de otras.

## ERP de escritorio: puesta en marcha

1. Arrancar antes el simulador (apartado anterior). La aplicación no usa base de datos: todos los datos los lee y guarda el simulador por HTTP.
2. Abrir `ERP_Escritorio/DecaSportERP/DecaSportERP.slnx` en Visual Studio y pulsar F5.
3. Entrar con el usuario de prueba: `ane@decasport.es` / `1234`.

Como el simulador guarda los datos en memoria, al reiniciarlo vuelven los datos de prueba.
