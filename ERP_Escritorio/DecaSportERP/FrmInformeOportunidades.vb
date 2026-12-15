Imports System.Globalization
Imports System.IO
Imports System.Net
Imports System.Net.Http
Imports System.Text

Public Class FrmInformeOportunidades

    Private Shared ReadOnly Euros As CultureInfo = CultureInfo.GetCultureInfo("es-ES")
    Private htmlActual As String = ""   ' el último informe generado: es lo que se exporta

    ' El visor del informe se crea por código: en Visual Studio 2026 el WebBrowser no sale en el Cuadro de herramientas
    Private ReadOnly WbInforme As New WebBrowser()

    Private Async Sub FrmInformeOportunidades_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        ' Visor: ocupa todo el hueco que deja el panel de filtros
        WbInforme.Dock = DockStyle.Fill
        WbInforme.ScriptErrorsSuppressed = True
        WbInforme.AllowWebBrowserDrop = False
        WbInforme.TabIndex = 7
        Controls.Add(WbInforme)
        WbInforme.BringToFront()

        CboFecha.Items.AddRange({"Fecha de creación", "Fecha prevista de cierre"})
        CboSituacion.Items.AddRange({"Abiertas", "Ganadas", "Perdidas", "Todas"})
        BtnExportar.Enabled = False
        PonerFiltrosPorDefecto()
        Await GenerarInforme()
    End Sub

    ' Filtros iniciales: todas las oportunidades de los últimos 6 meses y los próximos 6
    Private Sub PonerFiltrosPorDefecto()
        CboFecha.SelectedIndex = 0
        CboSituacion.SelectedIndex = 3
        DtpDesde.Value = Date.Today.AddMonths(-6)
        DtpHasta.Value = Date.Today.AddMonths(6)
        LblError.Text = ""
    End Sub

    Private Async Sub BtnGenerar_Click(sender As Object, e As EventArgs) Handles BtnGenerar.Click
        Await GenerarInforme()
    End Sub

    Private Async Sub BtnLimpiar_Click(sender As Object, e As EventArgs) Handles BtnLimpiar.Click
        PonerFiltrosPorDefecto()
        Await GenerarInforme()
    End Sub

    ' Pide las oportunidades al simulador, aplica los filtros y muestra el informe
    Private Async Function GenerarInforme() As Task
        LblError.Text = ""
        If DtpDesde.Value.Date > DtpHasta.Value.Date Then
            LblError.Text = "«Desde» no puede ser posterior a «Hasta». Corrige las fechas."
            DtpDesde.Focus()
            Return
        End If

        BtnGenerar.Enabled = False
        Try
            ' Se piden todas y se filtran aquí (el enunciado lo permite)
            Dim todas = Await Api.LeerAsync(Of List(Of Oportunidad))("api/oportunidades?estado=todas")
            Dim lista = todas.Where(AddressOf CumpleFiltros).ToList()
            htmlActual = CrearHtml(lista)
            WbInforme.DocumentText = htmlActual
            BtnExportar.Enabled = True
        Catch ex As ErrorApi
            LblError.Text = ex.Message
        Catch ex As HttpRequestException
            LblError.Text = Api.SinConexion
        Catch ex As TaskCanceledException
            LblError.Text = Api.SinConexion
        Finally
            BtnGenerar.Enabled = True
        End Try
    End Function

    ' True si la oportunidad entra en el informe según la situación y el periodo elegidos
    Private Function CumpleFiltros(o As Oportunidad) As Boolean
        Dim situaciones = {"abierta", "ganada", "perdida"}
        If CboSituacion.SelectedIndex < 3 AndAlso o.Estado <> situaciones(CboSituacion.SelectedIndex) Then
            Return False
        End If

        Dim fecha As Date
        If CboFecha.SelectedIndex = 0 Then
            fecha = o.FechaCreacion.Date
        Else
            If String.IsNullOrEmpty(o.FechaCierre) Then Return False   ' sin fecha de cierre no entra
            fecha = Date.ParseExact(o.FechaCierre, "yyyy-MM-dd", CultureInfo.InvariantCulture)
        End If
        Return fecha >= DtpDesde.Value.Date AndAlso fecha <= DtpHasta.Value.Date
    End Function

    ' ---------------------------------------------------------
    ' HTML del informe (el mismo se ve en la pantalla y se exporta)
    ' ---------------------------------------------------------
    Private Function CrearHtml(lista As List(Of Oportunidad)) As String
        Dim h As New StringBuilder()
        h.AppendLine("<!DOCTYPE html>")
        h.AppendLine("<html lang=""es""><head><meta charset=""utf-8"">")
        h.AppendLine("<meta http-equiv=""X-UA-Compatible"" content=""IE=edge"">")
        h.AppendLine("<title>Informe de oportunidades</title>")
        h.AppendLine("<style>")
        h.AppendLine("body{font-family:'Segoe UI',Arial,sans-serif;color:#222;margin:24px}")
        h.AppendLine("h1{color:#714B67;margin:0 0 4px}")
        h.AppendLine("h2{color:#714B67;font-size:18px;margin:24px 0 6px}")
        h.AppendLine(".criterios{background:#f5f5f5;border:1px solid #ddd;padding:8px 12px;margin:12px 0}")
        h.AppendLine("table{border-collapse:collapse;width:100%}")
        h.AppendLine("th,td{border:1px solid #ccc;padding:6px 8px;text-align:left}")
        h.AppendLine("th{background:#eee}")
        h.AppendLine(".num{text-align:right}")
        h.AppendLine(".total{font-weight:bold;font-size:16px;margin-top:24px}")
        h.AppendLine("</style></head><body>")

        ' Cabecera y criterios usados (el enunciado pide indicar la fecha utilizada para filtrar)
        h.AppendLine("<h1>Informe de oportunidades</h1>")
        h.AppendLine("<p>DecaSport · Generado el " & Date.Now.ToString("dd/MM/yyyy HH:mm") &
                     " por " & Texto(Api.UsuarioNombre) & "</p>")
        h.AppendLine("<div class=""criterios"">")
        h.AppendLine("<b>Fecha usada para filtrar:</b> " & Texto(CboFecha.Text.ToLower()) & "<br>")
        h.AppendLine("<b>Periodo:</b> del " & DtpDesde.Value.ToString("dd/MM/yyyy") &
                     " al " & DtpHasta.Value.ToString("dd/MM/yyyy") & "<br>")
        h.AppendLine("<b>Situación:</b> " & Texto(CboSituacion.Text))
        h.AppendLine("</div>")

        ' Un grupo por etapa, en el orden del embudo de ventas
        For Each fase In {"nueva", "calificada", "propuesta"}
            Dim grupo = lista.Where(Function(o) o.Fase = fase).ToList()
            Dim suma As Decimal = grupo.Sum(Function(o) o.ValorEstimado)
            h.AppendLine("<h2>" & Capitalizar(fase) & " · " & grupo.Count & " oportunidad(es) · " &
                         suma.ToString("C2", Euros) & "</h2>")

            If grupo.Count = 0 Then
                h.AppendLine("<p>Sin oportunidades en esta etapa.</p>")
                Continue For
            End If

            h.AppendLine("<table><thead><tr><th>Asunto</th><th>Cliente</th><th>Responsable</th>" &
                         "<th>Situación</th><th>Creada</th><th>Cierre previsto</th>" &
                         "<th class=""num"">Ingreso previsto</th></tr></thead><tbody>")
            For Each o In grupo
                h.AppendLine("<tr><td>" & Texto(o.Titulo) & "</td>" &
                             "<td>" & Texto(o.ClienteNombre) & "</td>" &
                             "<td>" & Texto(Responsable(o)) & "</td>" &
                             "<td>" & Capitalizar(o.Estado) & "</td>" &
                             "<td>" & o.FechaCreacion.ToString("dd/MM/yyyy") & "</td>" &
                             "<td>" & FechaCierre(o) & "</td>" &
                             "<td class=""num"">" & o.ValorEstimado.ToString("C2", Euros) & "</td></tr>")
            Next
            h.AppendLine("</tbody></table>")
        Next

        ' Totales generales
        h.AppendLine("<p class=""total"">Total: " & lista.Count & " oportunidad(es) · Suma de ingresos previstos: " &
                     lista.Sum(Function(o) o.ValorEstimado).ToString("C2", Euros) & "</p>")
        h.AppendLine("</body></html>")
        Return h.ToString()
    End Function

    ' Escapa los textos para que un "<" o un "&" no rompan el HTML
    Private Shared Function Texto(valor As String) As String
        Return WebUtility.HtmlEncode(If(valor, ""))
    End Function

    ' "propuesta" -> "Propuesta"
    Private Shared Function Capitalizar(valor As String) As String
        If String.IsNullOrEmpty(valor) Then Return ""
        Return valor.Substring(0, 1).ToUpper() & valor.Substring(1)
    End Function

    Private Shared Function Responsable(o As Oportunidad) As String
        If o.UsuarioId = Api.UsuarioId Then Return Api.UsuarioNombre
        Return "Usuario " & o.UsuarioId
    End Function

    Private Shared Function FechaCierre(o As Oportunidad) As String
        If String.IsNullOrEmpty(o.FechaCierre) Then Return "—"
        Return Date.ParseExact(o.FechaCierre, "yyyy-MM-dd", CultureInfo.InvariantCulture).ToString("dd/MM/yyyy")
    End Function

    ' ---------------------------------------------------------
    ' Exportar a HTML: se guarda exactamente el informe que se está viendo
    ' ---------------------------------------------------------
    Private Sub BtnExportar_Click(sender As Object, e As EventArgs) Handles BtnExportar.Click
        Using dialogo As New SaveFileDialog()
            dialogo.Title = "Exportar informe de oportunidades"
            dialogo.Filter = "Página web (*.html)|*.html"
            dialogo.FileName = "informe_oportunidades_" & Date.Now.ToString("yyyyMMdd_HHmm") & ".html"
            If dialogo.ShowDialog(Me) <> DialogResult.OK Then Return

            Try
                File.WriteAllText(dialogo.FileName, htmlActual, Encoding.UTF8)
                Registro.Anotar("INFORME_EXPORTADO", "Oportunidades: " & Path.GetFileName(dialogo.FileName))

                Dim abrir = MessageBox.Show("Informe guardado. ¿Quieres abrirlo en el navegador?",
                                            "Exportar", MessageBoxButtons.YesNo, MessageBoxIcon.Information)
                If abrir = DialogResult.Yes Then
                    Process.Start(New ProcessStartInfo(dialogo.FileName) With {.UseShellExecute = True})
                End If
            Catch ex As IOException
                LblError.Text = "No se ha podido guardar el archivo: " & ex.Message
            Catch ex As UnauthorizedAccessException
                LblError.Text = "No tienes permiso para guardar en esa carpeta. Elige otra."
            End Try
        End Using
    End Sub

End Class
