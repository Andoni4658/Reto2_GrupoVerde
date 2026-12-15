# Manual de usuario — DecaSport ERP

DecaSport ERP es la aplicación de escritorio del departamento comercial de DecaSport. Gestiona el **CRM** (clientes y oportunidades) y las **Ventas** (presupuestos y pedidos), siguiendo el funcionamiento de Odoo.

## 1. Requisitos y puesta en marcha

- Windows 10 u 11 de 64 bits.
- **Node.js 18 o superior** para el simulador.
- **Java 17 o superior** para el registro de actividad (sin Java la aplicación funciona, pero no guarda la actividad).

1. Abrir una terminal en la carpeta `Simulador` y ejecutar `npm install` (solo la primera vez) y `npm start`. Debe quedar abierta.
2. Ejecutar `DecaSportERP.exe`.

> El simulador guarda los datos **en memoria**: al cerrarlo, vuelven los datos de ejemplo.

## 2. Inicio de sesión

Escribir el email y la contraseña y pulsar **Entrar** (o Intro). Usuario de prueba: `ane@decasport.es` / `1234`.

![Inicio de sesión](capturas/manual_login.png)

## 3. Pantalla principal

A la izquierda está el menú: **Inventario, Clientes, Oportunidades, Presupuestos, Informes, Actividad** y, abajo, **Cerrar sesión**. Cada opción se abre en la zona central. Arriba a la derecha aparece el usuario.

![Pantalla principal](capturas/manual_menu.png)

## 4. Clientes

- **Buscar**: escribir parte del nombre o del NIF.
- **Nuevo**: rellenar los datos (nombre y NIF obligatorios; el NIF no se puede repetir) y **Guardar**.
- **Modificar**: doble clic en el cliente.

## 5. Oportunidades (CRM)

- La lista muestra por defecto las **abiertas**. Se puede filtrar por **fase** y **situación**, buscar por título o cliente, y volver al inicio con **Limpiar filtros**.
- **Nuevo**: elegir cliente, título, fase, ingreso previsto y (opcional) fecha prevista de cierre.
- En la ficha:
  - **Ganar / Perder** (pide el motivo) / **Reabrir** una perdida.
  - **Seguimiento**: añadir llamadas, reuniones o notas con su fecha.
  - **Presupuesto**: crea el presupuesto de la oportunidad o abre el que ya tiene.

![Ficha de oportunidad](capturas/manual_oportunidad.png)

## 6. Presupuestos y pedidos (Ventas)

- La lista muestra presupuestos y pedidos con número (S00001), cliente, fecha, validez y total. Filtros por tipo y estado, y búsqueda por número o cliente.
- **Nuevo** o desde la oportunidad: elegir cliente, oportunidad (opcional) y **válido hasta**; añadir líneas (producto, cantidad, precio, IVA). La descripción de cada línea se puede editar. Los totales se calculan solos.
- **Confirmar**: el presupuesto pasa a **pedido** con el mismo número y ya no se puede modificar.
- **Cancelar**: el documento no se borra, queda como cancelado.
- **Documento**: muestra el presupuesto o pedido listo para enviar. **Exportar HTML** lo guarda; **Abrir para PDF** lo abre en el navegador para guardarlo como PDF con **Ctrl+P → Guardar como PDF**.

![Ficha de presupuesto](capturas/manual_presupuesto.png)

## 7. Informes

**Informes → Informe de oportunidades**: elegir qué fecha se usa (creación o cierre previsto), el periodo y la situación, y pulsar **Generar**. Muestra las oportunidades agrupadas por etapa con su recuento, suma y total. **Exportar HTML** lo guarda para enviarlo o imprimirlo.

![Informe de oportunidades](capturas/manual_informe.png)

## 8. Actividad

Muestra las últimas operaciones (crear oportunidad, crear presupuesto, confirmar pedido, etc.) con fecha y hora, módulo, identificador y resultado. Las que fallaron salen en rojo. Se guardan en `actividad.log`, junto al programa.

![Actividad](capturas/manual_actividad.png)

## 9. Teclado

- **Tab / Mayús+Tab**: pasar de un campo a otro.
- **Intro**: guardar la ficha. **Esc**: cerrar sin guardar.

## 10. Mensajes habituales

| Mensaje | Qué hacer |
|---|---|
| No se puede conectar con el servidor | Arrancar el simulador (`npm start` en la carpeta Simulador) |
| Ya existe un cliente con ese NIF | Revisar el NIF o buscar el cliente que ya existe |
| Esta oportunidad ya tiene el presupuesto S0000X | Abrir ese presupuesto desde la oportunidad, o cancelarlo si se quiere hacer otro |
| No se encuentra Java (en Actividad) | Instalar Java 17 o superior |
