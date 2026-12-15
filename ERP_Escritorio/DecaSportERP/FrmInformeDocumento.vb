Imports System.ComponentModel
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
        WbInforme.TabIndex = 2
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
        ' Conserva la cabecera de las líneas y evita cortar una fila al imprimir.
        h.AppendLine("@media print{body{margin:0}.lineas thead{display:table-header-group}.lineas tr,.totales{page-break-inside:avoid}}")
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
        Try
            ' Una carpeta por apertura evita pisar otro presupuesto o pedido con el mismo número.
            Dim temporal = Directory.CreateTempSubdirectory("DecaSport-")
            Dim ruta = Path.Combine(temporal.FullName, numero & ".html")
            If Not Guardar(ruta) Then Return
            Process.Start(New ProcessStartInfo(ruta) With {.UseShellExecute = True})
            MessageBox.Show("Se ha abierto en el navegador." & Environment.NewLine &
                            "Pulsa Ctrl+P y elige «Guardar como PDF».",
                            "PDF", MessageBoxButtons.OK, MessageBoxIcon.Information)
        Catch ex As Win32Exception
            LblError.Text = "No se pudo abrir el navegador. Puedes exportar el HTML."
        Catch ex As IOException
            LblError.Text = "No se pudo preparar el archivo temporal."
        Catch ex As UnauthorizedAccessException
            LblError.Text = "No tienes permiso para abrir el archivo temporal."
        End Try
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
