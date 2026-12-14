Imports System.Net.Http

Public Class FrmProductos

    Private Async Sub FrmProductos_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        Await CargarProductos()
    End Sub

    ' Pide el catálogo al simulador, filtrando por lo escrito en el buscador
    Private Async Function CargarProductos() As Task
        Try
            Dim lista = Await Api.LeerAsync(Of List(Of Producto))(
                "api/productos?texto=" & Uri.EscapeDataString(TxtBuscar.Text.Trim()))

            DgvProductos.DataSource = lista
            DgvProductos.Columns("Id").Visible = False
            DgvProductos.Columns("Codigo").HeaderText = "Código"
            DgvProductos.Columns("TipoProducto").HeaderText = "Tipo"
            DgvProductos.Columns("PrecioVenta").HeaderText = "Precio"
            DgvProductos.Columns("PrecioVenta").DefaultCellStyle.Format = "C2"
            DgvProductos.Columns("StockActual").HeaderText = "Stock"

        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        End Try
    End Function

    ' Filtra mientras escribes, como el buscador de Odoo
    Private Async Sub TxtBuscar_TextChanged(sender As Object, e As EventArgs) Handles TxtBuscar.TextChanged
        Await CargarProductos()
    End Sub

End Class