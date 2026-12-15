Imports System.ComponentModel
Imports System.IO
Imports System.Net
Imports System.Text

' Últimas entradas del registro de actividad (las devuelve RegistroActividad.jar)
Public Class FrmActividad

    Private listo As Boolean = False

    ' Lo que se está viendo en la tabla; es lo que se exporta a HTML
    Private entradas As New List(Of String())

    Private Sub FrmActividad_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        ' Columnas: las mismas cinco que escribe el .jar
        DgvActividad.Columns.Add("FechaHora", "Fecha y hora")
        DgvActividad.Columns.Add("Modulo", "Módulo")
        DgvActividad.Columns.Add("Id", "Id")
        DgvActividad.Columns.Add("Operacion", "Operación")
        DgvActividad.Columns.Add("Resultado", "Resultado")

        CboCantidad.Items.AddRange({"20", "50", "100", "Todo"})
        CboCantidad.SelectedIndex = 0
        listo = True
        CargarActividad()
    End Sub

    ' "Todo" pide al .jar todas las líneas del fichero
    Private Function Cantidad() As Integer
        If CboCantidad.Text = "Todo" Then Return Integer.MaxValue
        Return CInt(CboCantidad.Text)
    End Function

    Private Sub CargarActividad()
        LblError.Text = ""
        DgvActividad.Rows.Clear()
        entradas.Clear()
        BtnExportar.Enabled = False
        Cursor = Cursors.WaitCursor
        Try
            entradas = Registro.UltimasActividades(Cantidad())
            For Each partes In entradas
                Dim fila As Integer = DgvActividad.Rows.Add(partes)
                ' Las operaciones que han fallado, en rojo
                If partes(4).StartsWith("ERROR") Then
                    DgvActividad.Rows(fila).DefaultCellStyle.ForeColor = Color.FromArgb(192, 0, 0)
                End If
            Next
            If entradas.Count = 0 Then
                LblError.Text = "Todavía no hay actividad registrada."
            Else
                BtnExportar.Enabled = True
            End If

        Catch ex As Win32Exception
            LblError.Text = "No se encuentra Java. Instala Java 17 o superior para ver la actividad."
        Catch ex As IOException
            LblError.Text = "No se ha podido leer la actividad: " & ex.Message
        Finally
            Cursor = Cursors.Default
        End Try
    End Sub

    Private Sub CboCantidad_SelectedIndexChanged(sender As Object, e As EventArgs) Handles CboCantidad.SelectedIndexChanged
        If listo Then CargarActividad()
    End Sub

    Private Sub BtnActualizar_Click(sender As Object, e As EventArgs) Handles BtnActualizar.Click
        CargarActividad()
    End Sub

    ' ---------------------------------------------------------
    ' Exportar a HTML lo que hay en la tabla
    ' ---------------------------------------------------------
    Private Sub BtnExportar_Click(sender As Object, e As EventArgs) Handles BtnExportar.Click
        Using dialogo As New SaveFileDialog()
            dialogo.Title = "Exportar actividad"
            dialogo.Filter = "Página web (*.html)|*.html"
            dialogo.FileName = "actividad_" & Date.Now.ToString("yyyy-MM-dd_HHmm") & ".html"
            If dialogo.ShowDialog(Me) <> DialogResult.OK Then Return

            Try
                File.WriteAllText(dialogo.FileName, CrearHtml(), Encoding.UTF8)
                Registro.Anotar("ACTIVIDAD_EXPORTADA", Path.GetFileName(dialogo.FileName))
                Dim abrir = MessageBox.Show("Actividad exportada en:" & Environment.NewLine & dialogo.FileName &
                                            Environment.NewLine & Environment.NewLine & "¿Abrirla en el navegador?",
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

    ' Página HTML con un resumen (total, correctas, con error) y la tabla de entradas
    Private Function CrearHtml() As String
        Dim errores As Integer = 0
        For Each partes In entradas
            If partes(4).StartsWith("ERROR") Then errores += 1
        Next

        Dim h As New StringBuilder()
        h.AppendLine("<!DOCTYPE html>")
        h.AppendLine("<html lang=""es""><head><meta charset=""utf-8"">")
        h.AppendLine("<title>Registro de actividad - DecaSport ERP</title>")
        h.AppendLine("<style>")
        h.AppendLine("body{font-family:'Segoe UI',Arial,sans-serif;color:#222;margin:32px}")
        h.AppendLine("h1{color:#714B67;margin-bottom:4px}")
        h.AppendLine(".resumen{background:#f5f5f5;border:1px solid #ddd;padding:10px 14px;margin:16px 0}")
        h.AppendLine("table{border-collapse:collapse;width:100%}")
        h.AppendLine("th,td{border:1px solid #ccc;padding:6px 8px;text-align:left}")
        h.AppendLine("th{background:#eee}")
        h.AppendLine(".error td{color:#b00020}")
        h.AppendLine("</style></head><body>")
        h.AppendLine("<h1>Registro de actividad</h1>")
        h.AppendLine("<p>DecaSport ERP · Exportado el " & Date.Now.ToString("dd/MM/yyyy HH:mm") &
                     " por " & Texto(Api.UsuarioNombre) & "</p>")
        h.AppendLine("<div class=""resumen""><b>Fichero:</b> " & Texto(Path.GetFileName(Registro.RutaActividad)) &
                     " &middot; <b>Entradas:</b> " & entradas.Count &
                     If(CboCantidad.Text = "Todo", " (todas)", " (las " & CboCantidad.Text & " últimas)") &
                     " &middot; <b>Correctas:</b> " & (entradas.Count - errores) &
                     " &middot; <b>Con error:</b> " & errores & "</div>")
        h.AppendLine("<table><thead><tr><th>Fecha y hora</th><th>Módulo</th><th>Id</th>" &
                     "<th>Operación</th><th>Resultado</th></tr></thead><tbody>")
        For Each partes In entradas
            h.Append(If(partes(4).StartsWith("ERROR"), "<tr class=""error"">", "<tr>"))
            For Each dato In partes
                h.Append("<td>" & Texto(dato) & "</td>")
            Next
            h.AppendLine("</tr>")
        Next
        h.AppendLine("</tbody></table>")
        h.AppendLine("</body></html>")
        Return h.ToString()
    End Function

    ' Evita que un < o un & de los datos rompa el HTML
    Private Shared Function Texto(valor As String) As String
        Return WebUtility.HtmlEncode(If(valor, ""))
    End Function

End Class
