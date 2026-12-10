Imports System.Net.Http

Public Class FrmPresupuestos

    ' Evita cargar varias veces mientras se rellenan los desplegables en el Load
    Private listo As Boolean = False

    ' Lo último que ha devuelto el simulador; la búsqueda por texto filtra sobre esta lista
    Private todos As New List(Of Documento)

    Private Async Sub FrmPresupuestos_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        CboTipo.Items.AddRange({"Todos", "Presupuestos", "Pedidos"})
        CboEstado.Items.AddRange({"Todos los estados", "Borrador", "Confirmado", "Cancelado"})
        CboTipo.SelectedIndex = 0
        CboEstado.SelectedIndex = 0
        listo = True
        Await CargarDocumentos()
    End Sub

    ' Pide al simulador los presupuestos y pedidos con los filtros elegidos
    Private Async Function CargarDocumentos() As Task
        ' Lo que ve el usuario se traduce a lo que espera el simulador
        Dim tipos() As String = {"", "presupuesto", "pedido"}
        Dim estados() As String = {"", "borrador", "confirmado", "cancelado"}
        Dim ruta As String = "api/documentos?tipo=" & tipos(CboTipo.SelectedIndex) &
                             "&estado=" & estados(CboEstado.SelectedIndex)

        Try
            todos = Await Api.LeerAsync(Of List(Of Documento))(ruta)
            MostrarFiltrados()
        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        End Try
    End Function

    ' Enseña solo los documentos cuyo número (S00001) o cliente contienen el texto buscado
    Private Sub MostrarFiltrados()
        Dim texto As String = TxtBuscar.Text.Trim().ToLower()
        Dim lista As New List(Of Documento)
        For Each d In todos
            If texto = "" OrElse
               d.Id.ToString("'s'00000").Contains(texto) OrElse
               If(d.ClienteNombre, "").ToLower().Contains(texto) Then
                lista.Add(d)
            End If
        Next
        DgvPresupuestos.DataSource = lista

        ' Columnas que no hacen falta en el listado
        For Each nombre In {"ClienteId", "OportunidadId", "UsuarioId", "Lineas", "BaseImponible", "TotalIva"}
            If DgvPresupuestos.Columns.Contains(nombre) Then DgvPresupuestos.Columns(nombre).Visible = False
        Next

        ' Número como en Odoo: 1 -> S00001
        DgvPresupuestos.Columns("Id").HeaderText = "Número"
        DgvPresupuestos.Columns("Id").DefaultCellStyle.Format = "'S'00000"
        DgvPresupuestos.Columns("Fecha").DefaultCellStyle.Format = "dd/MM/yyyy"
        DgvPresupuestos.Columns("FechaValidez").HeaderText = "Válido hasta"
        DgvPresupuestos.Columns("ClienteNombre").HeaderText = "Cliente"
        DgvPresupuestos.Columns("Total").DefaultCellStyle.Format = "C2"
        DgvPresupuestos.Columns("Total").DefaultCellStyle.Alignment = DataGridViewContentAlignment.MiddleRight
    End Sub

    ' Al cambiar cualquiera de los dos filtros, se vuelve a consultar
    Private Async Sub Filtros_Changed(sender As Object, e As EventArgs) _
        Handles CboTipo.SelectedIndexChanged, CboEstado.SelectedIndexChanged
        If Not listo Then Return
        Await CargarDocumentos()
    End Sub

    ' Buscar: filtra lo que ya se tiene, sin volver a preguntar al simulador
    Private Sub TxtBuscar_TextChanged(sender As Object, e As EventArgs) Handles TxtBuscar.TextChanged
        If Not listo Then Return
        MostrarFiltrados()
    End Sub

    ' Limpiar: vuelve a los filtros de inicio (sin texto, todos los tipos y estados)
    Private Async Sub BtnLimpiar_Click(sender As Object, e As EventArgs) Handles BtnLimpiar.Click
        listo = False                  ' para no consultar tres veces, una por cada cambio
        TxtBuscar.Clear()
        CboTipo.SelectedIndex = 0
        CboEstado.SelectedIndex = 0
        listo = True
        Await CargarDocumentos()
        TxtBuscar.Focus()
    End Sub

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
        Dim d = TryCast(DgvPresupuestos.Rows(e.RowIndex).DataBoundItem, Documento)
        If d Is Nothing Then Return
        Using ficha As New FrmPresupuesto(d.Id)
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarDocumentos()
        End Using
    End Sub
    ' La fecha llega como texto AAAA-MM-DD: se enseña como dd/MM/aaaa
    Private Sub DgvPresupuestos_CellFormatting(sender As Object, e As DataGridViewCellFormattingEventArgs) _
        Handles DgvPresupuestos.CellFormatting
        If DgvPresupuestos.Columns(e.ColumnIndex).Name <> "FechaValidez" Then Return
        Dim fecha As Date
        If Date.TryParseExact(CStr(e.Value), "yyyy-MM-dd", Globalization.CultureInfo.InvariantCulture,
                              Globalization.DateTimeStyles.None, fecha) Then
            e.Value = fecha.ToString("dd/MM/yyyy")
            e.FormattingApplied = True
        End If
    End Sub
End Class