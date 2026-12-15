# Casos de prueba — DecaSport ERP (Reto 2)

Datos de partida: simulador recién arrancado (`npm start`), usuario `ane@decasport.es` / `1234`.
Las capturas están en `capturas/CPxx.png`.

| Nº | Qué se prueba | Pasos | Resultado esperado | Obtenido | Captura |
|---|---|---|---|---|---|
| CP01 | Inicio de sesión correcto | Email `ane@decasport.es`, contraseña `1234`, Entrar | Se abre la ventana principal con "Ane Lagos" arriba a la derecha | | CP01.png |
| CP02 | Inicio de sesión incorrecto | Contraseña `9999`, Entrar | Mensaje en rojo "Email o contraseña incorrectos"; se borra la contraseña y no entra | | CP02.png |
| CP03 | NIF duplicado al crear cliente | Clientes → Nuevo → Nombre "Prueba", NIF `G20000001` → Guardar | Mensaje "Ya existe un cliente con ese NIF" y el foco en el NIF; no se guarda | | CP03.png |
| CP04 | Crear cliente con persona de contacto | Clientes → Nuevo → Nombre "Club Atlético Hondarribia", NIF `G20000099`, contacto "Ane Arrieta" → Guardar | Aparece en la lista con su persona de contacto | | CP04.png |
| CP05 | Oportunidad sin título | Oportunidades → Nuevo → elige cliente, título vacío → Guardar | Mensaje "El título es obligatorio." y foco en el título | | CP05.png |
| CP06 | Crear oportunidad con cierre previsto | Oportunidades → Nuevo → Club Atlético Hondarribia, "Equipación de cantera", fase nueva, 900 €, cierre 15/02/2027 → Guardar | Sale en la lista con fase nueva, 900,00 € y cierre 15/02/2027 | | CP06.png |
| CP07 | Seguimiento y cambio de fase | Abre "Equipación de cantera" → añade una actuación tipo llamada "Primera llamada" → cambia fase a calificada → Guardar | La actuación sale en la tabla de seguimiento y la fase pasa a calificada | | CP07.png |
| CP08 | Perder y recuperar | Abre "Material para clases dirigidas" → Perder → motivo "Precio alto" → filtro Perdidas → ábrela → Reabrir | Desaparece de Abiertas, sale en Perdidas con el motivo; al reabrir vuelve a Abiertas en la misma fase | | CP08.png |
| CP09 | Presupuesto desde la oportunidad | Abre "Material para clases dirigidas" → botón Presupuesto | Se abre un presupuesto nuevo con cliente Gimnasio Anoeta y la oportunidad ya elegidos | | CP09.png |
| CP10 | Un presupuesto por oportunidad | Presupuestos → Nuevo → cliente Club Deportivo Urumea, oportunidad "Equipaciones temporada 2027", una línea → Guardar | Error "Esta oportunidad ya tiene el presupuesto S00001" en la oportunidad; no se crea | | CP10.png |
| CP11 | Líneas y totales | Presupuesto nuevo de Gimnasio Anoeta → 10 × Medias deportivas (6,95 €, 21 %) → Añadir | Subtotal 69,50 €; base 69,50 €, IVA 14,60 €, total 84,10 € | | CP11.png |
| CP12 | Confirmar presupuesto → pedido | Abre S00001 → Confirmar → Sí | Pasa a "Pedido S00001", estado confirmado, mismo número; ya no se puede editar ni volver a confirmar | | CP12.png |
| CP13 | Cancelar documento | Abre el presupuesto de CP11 → Cancelar presupuesto → Sí | Estado cancelado; sigue saliendo en la lista (filtro Cancelado) y no se puede editar | | CP13.png |
| CP14 | Informe de oportunidades | Informes → Situación Todas → Generar | Grupos Nueva, Calificada y Propuesta con recuento, suma y total; criterios con la fecha usada para filtrar | | CP14.png |
| CP15 | Informe por fecha de cierre | Filtrar por fecha prevista de cierre, 01/01/2027–31/01/2027 → Generar | Solo "Material para clases dirigidas"; criterios: "fecha prevista de cierre" | | CP15.png |
| CP16 | Fechas del informe al revés | Desde 31/01/2027, Hasta 01/01/2027 → Generar | Mensaje "«Desde» no puede ser posterior a «Hasta»"; no se genera | | CP16.png |
| CP17 | Documento comercial en PDF | S00001 → Documento → Abrir para PDF → Ctrl+P → Guardar como PDF | PDF con emisor, cliente, número, fecha, estado, líneas, base, IVA y total (y validez si es presupuesto) | | CP17.png |
| CP18 | Búsqueda y limpiar filtros | Oportunidades → escribe "gimn" → Limpiar filtros | Solo sale la de Gimnasio Anoeta; al limpiar vuelve la lista inicial y los filtros a su primera opción | | CP18.png |
| CP19 | Registro de actividad | Tras CP06, CP10 y CP12 → menú Actividad | Salen CREAR_OPORTUNIDAD OK, CREAR_PRESUPUESTO ERROR 409 (en rojo) y PEDIDO_CONFIRMADO OK con fecha y hora, módulo e id | | CP19.png |
| CP20 | Sin conexión con el simulador | Para el simulador (Ctrl+C) → abre Clientes o pulsa Guardar en una ficha | Mensaje "No se puede conectar con el servidor…"; la aplicación no se cierra | | CP20.png |
