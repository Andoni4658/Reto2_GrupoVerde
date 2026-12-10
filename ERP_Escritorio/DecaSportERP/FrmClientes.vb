Imports System.Net.Http

Public Class FrmClientes

    Private Async Sub FrmClientes_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        Await CargarClientes()
    End Sub

    ' Pide los clientes al simulador, filtrando por lo escrito en el buscador
    Private Async Function CargarClientes() As Task
        Try
            Dim lista = Await Api.LeerAsync(Of List(Of Cliente))(
                "api/clientes?texto=" & Uri.EscapeDataString(TxtBuscar.Text.Trim()))

            DgvClientes.DataSource = lista
            DgvClientes.Columns("Id").Visible = False
            DgvClientes.Columns("UsuarioComercialId").Visible = False
            DgvClientes.Columns("Nif").HeaderText = "NIF"
            DgvClientes.Columns("Contacto").HeaderText = "Persona de contacto"
            DgvClientes.Columns("Telefono").HeaderText = "Teléfono"
            DgvClientes.Columns("Pais").HeaderText = "País"

        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        End Try
    End Function

    Private Async Sub TxtBuscar_TextChanged(sender As Object, e As EventArgs) Handles TxtBuscar.TextChanged
        Await CargarClientes()
    End Sub

    ' Nuevo: ficha vacía. Si se guarda, se vuelve a consultar al simulador.
    Private Async Sub BtnNuevo_Click(sender As Object, e As EventArgs) Handles BtnNuevo.Click
        Using ficha As New FrmCliente()
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarClientes()
        End Using
    End Sub

    ' Doble clic en una fila: abre la ficha de ese cliente
    Private Async Sub DgvClientes_CellDoubleClick(sender As Object, e As DataGridViewCellEventArgs) Handles DgvClientes.CellDoubleClick
        If e.RowIndex < 0 Then Return
        Dim cliente = CType(DgvClientes.Rows(e.RowIndex).DataBoundItem, Cliente)
        Using ficha As New FrmCliente(cliente.Id)
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarClientes()
        End Using
    End Sub

End Class