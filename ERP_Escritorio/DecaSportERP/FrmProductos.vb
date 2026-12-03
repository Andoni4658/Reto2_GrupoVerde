Imports MySqlConnector

Public Class FrmProductos

    Private Sub FrmProductos_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        CargarProductos()
    End Sub

    ' Carga los productos de MySQL en la tabla, filtrando por lo escrito en el buscador
    Private Sub CargarProductos()
        Try
            DgvProductos.DataSource = BaseDatos.Consultar(
                "SELECT codigo AS 'Código', nombre AS 'Nombre', tipo_producto AS 'Tipo', " &
                "precio_venta AS 'Precio', stock_actual AS 'Stock' " &
                "FROM productos " &
                "WHERE nombre LIKE @texto OR codigo LIKE @texto " &
                "ORDER BY nombre",
                New MySqlParameter("@texto", "%" & TxtBuscar.Text.Trim() & "%"))
        Catch ex As MySqlException
            MessageBox.Show("No se pudieron cargar los productos.", "Error",
                            MessageBoxButtons.OK, MessageBoxIcon.Error)
        End Try
    End Sub

    ' Filtra mientras escribes, como el buscador de Odoo
    Private Sub TxtBuscar_TextChanged(sender As Object, e As EventArgs) Handles TxtBuscar.TextChanged
        CargarProductos()
    End Sub

End Class