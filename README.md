# Reto 2 - Grupo Verde (DecaSport)

## Estructura

| Carpeta | Qué hay |
|---|---|
| `BaseDatos` | Scripts de MySQL: tablas (`decasport_mysql.sql`) y datos de prueba (`datos_prueba.sql`) |
| `ERP_Escritorio/DecaSportERP` | Aplicación de escritorio ERP (VB.NET, Windows Forms, .NET 10) contra MySQL |
| `Simulador` | Simulador HTTP (Node + Express) con los datos en memoria; cumple `Documentacion/contrato_http.md` |
| `Documentacion` | Contrato HTTP y demás documentación del reto |

## Simulador: puesta en marcha

1. En `Simulador`, instalar dependencias: `npm install` (si PowerShell bloquea `npm`, usar `npm.cmd install`).
2. Arrancar: `npm start` (o `npm.cmd start`). Escucha en `http://127.0.0.1:3001`.
3. Las peticiones de prueba están en `Simulador/pruebas.http` (extensión REST Client de VS Code).
   Hay que lanzarlas en orden con el simulador recién arrancado, porque unas dependen de otras.

## ERP de escritorio: puesta en marcha

1. En MySQL Workbench, ejecutar en este orden:
   1. `BaseDatos/decasport_mysql.sql`: crea la base de datos `decasport_erp` y sus tablas.
   2. `BaseDatos/datos_prueba.sql`: mete un usuario, productos y un cliente de prueba.
2. En `ERP_Escritorio/DecaSportERP`, copiar `conexion.ejemplo.txt` como `conexion.txt` y poner la contraseña de MySQL de cada uno.
   `conexion.txt` está en el `.gitignore`: no se sube a GitHub.
3. Abrir `DecaSportERP.slnx` en Visual Studio y pulsar F5.
4. Entrar con el usuario de prueba: `ane@decasport.es` / `1234`.
