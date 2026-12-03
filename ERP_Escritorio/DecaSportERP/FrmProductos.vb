Imports MySqlConnector

Public Class FrmProductos

    Private Sub FrmProductos_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        CargarProductos()
    End Sub

    ' Carga los productos de MySQL en la tabla, filtrando por lo escrito en el buscador
    Private Sub CargarProductos()
        Try
            DgvProductos.DataSource = BaseDatos.Consultar(
                "SELECT id, codigo AS 'Código', nombre AS 'Nombre', tipo_producto AS 'Tipo', " &
                "precio_venta AS 'Precio', stock_actual AS 'Stock' " &
                "FROM productos " &
                "WHERE nombre LIKE @texto OR codigo LIKE @texto " &
                "ORDER BY nombre",
                New MySqlParameter("@texto", "%" & TxtBuscar.Text.Trim() & "%"))
            DgvProductos.Columns("id").Visible = False
        Catch ex As MySqlException
            MessageBox.Show("No se pudieron cargar los productos.", "Error",
                            MessageBoxButtons.OK, MessageBoxIcon.Error)
        End Try
    End Sub

    ' Filtra mientras escribes, como el buscador de Odoo
    Private Sub TxtBuscar_TextChanged(sender As Object, e As EventArgs) Handles TxtBuscar.TextChanged
        CargarProductos()
    End Sub

    ' Botón Nuevo: abre la ficha vacía
    Private Sub BtnNuevo_Click(sender As Object, e As EventArgs) Handles BtnNuevo.Click
        Using ficha As New FrmProducto()
            If ficha.ShowDialog(Me) = DialogResult.OK Then CargarProductos()
        End Using
    End Sub

    ' Doble clic en una fila: abre la ficha de ese producto para editarlo
    Private Sub DgvProductos_CellDoubleClick(sender As Object, e As DataGridViewCellEventArgs) Handles DgvProductos.CellDoubleClick
        If e.RowIndex < 0 Then Return   ' doble clic en la cabecera
        Dim id As Integer = CInt(DgvProductos.Rows(e.RowIndex).Cells("id").Value)
        Using ficha As New FrmProducto(id)
            If ficha.ShowDialog(Me) = DialogResult.OK Then CargarProductos()
        End Using
    End Sub

End Class