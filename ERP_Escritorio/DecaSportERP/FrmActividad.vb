Imports System.ComponentModel
Imports System.IO

' Últimas entradas del registro de actividad (las devuelve RegistroActividad.jar)
Public Class FrmActividad

    Private listo As Boolean = False

    Private Sub FrmActividad_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        ' Columnas: las mismas cinco que escribe el .jar
        DgvActividad.Columns.Add("FechaHora", "Fecha y hora")
        DgvActividad.Columns.Add("Modulo", "Módulo")
        DgvActividad.Columns.Add("Id", "Id")
        DgvActividad.Columns.Add("Operacion", "Operación")
        DgvActividad.Columns.Add("Resultado", "Resultado")

        CboCantidad.Items.AddRange({"20", "50", "100"})
        CboCantidad.SelectedIndex = 0
        listo = True
        CargarActividad()
    End Sub

    Private Sub CargarActividad()
        LblError.Text = ""
        DgvActividad.Rows.Clear()
        Cursor = Cursors.WaitCursor
        Try
            For Each partes In Registro.UltimasActividades(CInt(CboCantidad.Text))
                Dim fila As Integer = DgvActividad.Rows.Add(partes)
                ' Las operaciones que han fallado, en rojo
                If partes(4).StartsWith("ERROR") Then
                    DgvActividad.Rows(fila).DefaultCellStyle.ForeColor = Color.FromArgb(192, 0, 0)
                End If
            Next
            If DgvActividad.Rows.Count = 0 Then LblError.Text = "Todavía no hay actividad registrada."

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

End Class
