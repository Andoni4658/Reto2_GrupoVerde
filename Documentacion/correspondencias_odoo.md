# Correspondencias con Odoo

DecaSport ERP sigue el flujo de Odoo: **Cliente → Oportunidad → Seguimiento → Presupuesto → Pedido → Documento**.

| Odoo | DecaSport ERP | Igual / diferencia | Capturas |
|---|---|---|---|
| Contactos (empresa con persona de contacto) | Clientes → ficha de cliente (nombre, NIF, contacto, email, teléfono, ciudad, país) | Igual en lo básico; un solo contacto por cliente | odoo_contacto.png / app_cliente.png |
| CRM → Flujo con etapas Nueva, Calificada, Propuesta | Oportunidades con filtro por fase | Odoo usa un tablero kanban; nosotros una lista con filtro de fase | odoo_crm.png / app_oportunidades.png |
| Oportunidad: ingreso esperado y fecha de cierre prevista | Ficha de oportunidad: ingreso previsto y cierre previsto | Igual | odoo_oportunidad.png / app_oportunidad.png |
| Botones Ganado / Perdido (con motivo de pérdida) | Ganar / Perder (pide el motivo) | Igual | odoo_perdido.png / app_perder.png |
| Restaurar una oportunidad perdida | Reabrir (vuelve a la misma fase) | Igual | — |
| Las perdidas no salen en el flujo, sí con el filtro "Perdido" | Por defecto solo Abiertas; filtro Perdidas | Igual | — |
| Actividades y registro (llamada, reunión, nota) | Seguimiento de la oportunidad (llamada, reunión, nota) | Odoo programa actividades futuras; nosotros registramos las hechas | odoo_actividades.png / app_seguimiento.png |
| Botón "Nuevo presupuesto" / botón inteligente "Presupuestos" en la oportunidad | Botón Presupuesto en la oportunidad (crea el presupuesto o abre el que ya tiene) | Nosotros limitamos a un presupuesto activo por oportunidad | odoo_boton_presupuesto.png / app_boton_presupuesto.png |
| Ventas → Presupuestos (S00001, S00002…) | Presupuestos con número S00001 | Igual numeración | odoo_presupuestos.png / app_presupuestos.png |
| Presupuesto: fecha de vencimiento | Válido hasta (por defecto, 30 días) | Igual | — |
| Líneas con producto, descripción, cantidad, precio, impuestos y subtotal | Líneas con producto, descripción, cantidad, precio, IVA y subtotal | Igual; los totales los calcula el simulador | odoo_lineas.png / app_lineas.png |
| Confirmar → Pedido de venta con el mismo número | Confirmar → Pedido S00001 (mismo número, ya no editable) | Igual | odoo_pedido.png / app_pedido.png |
| Cancelar (no se borra) | Cancelar (queda como cancelado y consultable) | Igual | — |
| Imprimir → PDF del presupuesto / pedido | Documento → Exportar HTML / Abrir para PDF | Nosotros generamos HTML y el PDF se hace con la impresión del navegador | odoo_pdf.png / app_documento.png |
| CRM → Informes → Flujo (agrupado por etapa) | Informes → informe de oportunidades por etapa con recuento y suma | Añadimos elegir la fecha (creación o cierre previsto) y exportar a HTML | odoo_informe.png / app_informe.png |
| Inventario / Productos | Inventario (solo consulta del catálogo) | En el reto no se dan de alta productos | — |
| Registro (chatter) de cada documento | Pantalla Actividad (registro con `.jar` de Java) | Nuestro registro es global, con fecha y hora, módulo, id, operación y resultado | app_actividad.png |
