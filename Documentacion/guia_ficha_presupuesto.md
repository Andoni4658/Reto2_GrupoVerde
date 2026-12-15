# Guía: ficha del presupuesto (`FrmPresupuesto`)

Tu parte es **la ficha del presupuesto**: la ventana donde se elige el cliente, se añaden líneas de productos (cantidad, precio, IVA) y se ven los totales. Es como un presupuesto de Odoo (Ventas → Presupuestos → Nuevo).

Ya está hecho: el login, Clientes, Oportunidades, y el **listado** de presupuestos (`FrmPresupuestos`, con s). Tú haces la **ficha** (`FrmPresupuesto`, sin s) y la conectas al listado.

> Ojo con los nombres: **`FrmPresupuestos`** (con s) es la **lista**; **`FrmPresupuesto`** (sin s) es la **ficha**.

Antes de entregarlo, léete el código y entiéndelo: en la defensa os pueden preguntar a cualquiera.

---

## 0. Antes de empezar

### 0.1 Arrancar el simulador

La app no tiene base de datos: pide los datos por HTTP a un simulador que guarda todo en memoria. Hace falta **Node.js**.

En una terminal, dentro de la carpeta `Simulador`:

```powershell
npm.cmd install
```
```powershell
npm.cmd start
```

Tiene que salir `Simulador DecaSport en http://127.0.0.1:3001`. **Deja esa terminal abierta** todo el rato. Si la cierras, el simulador se para y los datos vuelven a los iniciales.

### 0.2 Abrir la app

Abre `ERP_Escritorio\DecaSportERP\DecaSportERP.slnx` con Visual Studio y pulsa **F5**. Usuario `ane@decasport.es`, contraseña `1234`. Comprueba que el menú **Presupuestos** abre el listado con un presupuesto **S00001**.

### 0.3 Arreglar `Modelos.vb` (obligatorio)

En `Modelos.vb`, las clases `LineaDocumento` y `Documento` quedaron por error **dentro** de la clase `ErrorApi`. Hay que sacarlas.

1. Abre `Modelos.vb` y busca la clase `ErrorApi`. Ahora termina así:
   ```vb
       Public Sub New(codigo As Integer, campo As String, mensaje As String)
           MyBase.New(mensaje)
           Me.Codigo = codigo
           Me.Campo = campo
       End Sub
       Public Class LineaDocumento
       ...
       End Class      ' <- fin de Documento
   End Class          ' <- fin de ErrorApi (al final del archivo)
   ```
2. **Corta** la **última** línea del archivo (`End Class`) y **pégala justo debajo del `End Sub`** de `ErrorApi`. Tiene que quedar así:
   ```vb
       Public Sub New(codigo As Integer, campo As String, mensaje As String)
           MyBase.New(mensaje)
           Me.Codigo = codigo
           Me.Campo = campo
       End Sub
   End Class

   Public Class LineaDocumento
       ...
   ```
3. En `FrmPresupuestos.vb`, **borra** la segunda línea: `Imports DecaSportERP.ErrorApi`.
4. Compila con **Ctrl+Mayús+B**: tiene que salir **0 errores**.

---

## 1. Diseño de `FrmPresupuesto`

**Explorador de soluciones** → clic derecho en el proyecto → **Agregar** → **Formulario (Windows Forms)** → `FrmPresupuesto.vb`.

Así quedará:
```
┌───────────────────────────────────────────────────────────┐
│ [barra gris: luego irán Confirmar / Cancelar] Presupuesto · Borrador │
│ Cliente *            Oportunidad            Fecha         │
│ [▼ Club...    ]      [▼ (Ninguna)   ]       09/12/2026    │
│ Líneas                                                    │
│ Producto      Cantidad  Precio   IVA %                    │
│ [▼ Camiseta]  [ 20 ]    [19,95]  [▼21] [Añadir] [Quitar]  │
│ ┌───────────────────────────────────────────────────────┐ │
│ │ Producto   Cantidad  Precio  IVA %  Subtotal          │ │
│ └───────────────────────────────────────────────────────┘ │
│ (errores en rojo)          Base imponible:     523,50 €   │
│                            IVA:                109,94 €   │
│ [Guardar] [Cancelar]       Total:              633,44 €   │
└───────────────────────────────────────────────────────────┘
```

Propiedades que se repiten:
- **Botón morado**: BackColor `113; 75; 103` · ForeColor `White` · FlatStyle `Flat` · FlatAppearance → BorderSize `0` · Cursor `Hand`
- **Botón blanco**: BackColor `White` · ForeColor `113; 75; 103` · FlatStyle `Flat` · FlatAppearance → BorderSize `1` · FlatAppearance → BorderColor `113; 75; 103` · Cursor `Hand`
- **Width y Height** no existen sueltas: están dentro de **Size** (`ancho; alto`).
- A los **Label** de texto fijo no hace falta cambiarles el (Name).

### 1.1 El formulario

| Propiedad | Valor |
|---|---|
| Text | `Presupuesto` |
| Size | `918; 640` |
| FormBorderStyle | `FixedDialog` |
| StartPosition | `CenterParent` |
| MaximizeBox | `False` |
| MinimizeBox | `False` |
| BackColor | `White` |
| Font | `Segoe UI; 10pt` |

### 1.2 Barra de arriba

**Panel**:

| Propiedad | Valor |
|---|---|
| (Name) | `PnlCabecera` |
| Dock | `Top` |
| Size | `900; 50` |
| BackColor | `WhiteSmoke` |

**Label** (**dentro** de PnlCabecera):

| Propiedad | Valor |
|---|---|
| (Name) | `LblEstado` |
| Text | `Presupuesto · Borrador` |
| Font | `Segoe UI; 10pt; style=Bold` |
| ForeColor | `113; 75; 103` |
| AutoSize | `False` |
| TextAlign | `MiddleRight` |
| Anchor | `Top, Right` |
| Location | `600; 14` |
| Size | `280; 25` |

### 1.3 Datos de arriba (fuera del panel)

| Control | (Name) | Text | Location | Size | Otras |
|---|---|---|---|---|---|
| Label | — | `Cliente *` | `20; 70` | — | — |
| ComboBox | `CboCliente` | — | `20; 92` | `300; 31` | DropDownStyle `DropDownList` |
| Label | — | `Oportunidad` | `340; 70` | — | — |
| ComboBox | `CboOportunidad` | — | `340; 92` | `300; 31` | DropDownStyle `DropDownList` |
| Label | — | `Fecha` | `660; 70` | — | — |
| Label | `LblFecha` | `-` | `660; 96` | — | — |

### 1.4 Zona para añadir líneas

| Control | (Name) | Text | Location | Size | Otras |
|---|---|---|---|---|---|
| Label | — | `Líneas` | `20; 140` | — | Font `Segoe UI; 11pt; style=Bold` · ForeColor `113; 75; 103` |
| Label | — | `Producto` | `20; 170` | — | — |
| ComboBox | `CboProducto` | — | `20; 192` | `280; 31` | DropDownStyle `DropDownList` |
| Label | — | `Cantidad` | `310; 170` | — | — |
| NumericUpDown | `NumCantidad` | — | `310; 192` | `90; 30` | Minimum `1` · Maximum `100000` |
| Label | — | `Precio (€)` | `410; 170` | — | — |
| NumericUpDown | `NumPrecio` | — | `410; 192` | `110; 30` | DecimalPlaces `2` · Maximum `100000` |
| Label | — | `IVA %` | `530; 170` | — | — |
| ComboBox | `CboIva` | — | `530; 192` | `80; 31` | DropDownStyle `DropDownList` |
| Button (morado) | `BtnAnadirLinea` | `Añadir línea` | `620; 190` | `140; 34` | — |
| Button (blanco) | `BtnQuitarLinea` | `Quitar línea` | `770; 190` | `110; 34` | — |

### 1.5 Tabla de líneas

**DataGridView**:

| Propiedad | Valor |
|---|---|
| (Name) | `DgvLineas` |
| Location | `20; 240` |
| Size | `860; 200` |
| AllowUserToAddRows | `False` |
| AllowUserToDeleteRows | `False` |
| ReadOnly | `True` |
| SelectionMode | `FullRowSelect` |
| AutoSizeColumnsMode | `Fill` |
| BackgroundColor | `White` |
| RowHeadersVisible | `False` |

### 1.6 Totales, errores y botones

| Control | (Name) | Text | Location | Size | Otras |
|---|---|---|---|---|---|
| Label | `LblBase` | `Base imponible: 0,00 €` | `580; 450` | `300; 25` | AutoSize `False` · TextAlign `MiddleRight` |
| Label | `LblIva` | `IVA: 0,00 €` | `580; 475` | `300; 25` | AutoSize `False` · TextAlign `MiddleRight` |
| Label | `LblTotal` | `Total: 0,00 €` | `580; 502` | `300; 30` | AutoSize `False` · TextAlign `MiddleRight` · Font `Segoe UI; 12pt; style=Bold` · ForeColor `113; 75; 103` |
| Label | `LblError` | (vacío) | `20; 450` | `500; 40` | AutoSize `False` · ForeColor `Red` |
| Button (morado) | `BtnGuardar` | `Guardar` | `20; 540` | `145; 35` | — |
| Button (blanco) | `BtnCancelar` | `Cancelar` | `175; 540` | `145; 35` | DialogResult `Cancel` |

### 1.7 Para terminar el diseño

1. Selecciona el formulario: **AcceptButton** `BtnGuardar` · **CancelButton** `BtnCancelar` (Enter guarda, Esc cierra).
2. **Ver → Orden de tabulación**: haz clic en este orden: CboCliente, CboOportunidad, CboProducto, NumCantidad, NumPrecio, CboIva, BtnAnadirLinea, BtnQuitarLinea, DgvLineas, BtnGuardar, BtnCancelar. Pulsa **Esc** para salir.
3. **Document Outline** (Ctrl+Alt+T): solo `LblEstado` va dentro de `PnlCabecera`; todo lo demás cuelga directamente de `FrmPresupuesto`. Si algo está mal colocado, arrástralo ahí.
4. **Ctrl+S**.

---

## 2. Código de `FrmPresupuesto`

Con el formulario abierto, pulsa **F7**, **borra todo** y pega:

```vb
Imports System.ComponentModel
Imports System.Net.Http

Public Class FrmPresupuesto

    Private ReadOnly idDocumento As Integer                       ' 0 = presupuesto nuevo
    Private ReadOnly lineas As New BindingList(Of LineaDocumento)  ' las líneas que se ven en la tabla
    Private oportunidades As New List(Of Oportunidad)              ' todas, para filtrarlas por cliente
    Private listo As Boolean = False                               ' evita eventos mientras se carga

    Public Sub New(Optional id As Integer = 0)
        InitializeComponent()
        idDocumento = id
    End Sub

    Private Async Sub FrmPresupuesto_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblError.Text = ""
        CboIva.Items.AddRange({"21", "10", "4", "0"})
        CboIva.SelectedIndex = 0

        ' La tabla muestra la lista de líneas: al añadir o quitar, se actualiza sola
        DgvLineas.DataSource = lineas
        DgvLineas.Columns("ProductoId").Visible = False
        DgvLineas.Columns("ProductoNombre").HeaderText = "Producto"
        DgvLineas.Columns("PrecioUnitario").HeaderText = "Precio"
        DgvLineas.Columns("PrecioUnitario").DefaultCellStyle.Format = "C2"
        DgvLineas.Columns("Iva").HeaderText = "IVA %"
        DgvLineas.Columns("Subtotal").DefaultCellStyle.Format = "C2"

        Try
            ' 1. Datos para los desplegables
            CboCliente.DataSource = Await Api.LeerAsync(Of List(Of Cliente))("api/clientes")
            CboCliente.DisplayMember = "Nombre"
            CboCliente.ValueMember = "Id"
            CboCliente.SelectedIndex = -1

            CboProducto.DataSource = Await Api.LeerAsync(Of List(Of Producto))("api/productos")
            CboProducto.DisplayMember = "Nombre"
            CboProducto.ValueMember = "Id"

            oportunidades = Await Api.LeerAsync(Of List(Of Oportunidad))("api/oportunidades?estado=todas")

            If idDocumento = 0 Then
                ' 2a. Presupuesto nuevo
                Text = "Nuevo presupuesto"
                LblEstado.Text = "Presupuesto · Borrador"
                LblFecha.Text = Date.Now.ToString("dd/MM/yyyy")
                CargarOportunidadesDelCliente()
            Else
                ' 2b. Presupuesto o pedido existente: pedirlo al simulador y rellenar la ficha
                Dim d = Await Api.LeerAsync(Of Documento)("api/documentos/" & idDocumento)
                Text = If(d.Tipo = "pedido", "Pedido ", "Presupuesto ") & d.Id.ToString("'S'00000")
                CboCliente.SelectedValue = d.ClienteId
                CargarOportunidadesDelCliente()
                CboOportunidad.SelectedValue = If(d.OportunidadId, 0)
                LblFecha.Text = d.Fecha.ToString("dd/MM/yyyy")
                For Each l In d.Lineas
                    lineas.Add(l)
                Next
                MostrarEstado(d)
            End If

            ActualizarTotales()
            listo = True

        Catch ex As ErrorApi
            MessageBox.Show(ex.Message, "Presupuesto", MessageBoxButtons.OK, MessageBoxIcon.Warning)
            DialogResult = DialogResult.Cancel
        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        End Try
    End Sub

    ' Rellena el desplegable de oportunidades con las del cliente elegido (y "(Ninguna)")
    Private Sub CargarOportunidadesDelCliente()
        Dim lista As New List(Of Oportunidad)
        lista.Add(New Oportunidad With {.Id = 0, .Titulo = "(Ninguna)"})
        If CboCliente.SelectedValue IsNot Nothing Then
            Dim idCliente As Integer = CInt(CboCliente.SelectedValue)
            lista.AddRange(oportunidades.Where(Function(o) o.ClienteId = idCliente))
        End If
        CboOportunidad.DataSource = lista
        CboOportunidad.DisplayMember = "Titulo"
        CboOportunidad.ValueMember = "Id"
    End Sub

    Private Sub CboCliente_SelectedIndexChanged(sender As Object, e As EventArgs) Handles CboCliente.SelectedIndexChanged
        If listo Then CargarOportunidadesDelCliente()
    End Sub

    ' Al elegir un producto, se propone su precio de venta del catálogo
    Private Sub CboProducto_SelectedIndexChanged(sender As Object, e As EventArgs) Handles CboProducto.SelectedIndexChanged
        Dim p = TryCast(CboProducto.SelectedItem, Producto)
        If p IsNot Nothing Then NumPrecio.Value = p.PrecioVenta
    End Sub

    ' ---------------------------------------------------------
    ' Líneas
    ' ---------------------------------------------------------
    Private Sub BtnAnadirLinea_Click(sender As Object, e As EventArgs) Handles BtnAnadirLinea.Click
        LblError.Text = ""
        Dim p = TryCast(CboProducto.SelectedItem, Producto)
        If p Is Nothing Then
            MostrarError("Elige un producto.", CboProducto) : Return
        End If

        lineas.Add(New LineaDocumento With {
            .ProductoId = p.Id,
            .ProductoNombre = p.Nombre,
            .Cantidad = NumCantidad.Value,
            .PrecioUnitario = NumPrecio.Value,
            .Iva = CInt(CboIva.Text),
            .Subtotal = Math.Round(NumCantidad.Value * NumPrecio.Value, 2)})

        ActualizarTotales()
        NumCantidad.Value = 1
        CboProducto.Focus()
    End Sub

    Private Sub BtnQuitarLinea_Click(sender As Object, e As EventArgs) Handles BtnQuitarLinea.Click
        LblError.Text = ""
        If DgvLineas.CurrentRow Is Nothing Then
            MostrarError("Selecciona la línea que quieres quitar.", DgvLineas) : Return
        End If
        lineas.RemoveAt(DgvLineas.CurrentRow.Index)
        ActualizarTotales()
    End Sub

    ' Mismo cálculo que el simulador: base = suma de subtotales; IVA = subtotal x IVA / 100
    Private Sub ActualizarTotales()
        Dim base As Decimal = lineas.Sum(Function(l) l.Subtotal)
        Dim iva As Decimal = Math.Round(lineas.Sum(Function(l) l.Subtotal * l.Iva / 100D), 2)
        LblBase.Text = "Base imponible: " & base.ToString("C2")
        LblIva.Text = "IVA: " & iva.ToString("C2")
        LblTotal.Text = "Total: " & (base + iva).ToString("C2")
    End Sub

    ' Solo se puede editar un presupuesto en borrador (si no, el simulador responde 409)
    Private Sub MostrarEstado(d As Documento)
        Dim estado As String = d.Estado.Substring(0, 1).ToUpper() & d.Estado.Substring(1)
        LblEstado.Text = If(d.Tipo = "pedido", "Pedido", "Presupuesto") & " · " & estado

        Dim editable As Boolean = (d.Estado = "borrador")
        CboCliente.Enabled = editable
        CboOportunidad.Enabled = editable
        CboProducto.Enabled = editable
        NumCantidad.Enabled = editable
        NumPrecio.Enabled = editable
        CboIva.Enabled = editable
        BtnAnadirLinea.Enabled = editable
        BtnQuitarLinea.Enabled = editable
        BtnGuardar.Enabled = editable
    End Sub

    ' ---------------------------------------------------------
    ' Guardar: POST si es nuevo, PUT si es edición
    ' ---------------------------------------------------------
    Private Async Sub BtnGuardar_Click(sender As Object, e As EventArgs) Handles BtnGuardar.Click
        LblError.Text = ""

        ' 1. Validar en la app
        If CboCliente.SelectedIndex < 0 Then
            MostrarError("Elige un cliente.", CboCliente) : Return
        End If
        If lineas.Count = 0 Then
            MostrarError("Añade al menos una línea.", CboProducto) : Return
        End If

        ' 2. Preparar los datos como dice el contrato (la oportunidad es opcional)
        Dim idOportunidad As Integer? = Nothing
        If CboOportunidad.SelectedValue IsNot Nothing AndAlso CInt(CboOportunidad.SelectedValue) > 0 Then
            idOportunidad = CInt(CboOportunidad.SelectedValue)
        End If

        Dim datos = New With {
            .ClienteId = CInt(CboCliente.SelectedValue),
            .OportunidadId = idOportunidad,
            .UsuarioId = Api.UsuarioId,
            .Lineas = lineas.Select(Function(l) New With {
                .ProductoId = l.ProductoId,
                .Cantidad = l.Cantidad,
                .PrecioUnitario = l.PrecioUnitario,
                .Iva = l.Iva}).ToList()}

        ' 3. Enviar al simulador
        BtnGuardar.Enabled = False
        Try
            If idDocumento = 0 Then
                Dim nuevo = Await Api.EnviarAsync(Of Documento)("api/documentos", datos)
                Registro.Anotar("PRESUPUESTO_ALTA", nuevo.Id.ToString("'S'00000") & ": " & nuevo.Total.ToString("C2"))
            Else
                Dim editado = Await Api.ModificarAsync(Of Documento)("api/documentos/" & idDocumento, datos)
                Registro.Anotar("PRESUPUESTO_EDITAR", editado.Id.ToString("'S'00000") & ": " & editado.Total.ToString("C2"))
            End If
            DialogResult = DialogResult.OK   ' cierra la ficha; el listado se recarga

        Catch ex As ErrorApi
            MostrarError(ex.Message, ControlDelCampo(ex.Campo))
            BtnGuardar.Enabled = True
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
            BtnGuardar.Enabled = True
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
            BtnGuardar.Enabled = True
        End Try
    End Sub

    ' Traduce el "campo" del error del simulador al control de la ficha
    Private Function ControlDelCampo(campo As String) As Control
        Select Case campo
            Case "cliente_id" : Return CboCliente
            Case "oportunidad_id" : Return CboOportunidad
            Case "lineas" : Return CboProducto
            Case Else : Return Nothing
        End Select
    End Function

    Private Sub MostrarError(mensaje As String, campo As Control)
        LblError.Text = mensaje
        If campo IsNot Nothing Then campo.Focus()
    End Sub

End Class
```

**Ctrl+S**.

---

## 3. Conectar la ficha al listado

Abre `FrmPresupuestos.vb` (**con s**). Busca este bloque, que está vacío y no sirve para nada, y **bórralo**:

```vb
    Private Sub LblTitulo_Click(sender As Object, e As EventArgs) Handles LblTitulo.Click

    End Sub
```

En su lugar, justo **antes** de la última línea (`End Class`), pega:

```vb
    ' Nuevo: ficha vacía. Si se guarda, se vuelve a consultar al simulador.
    Private Async Sub BtnNuevo_Click(sender As Object, e As EventArgs) Handles BtnNuevo.Click
        Using ficha As New FrmPresupuesto()
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarDocumentos()
        End Using
    End Sub

    ' Doble clic en una fila: abre la ficha de ese presupuesto o pedido
    Private Async Sub DgvPresupuestos_CellDoubleClick(sender As Object, e As DataGridViewCellEventArgs) _
        Handles DgvPresupuestos.CellDoubleClick
        If e.RowIndex < 0 Then Return
        Dim d = CType(DgvPresupuestos.Rows(e.RowIndex).DataBoundItem, Documento)
        Using ficha As New FrmPresupuesto(d.Id)
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarDocumentos()
        End Using
    End Sub
```

Guarda todo (**Ctrl+Mayús+S**) y compila (**Ctrl+Mayús+B**): **0 errores**.

---

## 4. Pruebas

Con el simulador **recién arrancado**, entra en la app → **Presupuestos**:

| # | Qué haces | Qué tiene que pasar |
|---|---|---|
| 1 | Doble clic en **S00001** | Se abre con *Club Deportivo Urumea*, oportunidad *Equipaciones temporada 2027* y 2 líneas (camisetas y balones). Total unos **633 €** |
| 2 | Cierra con **Esc**. Pulsa **Nuevo** → **Guardar** sin rellenar nada | En rojo: *"Elige un cliente."* |
| 3 | Elige el cliente **Gimnasio Anoeta** | En Oportunidad salen *(Ninguna)* y *Material para clases dirigidas* |
| 4 | Pulsa **Guardar** sin líneas | En rojo: *"Añade al menos una línea."* |
| 5 | Producto **Medias deportivas** | El precio se pone solo a **6,95** |
| 6 | Cantidad `30`, IVA `21` → **Añadir línea** | Sale la línea con subtotal **208,50 €** y se actualizan los totales |
| 7 | Añade **Chándal de club**, cantidad `10` | Base imponible **698,50 €** y total de unos **845 €** |
| 8 | Selecciona una línea → **Quitar línea** | Desaparece y los totales cambian |
| 9 | Vuelve a dejar 2 líneas → **Guardar** | Se cierra y en la lista sale **S00002** |
| 10 | Doble clic en **S00002** → cambia algo → **Guardar** | En la lista se ve el total nuevo |
| 11 | Para el simulador (Ctrl+C) → abre una ficha → **Guardar** | *"No se puede conectar con el servidor…"* y la app no se cierra |

---

## 5. Para la defensa: qué tienes que saber explicar

- **`BindingList(Of LineaDocumento)`**: es una lista que avisa a la tabla cuando cambia. Por eso, al hacer `lineas.Add(...)` o `lineas.RemoveAt(...)`, la tabla se actualiza sola.
- **`DisplayMember` / `ValueMember`**: el desplegable **muestra** el nombre, pero **guarda** el `Id`, que es lo que se envía al simulador.
- **`listo`**: al rellenar los desplegables en el `Load` se disparan sus eventos. Con `listo = False` se ignoran hasta que termina de cargar.
- **`Integer?`**: un entero que puede estar vacío (`Nothing`). La oportunidad es opcional, así que, si se elige *(Ninguna)*, se envía `null`.
- **`lineas.Select(Function(l) New With {...})`**: convierte cada línea al formato del contrato: solo `producto_id`, `cantidad`, `precio_unitario` e `iva`. El simulador calcula los subtotales y los totales.
- **`MostrarEstado`**: si el documento ya no está en **borrador** (confirmado o cancelado), la ficha queda de solo lectura. Así el usuario no puede provocar el 409 del simulador.
- **Totales**: la app los calcula para enseñarlos mientras se escribe, pero **los que valen son los del simulador**, que vuelve a calcularlos al guardar.

---

## 6. Entregar con un Pull Request

Trabajas en **tu propia rama** y, al terminar, pides que se junte con `interfaces` mediante un **Pull Request**. Ibon lo revisa y lo junta.

### 6.1 Antes de empezar (una sola vez)

1. Necesitas una cuenta de **GitHub**. Pásale tu usuario a **Andoni**, que te añade en el repo (**Settings → Collaborators → Add people**). Acepta la invitación que te llega por correo.
2. **No uses el ZIP**: clona el repo, que así ya trae Git:
   ```powershell
   cd $HOME\source\repos
   ```
   ```powershell
   git clone -b interfaces https://github.com/Andoni4658/Reto2_GrupoVerde.git
   ```
3. Crea tu rama a partir de `interfaces`:
   ```powershell
   cd Reto2_GrupoVerde
   ```
   ```powershell
   git switch -c presupuesto-ficha
   ```
4. Abre `ERP_Escritorio\DecaSportERP\DecaSportERP.slnx` **de esta carpeta**. Abajo a la derecha, en Visual Studio, tiene que poner **`presupuesto-ficha`**.

Haz todo el trabajo (pasos 0 a 4) en esta carpeta.

### 6.2 Subir tu trabajo

1. Visual Studio → **Ver → Cambios de Git**.
2. Mensaje: `feat: ficha del presupuesto con líneas y totales`
3. **Confirmar todo**.
4. **Insertar** (↑). Como la rama es nueva, te pedirá **publicarla**: di que sí. La primera vez te pedirá iniciar sesión en GitHub.

### 6.3 Abrir el Pull Request

1. Entra en el repo en **github.com**. Saldrá un aviso amarillo, *"presupuesto-ficha had recent pushes"*, con el botón **Compare & pull request**. Si no sale: pestaña **Pull requests → New pull request**.
2. Arriba, comprueba: **base: `interfaces`** ← **compare: `presupuesto-ficha`**. ⚠️ **No** `main`.
3. Título: `Ficha del presupuesto con líneas y totales`. En la descripción, pon qué has hecho y qué pruebas has pasado.
4. **Create pull request**.

Si Ibon te pide cambios, hazlos en la misma rama y vuelve a **Confirmar → Insertar**: el Pull Request se actualiza solo.
