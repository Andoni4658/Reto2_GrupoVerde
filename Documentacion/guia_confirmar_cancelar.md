# Guía: confirmar y cancelar presupuestos (`FrmPresupuesto`)

Tu parte es la **última de Ventas**: dos botones en la barra gris de arriba de la ficha del presupuesto, como en Odoo.

- **Confirmar**: el presupuesto pasa a ser un **pedido** con el **mismo número** (S00001 sigue siendo S00001).
- **Cancelar presupuesto / Cancelar pedido**: el documento **no se borra**; se queda guardado con estado *cancelado*.

Con esto se completa la transacción entera del reto: **cliente → oportunidad → presupuesto → pedido confirmado**.

Antes de entregarlo, léete el código y entiéndelo: en la defensa os pueden preguntar a cualquiera.

---

## 0. Antes de empezar

### 0.1 Tener la última versión de `interfaces`

Esta parte va **encima de la ficha del presupuesto** que hizo Perugainza (Pull Request #4). Ese PR tiene que estar **juntado (merge) en `interfaces`** antes de que empieces. Pregúntaselo a Ibon.

1. Necesitas una cuenta de **GitHub**. Pásale tu usuario a **Andoni**, que te añade en el repo (**Settings → Collaborators → Add people**). Acepta la invitación que te llega por correo.
2. **No uses un ZIP**: clona el repo, que así ya trae Git:
   ```powershell
   cd $HOME\source\repos
   ```
   ```powershell
   git clone -b interfaces https://github.com/Andoni4658/Reto2_GrupoVerde.git
   ```
   (Si ya lo tenías clonado: abre la carpeta, cambia a la rama `interfaces` y pulsa **Extraer** en Visual Studio.)
3. Crea tu rama a partir de `interfaces`:
   ```powershell
   cd Reto2_GrupoVerde
   ```
   ```powershell
   git switch -c feature/confirmar-cancelar
   ```
4. Abre `ERP_Escritorio\DecaSportERP\DecaSportERP.slnx` **de esta carpeta**. Abajo a la derecha, en Visual Studio, tiene que poner **`feature/confirmar-cancelar`**.

**Comprobación:** en el Explorador de soluciones tiene que existir **`FrmPresupuesto.vb`** (sin s). Si no está, el PR #4 aún no está juntado: espera.

### 0.2 Arrancar el simulador

En una terminal, dentro de la carpeta `Simulador`:

```powershell
npm.cmd install
```
```powershell
npm.cmd start
```

Tiene que salir `Simulador DecaSport en http://127.0.0.1:3001`. **Deja esa terminal abierta.** Si la cierras, el simulador se para y los datos vuelven a los iniciales.

Pulsa **F5** en Visual Studio y entra con `ane@decasport.es` / `1234`. En **Presupuestos**, haz doble clic en **S00001**: tiene que abrirse la ficha con 2 líneas.

---

## 1. Diseño: dos botones en la barra de arriba

Abre **`FrmPresupuesto`** (sin s) en el diseñador. Arriba hay una barra gris (`PnlCabecera`) que solo tiene el estado a la derecha (*Presupuesto · Borrador*). Los dos botones van **dentro de esa barra, a la izquierda**.

### 1.1 Botón Confirmar

Arrastra un **Button** desde el Cuadro de herramientas y suéltalo **dentro de la barra gris**:

| Propiedad | Valor |
|---|---|
| (Name) | `BtnConfirmar` |
| Text | `Confirmar` |
| BackColor | `113; 75; 103` |
| ForeColor | `White` |
| FlatStyle | `Flat` |
| FlatAppearance → BorderSize | `0` |
| Cursor | `Hand` |
| Location | `15; 9` |
| Size | `130; 32` |

### 1.2 Botón Cancelar documento

Otro **Button**, también **dentro de la barra gris**:

| Propiedad | Valor |
|---|---|
| (Name) | `BtnCancelarDocumento` |
| Text | `Cancelar presupuesto` |
| BackColor | `White` |
| ForeColor | `113; 75; 103` |
| FlatStyle | `Flat` |
| FlatAppearance → BorderSize | `1` |
| FlatAppearance → BorderColor | `113; 75; 103` |
| Cursor | `Hand` |
| Location | `155; 9` |
| Size | `190; 32` |

> Ojo: **no** lo confundas con `BtnCancelar`, el botón blanco de abajo, que solo **cierra la ventana** sin guardar. `BtnCancelarDocumento` **anula** el presupuesto o pedido en el simulador.

### 1.3 Comprobar

1. **Document Outline** (Ctrl+Alt+T): `BtnConfirmar`, `BtnCancelarDocumento` y `LblEstado` tienen que estar **dentro de `PnlCabecera`**. Si alguno sale fuera, arrástralo encima de `PnlCabecera`.
2. **Ctrl+S**.

Width y Height no existen sueltas en Propiedades: están dentro de **Size** (`ancho; alto`).

---

## 2. Código

Pulsa **F7** para abrir `FrmPresupuesto.vb`. Son **5 cambios**. Busca cada trozo con **Ctrl+F**.

### Cambio 1: una variable nueva

Busca:

```vb
    Private guardando As Boolean
```

y **debajo** añade:

```vb
    Private cambiado As Boolean = False   ' True si se confirma o cancela: al cerrar, el listado se recarga
```

### Cambio 2: ocultar los botones en un presupuesto nuevo

En `FrmPresupuesto_Load`, busca esta línea (está dentro de `If idDocumento = 0 Then`):

```vb
                LblFecha.Text = Date.Now.ToString("dd/MM/yyyy")
```

y **debajo** añade:

```vb
                BtnConfirmar.Visible = False      ' aún no está guardado: no se puede confirmar ni cancelar
                BtnCancelarDocumento.Visible = False
```

### Cambio 3: decidir qué botones se ven según el estado

Busca dentro de `MostrarEstado`:

```vb
        editable = (d.Estado = "borrador")
```

y **debajo** añade:

```vb

        ' Confirmar: solo un presupuesto en borrador. Cancelar: todo lo que no esté ya cancelado.
        BtnConfirmar.Visible = (d.Estado = "borrador")
        BtnCancelarDocumento.Visible = (d.Estado <> "cancelado")
        BtnCancelarDocumento.Text = If(d.Tipo = "pedido", "Cancelar pedido", "Cancelar presupuesto")
        Text = If(d.Tipo = "pedido", "Pedido ", "Presupuesto ") & d.Id.ToString("'S'00000")
```

### Cambio 4: desactivar los botones mientras se espera al simulador

Busca dentro de `ActualizarControles`:

```vb
        BtnCancelar.Enabled = Not guardando
```

y **debajo** añade:

```vb
        BtnConfirmar.Enabled = Not guardando
        BtnCancelarDocumento.Enabled = Not guardando
```

### Cambio 5: lo que hacen los botones

Ve al **final del archivo**. **Justo antes** de la última línea (`End Class`), pega:

```vb
    ' ---------------------------------------------------------
    ' Confirmar y cancelar (como en Odoo)
    ' ---------------------------------------------------------

    ' Confirmar: el presupuesto pasa a ser un pedido con el MISMO número
    Private Async Sub BtnConfirmar_Click(sender As Object, e As EventArgs) Handles BtnConfirmar.Click
        Dim respuesta = MessageBox.Show(
            "¿Confirmar el presupuesto? Pasará a ser un pedido y ya no se podrá modificar.",
            "Confirmar presupuesto", MessageBoxButtons.YesNo, MessageBoxIcon.Question)
        If respuesta <> DialogResult.Yes Then Return
        Await CambiarEstado("confirmar", "PEDIDO_CONFIRMADO")
    End Sub

    ' Cancelar: el documento NO se borra, se queda guardado como cancelado
    Private Async Sub BtnCancelarDocumento_Click(sender As Object, e As EventArgs) Handles BtnCancelarDocumento.Click
        Dim respuesta = MessageBox.Show(
            "¿Cancelar este documento? No se borra: quedará guardado como cancelado.",
            "Cancelar documento", MessageBoxButtons.YesNo, MessageBoxIcon.Warning)
        If respuesta <> DialogResult.Yes Then Return
        Await CambiarEstado("cancelar", "DOCUMENTO_CANCELADO")
    End Sub

    ' Envía la operación al simulador y muestra cómo queda el documento
    Private Async Function CambiarEstado(operacion As String, accionLog As String) As Task
        LblError.Text = ""
        guardando = True
        ActualizarControles()
        Try
            Dim d = Await Api.EnviarAsync(Of Documento)(
                "api/documentos/" & idDocumento & "/" & operacion, New Object())
            MostrarEstado(d)
            cambiado = True
            Registro.Anotar(accionLog, d.Id.ToString("'S'00000") & ": " & d.Total.ToString("C2", CulturaEuros))
        Catch ex As ErrorApi
            MostrarError(ex.Message, Nothing)     ' p. ej. 409: ya estaba confirmado o cancelado
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        Finally
            guardando = False
            ActualizarControles()
        End Try
    End Function

    ' Si se ha confirmado o cancelado, al cerrar con Cancelar o Esc el listado también se recarga
    Private Sub FrmPresupuesto_FormClosing(sender As Object, e As FormClosingEventArgs) Handles MyBase.FormClosing
        If cambiado Then DialogResult = DialogResult.OK
    End Sub

```

Guarda todo (**Ctrl+Mayús+S**) y compila (**Ctrl+Mayús+B**): **0 errores**.

---

## 3. Pruebas

Con el simulador **recién arrancado** (si estaba abierto: Ctrl+C y otra vez `npm.cmd start`), entra en la app → **Presupuestos**:

| # | Qué haces | Qué tiene que pasar |
|---|---|---|
| 1 | **Nuevo** | Arriba **no** salen Confirmar ni Cancelar presupuesto (aún no está guardado) |
| 2 | Cierra con **Esc**. Doble clic en **S00001** | Arriba salen **Confirmar** y **Cancelar presupuesto**; a la derecha *Presupuesto · Borrador* |
| 3 | **Confirmar** → en la pregunta pulsa **No** | No pasa nada |
| 4 | **Confirmar** → **Sí** | A la derecha pone *Pedido · Confirmado*; el título de la ventana es **Pedido S00001**; Confirmar desaparece; el botón pasa a **Cancelar pedido**; los campos y líneas quedan bloqueados |
| 5 | Cierra la ficha (**Esc**) | En la lista, S00001 sale como **pedido / confirmado** (mismo número) |
| 6 | Filtro de tipo → **Pedidos** | Sale S00001 |
| 7 | Crea un presupuesto nuevo (cliente, una línea, **Guardar**) → sale **S00002** | — |
| 8 | Doble clic en **S00002** → **Cancelar presupuesto** → **Sí** | *Presupuesto · Cancelado*; desaparecen los dos botones; todo bloqueado |
| 9 | Cierra → filtro de estado → **Cancelado** | **S00002 sigue ahí**: no se ha borrado |
| 10 | Para el simulador (Ctrl+C) → abre una ficha que ya estuviera abierta y pulsa Confirmar o Cancelar | *"No se puede conectar con el servidor…"* y la app no se cierra |

La prueba 4 y la 9 son las que demuestran las **reglas de Odoo** del enunciado: confirmar no cambia el número, y cancelar no borra.

---

## 4. Para la defensa: qué tienes que saber explicar

- **Confirmar no crea un documento nuevo**: el simulador solo cambia `tipo` (presupuesto → pedido) y `estado` (borrador → confirmado). Por eso el número sigue siendo el mismo, igual que en Odoo.
- **Cancelar no borra**: cambia `estado` a `cancelado`. En el contrato no hay ninguna ruta DELETE.
- **`MostrarEstado`**: según el estado decide qué botones se ven y si la ficha se puede editar. Así el usuario no puede provocar el **409** del simulador (por ejemplo, confirmar dos veces).
- **`MessageBox.Show(... YesNo ...)`**: pide confirmación antes de una operación que no se puede deshacer.
- **`New Object()`**: confirmar y cancelar no necesitan datos, pero hay que enviar un cuerpo JSON vacío `{}`.
- **`cambiado` y `FormClosing`**: después de confirmar, la ficha sigue abierta (como en Odoo). Al cerrarla, el listado tiene que enterarse de que algo ha cambiado para volver a consultar al simulador.
- **`Registro.Anotar("PEDIDO_CONFIRMADO", ...)`**: el enunciado exige que quede registrado, como mínimo, **crear oportunidad, crear presupuesto y confirmar pedido**.

---

## 5. Entregar con un Pull Request

1. Visual Studio → **Ver → Cambios de Git**.
2. Mensaje: `feat: confirmar presupuesto a pedido y cancelar documentos`
3. **Confirmar todo** → **Insertar** (↑). Como la rama es nueva, te pedirá **publicarla**: di que sí.
4. En **github.com** → repo → aviso amarillo **Compare & pull request** (o pestaña **Pull requests → New pull request**).
5. Arriba comprueba: **base: `interfaces`** ← **compare: `feature/confirmar-cancelar`**. ⚠️ **No** `main`.
6. Título: `Confirmar presupuesto a pedido y cancelar documentos`. En la descripción pon qué pruebas has pasado.
7. **Create pull request**.

Si Ibon te pide cambios, hazlos en la misma rama y vuelve a **Confirmar → Insertar**: el Pull Request se actualiza solo.
