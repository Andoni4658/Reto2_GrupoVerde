# Guía: documento comercial en HTML y PDF (`FrmInformeDocumento`)

Es el **segundo informe obligatorio** del enunciado (punto 6):

> **Presupuesto o pedido:** emisor, cliente, identificador, fecha, estado, líneas, base, impuestos y total. Validez cuando sea presupuesto.
> Deberá poder consultarse en la aplicación y exportarse a HTML. El documento comercial se entregará también en **PDF mediante la impresión del navegador**.

**Cómo va a funcionar:** en la ficha del presupuesto (barra gris de arriba) habrá un botón **Documento**. Abre una ventana con el presupuesto en HTML:

- **Emisor:** DecaSport · Departamento de Ventas · comercial.
- **Datos:** número, fecha, estado, *válido hasta* (solo presupuestos) y oportunidad.
- **Cliente:** nombre, NIF, contacto, email, teléfono, ciudad.
- **Líneas** con descripción, y **base, IVA y total**.
- Si está **cancelado**, un aviso rojo *DOCUMENTO CANCELADO*.

Dos botones: **Exportar HTML** (guarda el archivo) y **Abrir para PDF** (lo abre en el navegador → Ctrl+P → *Guardar como PDF*).

El código está **compilado y probado (0 errores)** sobre la versión actual de `interfaces`. Antes de entregarlo, léetelo y entiéndelo: en la defensa os pueden preguntar a cualquiera.

---

## 0. Antes de empezar

### 0.1 Tener la última versión de `interfaces`

1. Si **no** tienes el repo clonado:
   ```powershell
   cd $HOME\source\repos
   ```
   ```powershell
   git clone -b interfaces https://github.com/Andoni4658/Reto2_GrupoVerde.git
   ```
   Si **ya** lo tienes: abre la carpeta en Visual Studio, cambia a la rama **`interfaces`** (abajo a la derecha) y pulsa **Extraer** (↓). El último commit tiene que ser *"feat: informe de oportunidades por etapa con exportación a HTML"* (o uno más nuevo).
2. Crea tu rama a partir de `interfaces`:
   ```powershell
   cd $HOME\source\repos\Reto2_GrupoVerde
   ```
   ```powershell
   git switch -c feature/informe-documento
   ```
3. Abre `ERP_Escritorio\DecaSportERP\DecaSportERP.slnx`. Abajo a la derecha tiene que poner **`feature/informe-documento`**.

### 0.2 Arrancar el simulador

En una terminal, dentro de la carpeta `Simulador`:

```powershell
npm.cmd install
```
```powershell
npm.cmd start
```

Tiene que salir `Simulador DecaSport en http://127.0.0.1:3001`. **No cierres esa terminal.**

---

## 1. Formulario nuevo `FrmInformeDocumento`

### 1.1 Crear el formulario

**Explorador de soluciones** → clic derecho en **DecaSportERP** → **Agregar** → **Formulario (Windows Forms)…** → nombre **`FrmInformeDocumento.vb`** → **Agregar**.

Selecciona el formulario y pon:

| Propiedad | Valor |
|---|---|
| Text | `Documento` |
| BackColor | `White` |
| Size | `920; 700` |
| StartPosition | `CenterParent` |
| MinimizeBox | `False` |
| ShowInTaskbar | `False` |

### 1.2 Barra de arriba

Arrastra un **Panel**:

| Propiedad | Valor |
|---|---|
| (Name) | `PnlBarra` |
| Dock | `Top` |
| Size | alto `60` (el ancho se pone solo) |
| BackColor | `WhiteSmoke` |

Arrastra **dentro de `PnlBarra`** estos 4 controles:

**Label `LblTitulo`**

| Propiedad | Valor |
|---|---|
| (Name) | `LblTitulo` |
| Text | `Documento` |
| AutoSize | `True` |
| Font | `Segoe UI; 14pt; style=Bold` |
| ForeColor | `113; 75; 103` |
| Location | `15; 15` |

**Label `LblError`**

| Propiedad | Valor |
|---|---|
| (Name) | `LblError` |
| Text | *(vacío)* |
| AutoSize | `False` |
| ForeColor | `192; 0; 0` |
| Location | `250; 20` |
| Size | `300; 20` |

**Button `BtnExportar`**

| Propiedad | Valor |
|---|---|
| (Name) | `BtnExportar` |
| Text | `Exportar HTML` |
| BackColor | `White` |
| ForeColor | `113; 75; 103` |
| FlatStyle | `Flat` |
| FlatAppearance → BorderSize | `1` |
| FlatAppearance → BorderColor | `113; 75; 103` |
| Cursor | `Hand` |
| Location | `560; 12` |
| Size | `150; 36` |
| TabIndex | `0` |

**Button `BtnPdf`**

| Propiedad | Valor |
|---|---|
| (Name) | `BtnPdf` |
| Text | `Abrir para PDF` |
| BackColor | `113; 75; 103` |
| ForeColor | `White` |
| FlatStyle | `Flat` |
| FlatAppearance → BorderSize | `0` |
| Cursor | `Hand` |
| Location | `720; 12` |
| Size | `160; 36` |
| TabIndex | `1` |

> **El visor (WebBrowser) se crea por código.** En Visual Studio 2026 el `WebBrowser` **no sale** en el Cuadro de herramientas, así que no lo busques.
>
> Si con Windows al 125 % un botón se sale por la derecha, **ensancha el formulario** (Size: suma 80 al primer número). Si el texto de un botón sale cortado por abajo, súbele el alto a `40`.

**Document Outline** (Ctrl+Alt+T): los 4 controles tienen que estar **dentro de `PnlBarra`**. Luego **Ctrl+S**.

### 1.3 Código de `FrmInformeDocumento.vb`

Pulsa **F7** → **borra todo** (Ctrl+A → Supr) → pega esto.

⚠️ Comprueba después que la **primera línea** empieza exactamente por `Imports`, sin letras sueltas delante (a veces se queda un trozo del texto anterior, como `PuImports`).

```vb
Imports System.Globalization
Imports System.IO
Imports System.Net
Imports System.Net.Http
Imports System.Text

' Documento comercial (presupuesto o pedido) en HTML: se ve aquí, se exporta y se imprime a PDF desde el navegador
Public Class FrmInformeDocumento

    Private Shared ReadOnly Euros As CultureInfo = CultureInfo.GetCultureInfo("es-ES")
    Private ReadOnly idDocumento As Integer
    Private htmlActual As String = ""
    Private numero As String = ""          ' "S00001"

    ' El visor se crea por código: en Visual Studio 2026 el WebBrowser no sale en el Cuadro de herramientas
    Private ReadOnly WbInforme As New WebBrowser()

    ' Sin argumentos solo para el diseñador de Visual Studio
    Public Sub New()
        Me.New(0)
    End Sub

    Public Sub New(id As Integer)
        InitializeComponent()
        idDocumento = id
    End Sub

    Private Async Sub FrmInformeDocumento_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        WbInforme.Dock = DockStyle.Fill
        WbInforme.ScriptErrorsSuppressed = True
        WbInforme.AllowWebBrowserDrop = False
        Controls.Add(WbInforme)
        WbInforme.BringToFront()

        LblError.Text = ""
        BtnExportar.Enabled = False
        BtnPdf.Enabled = False

        Try
            ' El documento, su cliente y (si tiene) su oportunidad
            Dim d = Await Api.LeerAsync(Of Documento)("api/documentos/" & idDocumento)
            Dim c = Await Api.LeerAsync(Of Cliente)("api/clientes/" & d.ClienteId)
            Dim o As Oportunidad = Nothing
            If d.OportunidadId.HasValue Then
                o = Await Api.LeerAsync(Of Oportunidad)("api/oportunidades/" & d.OportunidadId.Value)
            End If

            numero = d.Id.ToString("'S'00000")
            Text = If(d.Tipo = "pedido", "Pedido ", "Presupuesto ") & numero
            LblTitulo.Text = Text
            htmlActual = CrearHtml(d, c, o)
            WbInforme.DocumentText = htmlActual
            BtnExportar.Enabled = True
            BtnPdf.Enabled = True

        Catch ex As ErrorApi
            LblError.Text = ex.Message
        Catch ex As HttpRequestException
            LblError.Text = Api.SinConexion
        Catch ex As TaskCanceledException
            LblError.Text = Api.SinConexion
        End Try
    End Sub

    ' ---------------------------------------------------------
    ' HTML del documento
    ' ---------------------------------------------------------
    Private Function CrearHtml(d As Documento, c As Cliente, o As Oportunidad) As String
        Dim esPedido As Boolean = (d.Tipo = "pedido")
        Dim h As New StringBuilder()
        h.AppendLine("<!DOCTYPE html>")
        h.AppendLine("<html lang=""es""><head><meta charset=""utf-8"">")
        h.AppendLine("<meta http-equiv=""X-UA-Compatible"" content=""IE=edge"">")
        h.AppendLine("<title>" & If(esPedido, "Pedido ", "Presupuesto ") & numero & "</title>")
        h.AppendLine("<style>")
        h.AppendLine("body{font-family:'Segoe UI',Arial,sans-serif;color:#222;margin:32px}")
        h.AppendLine("h1{color:#714B67;margin:0}")
        h.AppendLine(".cabecera{width:100%;border-collapse:collapse;margin-bottom:24px}")
        h.AppendLine(".cabecera td{vertical-align:top;padding:0;border:0;width:50%}")
        h.AppendLine(".caja{border:1px solid #ddd;background:#f7f7f7;padding:10px 14px}")
        h.AppendLine(".datos td{padding:2px 12px 2px 0;border:0}")
        h.AppendLine(".lineas{width:100%;border-collapse:collapse;margin-top:16px}")
        h.AppendLine(".lineas th,.lineas td{border:1px solid #ccc;padding:6px 8px;text-align:left}")
        h.AppendLine(".lineas th{background:#eee}")
        h.AppendLine(".num{text-align:right}")
        h.AppendLine(".totales{margin:16px 0 0 auto;border-collapse:collapse}")
        h.AppendLine(".totales td{padding:4px 8px;border:0;text-align:right}")
        h.AppendLine(".total td{font-size:18px;font-weight:bold;color:#714B67;border-top:2px solid #714B67}")
        h.AppendLine(".cancelado{border:2px solid #b00020;color:#b00020;font-weight:bold;padding:8px;text-align:center;margin-bottom:16px}")
        h.AppendLine("</style></head><body>")

        If d.Estado = "cancelado" Then
            h.AppendLine("<div class=""cancelado"">DOCUMENTO CANCELADO · se conserva solo como consulta</div>")
        End If

        ' Emisor (izquierda) y datos del documento (derecha)
        h.AppendLine("<table class=""cabecera""><tr><td>")
        h.AppendLine("<h1>DecaSport</h1>")
        h.AppendLine("<p>Departamento de Ventas<br>Comercial: " & Texto(Api.UsuarioNombre) & "</p>")
        h.AppendLine("</td><td><div class=""caja""><table class=""datos"">")
        Fila(h, If(esPedido, "Pedido", "Presupuesto"), numero)
        Fila(h, "Fecha", d.Fecha.ToString("dd/MM/yyyy"))
        Fila(h, "Estado", Capitalizar(d.Estado))
        If Not esPedido AndAlso Not String.IsNullOrEmpty(d.FechaValidez) Then
            Fila(h, "Válido hasta", Date.ParseExact(d.FechaValidez, "yyyy-MM-dd", CultureInfo.InvariantCulture).ToString("dd/MM/yyyy"))
        End If
        If o IsNot Nothing Then Fila(h, "Oportunidad", Texto(o.Titulo))
        h.AppendLine("</table></div></td></tr></table>")

        ' Cliente
        h.AppendLine("<div class=""caja""><b>Cliente</b><table class=""datos"">")
        Fila(h, "Nombre", Texto(c.Nombre))
        Fila(h, "NIF", Texto(c.Nif))
        If Not String.IsNullOrEmpty(c.Contacto) Then Fila(h, "Contacto", Texto(c.Contacto))
        If Not String.IsNullOrEmpty(c.Email) Then Fila(h, "Email", Texto(c.Email))
        If Not String.IsNullOrEmpty(c.Telefono) Then Fila(h, "Teléfono", Texto(c.Telefono))
        If Not String.IsNullOrEmpty(c.Ciudad) Then Fila(h, "Ciudad", Texto(c.Ciudad & If(String.IsNullOrEmpty(c.Pais), "", " (" & c.Pais & ")")))
        h.AppendLine("</table></div>")

        ' Líneas
        h.AppendLine("<table class=""lineas""><thead><tr><th>Producto</th><th>Descripción</th>" &
                     "<th class=""num"">Cantidad</th><th class=""num"">Precio</th>" &
                     "<th class=""num"">IVA</th><th class=""num"">Subtotal</th></tr></thead><tbody>")
        For Each l In d.Lineas
            h.AppendLine("<tr><td>" & Texto(l.ProductoNombre) & "</td>" &
                         "<td>" & Texto(l.Descripcion) & "</td>" &
                         "<td class=""num"">" & l.Cantidad.ToString("0.##", Euros) & "</td>" &
                         "<td class=""num"">" & l.PrecioUnitario.ToString("C2", Euros) & "</td>" &
                         "<td class=""num"">" & l.Iva & " %</td>" &
                         "<td class=""num"">" & l.Subtotal.ToString("C2", Euros) & "</td></tr>")
        Next
        h.AppendLine("</tbody></table>")

        ' Totales (los calcula el simulador)
        h.AppendLine("<table class=""totales"">")
        h.AppendLine("<tr><td>Base imponible</td><td>" & d.BaseImponible.ToString("C2", Euros) & "</td></tr>")
        h.AppendLine("<tr><td>IVA</td><td>" & d.TotalIva.ToString("C2", Euros) & "</td></tr>")
        h.AppendLine("<tr class=""total""><td>Total</td><td>" & d.Total.ToString("C2", Euros) & "</td></tr>")
        h.AppendLine("</table>")

        h.AppendLine("<p style=""margin-top:32px;font-size:12px;color:#666"">Documento generado el " &
                     Date.Now.ToString("dd/MM/yyyy HH:mm") & " desde DecaSport ERP.</p>")
        h.AppendLine("</body></html>")
        Return h.ToString()
    End Function

    Private Shared Sub Fila(h As StringBuilder, etiqueta As String, valor As String)
        h.AppendLine("<tr><td><b>" & etiqueta & "</b></td><td>" & valor & "</td></tr>")
    End Sub

    Private Shared Function Texto(valor As String) As String
        Return WebUtility.HtmlEncode(If(valor, ""))
    End Function

    Private Shared Function Capitalizar(valor As String) As String
        If String.IsNullOrEmpty(valor) Then Return ""
        Return valor.Substring(0, 1).ToUpper() & valor.Substring(1)
    End Function

    ' ---------------------------------------------------------
    ' Exportar y PDF
    ' ---------------------------------------------------------

    ' Guarda el HTML donde diga el usuario
    Private Sub BtnExportar_Click(sender As Object, e As EventArgs) Handles BtnExportar.Click
        Using dialogo As New SaveFileDialog()
            dialogo.Title = "Exportar " & numero
            dialogo.Filter = "Página web (*.html)|*.html"
            dialogo.FileName = numero & ".html"
            If dialogo.ShowDialog(Me) <> DialogResult.OK Then Return
            If Guardar(dialogo.FileName) Then
                MessageBox.Show("Documento guardado en:" & Environment.NewLine & dialogo.FileName,
                                "Exportar", MessageBoxButtons.OK, MessageBoxIcon.Information)
            End If
        End Using
    End Sub

    ' PDF: se guarda el HTML en una carpeta temporal y se abre en el navegador para imprimirlo (Ctrl+P)
    Private Sub BtnPdf_Click(sender As Object, e As EventArgs) Handles BtnPdf.Click
        Dim ruta As String = Path.Combine(Path.GetTempPath(), numero & ".html")
        If Not Guardar(ruta) Then Return
        Process.Start(New ProcessStartInfo(ruta) With {.UseShellExecute = True})
        MessageBox.Show("Se ha abierto en el navegador." & Environment.NewLine &
                        "Pulsa Ctrl+P y elige «Guardar como PDF».",
                        "PDF", MessageBoxButtons.OK, MessageBoxIcon.Information)
    End Sub

    ' Escribe el HTML en un fichero y lo anota en el registro. Devuelve False si falla.
    Private Function Guardar(ruta As String) As Boolean
        LblError.Text = ""
        Try
            File.WriteAllText(ruta, htmlActual, Encoding.UTF8)
            Registro.Anotar("DOCUMENTO_EXPORTADO", numero & ": " & Path.GetFileName(ruta))
            Return True
        Catch ex As IOException
            LblError.Text = "No se ha podido guardar el archivo: " & ex.Message
        Catch ex As UnauthorizedAccessException
            LblError.Text = "No tienes permiso para guardar en esa carpeta. Elige otra."
        End Try
        Return False
    End Function

End Class
```

**Ctrl+S** → **Ctrl+Mayús+B**: **0 errores**.

> Si da error de que **algún nombre no existe** (`BtnPdf`, `LblError`…), es que ese control tiene otro **(Name)** en el diseño. Revísalo con las tablas del 1.2.

---

## 2. Botón *Documento* en la ficha del presupuesto

### 2.1 Diseño de `FrmPresupuesto`

Abre **`FrmPresupuesto`** (sin s) en el diseñador.

⚠️ **Este formulario usa escalado por DPI.** Si tu Windows está al 125 %, los números de Propiedades salen **multiplicados por 1,25**. Para saber qué columna usar, haz clic en **Confirmar** y mira su **Location**:

- Si pone **`15; 9`** → usa la columna **100 %**.
- Si pone **`19; 11`** → usa la columna **125 %**.

Arrastra un **Button** **dentro de la barra gris de arriba** (`PnlCabecera`), a la derecha de *Cancelar presupuesto*:

| Propiedad | 100 % | 125 % |
|---|---|---|
| (Name) | `BtnInforme` | `BtnInforme` |
| Text | `Documento` | `Documento` |
| BackColor | `White` | `White` |
| ForeColor | `113; 75; 103` | `113; 75; 103` |
| FlatStyle | `Flat` | `Flat` |
| FlatAppearance → BorderSize | `1` | `1` |
| FlatAppearance → BorderColor | `113; 75; 103` | `113; 75; 103` |
| Cursor | `Hand` | `Hand` |
| Location | `355; 9` | `444; 11` |
| Size | `130; 32` | `163; 40` |

**Document Outline**: `BtnInforme` tiene que estar **dentro de `PnlCabecera`**. Luego **Ctrl+S**.

### 2.2 Código de `FrmPresupuesto.vb`

Pulsa **F7**. Son 3 cambios; busca cada trozo con **Ctrl+F**.

**Cambio a)** En `FrmPresupuesto_Load`, dentro de `If idDocumento = 0 Then`, **debajo** de:
```vb
                BtnCancelarDocumento.Visible = False
```
añade:
```vb
                BtnInforme.Visible = False        ' primero hay que guardarlo
```

**Cambio b)** En `ActualizarControles`, **debajo** de:
```vb
        BtnCancelarDocumento.Enabled = Not guardando
```
añade:
```vb
        BtnInforme.Enabled = Not guardando
```

**Cambio c)** Busca el comentario `' Si se ha confirmado o cancelado`. **Encima** de él, pega:
```vb
    ' Abre el documento comercial en HTML (para exportarlo o imprimirlo a PDF)
    Private Sub BtnInforme_Click(sender As Object, e As EventArgs) Handles BtnInforme.Click
        Using informe As New FrmInformeDocumento(idDocumento)
            informe.ShowDialog(Me)
        End Using
    End Sub

```

**Ctrl+Mayús+S** → **Ctrl+Mayús+B**: **0 errores**.

---

## 3. Pruebas

Con el simulador **recién arrancado** (Ctrl+C y `npm.cmd start`), **F5** → entra con `ane@decasport.es` / `1234` → **Presupuestos**:

| # | Qué haces | Qué tiene que pasar |
|---|---|---|
| 1 | **Nuevo** | **No** sale el botón *Documento* (aún no está guardado) |
| 2 | Cierra. Doble clic en **S00001** → **Documento** | Se abre *Presupuesto S00001*: emisor DecaSport; *Presupuesto S00001 · 25/11/2026 · Borrador · Válido hasta 25/12/2026 · Equipaciones temporada 2027*; cliente Club Deportivo Urumea (NIF, contacto Jon Etxeberria, email, teléfono, Donostia); 2 líneas con descripción; **523,50 € + 109,94 € = 633,44 €** |
| 3 | **Exportar HTML** → guárdalo en el Escritorio | Mensaje *"Documento guardado en…"*. Al abrir el archivo con doble clic, se ve igual |
| 4 | **Abrir para PDF** | Se abre en el navegador → **Ctrl+P** → destino **Guardar como PDF** → guarda `S00001.pdf` |
| 5 | Cierra. En la ficha, **Confirmar** → **Sí** → **Documento** | Ahora pone **Pedido S00001**, estado *Confirmado*, y **ya no sale** *Válido hasta* |
| 6 | Crea un presupuesto nuevo (otro cliente, una línea, Guardar), ábrelo → **Cancelar presupuesto** → **Sí** → **Documento** | Aviso rojo arriba: **DOCUMENTO CANCELADO** |
| 7 | Abre una ficha, **para el simulador** (Ctrl+C) → **Documento** | En rojo arriba: *"No se puede conectar con el servidor…"* y la app no se cierra |

**Guarda el HTML de la prueba 3 y los PDF** (presupuesto y pedido): el enunciado pide entregar los *informes exportados*. Pásaselos a Ibon.

---

## 4. Para la defensa: qué tienes que saber explicar

- **Tres consultas al simulador** (`documentos/id`, `clientes/id` y `oportunidades/id`): el documento solo trae el id del cliente; para poner NIF, contacto, etc. hay que pedir el cliente.
- **`StringBuilder`**: se va construyendo el HTML línea a línea; es más eficiente que ir sumando textos con `&`.
- **`WebUtility.HtmlEncode`**: si un nombre lleva `<` o `&`, no rompe el HTML.
- **Los totales los calcula el simulador** (`BaseImponible`, `TotalIva`, `Total`): el informe no recalcula nada, así coincide siempre con la ficha.
- **Validez solo en presupuestos**: cuando se confirma, ya es un pedido y la validez no tiene sentido (el enunciado: *"Validez cuando sea presupuesto"*).
- **PDF con el navegador**: el enunciado dice *"mediante la impresión del navegador"*. Por eso se guarda el HTML en la carpeta temporal y se abre con el navegador predeterminado (`UseShellExecute = True`).
- **`Registro.Anotar("DOCUMENTO_EXPORTADO", ...)`**: cada exportación queda registrada.
- **`New()` sin argumentos**: solo existe para que el diseñador de Visual Studio pueda abrir el formulario.

---

## 5. Entregar con un Pull Request

1. Visual Studio → **Ver → Cambios de Git**.
2. Pulsa **+** en estos **5 archivos**:
   - `FrmInformeDocumento.vb`
   - `FrmInformeDocumento.Designer.vb`
   - `FrmInformeDocumento.resx`
   - `FrmPresupuesto.vb`
   - `FrmPresupuesto.Designer.vb`
3. Mensaje: `feat: documento comercial en HTML y PDF desde la ficha del presupuesto`
4. **Hacer commit** → **Insertar** (↑). Como la rama es nueva, te pedirá **publicarla**: di que sí.
5. En **github.com** → repo → **Compare & pull request** (o **Pull requests → New pull request**).
6. Comprueba arriba: **base: `interfaces`** ← **compare: `feature/informe-documento`**.
   ⚠️ **NO `main`.** (Ya pasó una vez con el PR #6 y hubo que deshacerlo.)
7. Título: `Documento comercial en HTML y PDF`. En la descripción pon qué pruebas has pasado.
8. **Create pull request** y avisa a Ibon. **No lo juntes tú.**

Si Ibon te pide cambios, hazlos en la misma rama y vuelve a **Commit → Insertar**: el Pull Request se actualiza solo.
