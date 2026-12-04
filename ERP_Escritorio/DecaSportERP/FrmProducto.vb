Imports MySqlConnector

Public Class FrmProducto

    ' 0 = producto nuevo; otro número = id del producto que se edita
    Private ReadOnly idProducto As Integer

    Public Sub New(Optional id As Integer = 0)
        InitializeComponent()
        idProducto = id
    End Sub

    Private Sub FrmProducto_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        If idProducto = 0 Then
            LblTitulo.Text = "Nuevo producto"
            Return
        End If

        ' Editar: cargar los datos del producto
        LblTitulo.Text = "Editar producto"
        Dim filas = BaseDatos.Consultar("SELECT * FROM productos WHERE id = @id",
                                        New MySqlParameter("@id", idProducto))
        Dim p As DataRow = filas.Rows(0)
        TxtCodigo.Text = p("codigo").ToString()
        TxtNombre.Text = p("nombre").ToString()
        CboTipo.Text = p("tipo_producto").ToString()
        NumPrecioVenta.Value = CDec(p("precio_venta"))
        NumPrecioCompra.Value = CDec(p("precio_compra"))
        NumStock.Value = CDec(p("stock_actual"))
        NumStockMinimo.Value = CDec(p("stock_minimo"))
    End Sub

    Private Sub BtnGuardar_Click(sender As Object, e As EventArgs) Handles BtnGuardar.Click
        LblError.Text = ""

        ' 1. Validar los campos obligatorios
        If TxtCodigo.Text.Trim() = "" Then
            MostrarError("El código es obligatorio.", TxtCodigo)
            Return
        End If
        If TxtNombre.Text.Trim() = "" Then
            MostrarError("El nombre es obligatorio.", TxtNombre)
            Return
        End If
        If CboTipo.Text.Trim() = "" Then
            MostrarError("Elige el tipo de producto.", CboTipo)
            Return
        End If

        Try
            ' 2. Que no haya otro producto con el mismo código
            Dim repetido = BaseDatos.Consultar(
                "SELECT id FROM productos WHERE codigo = @codigo AND id <> @id",
                New MySqlParameter("@codigo", TxtCodigo.Text.Trim()),
                New MySqlParameter("@id", idProducto))
            If repetido.Rows.Count > 0 Then
                MostrarError("Ya existe un producto con ese código.", TxtCodigo)
                Return
            End If

            ' 3. Guardar: INSERT si es nuevo, UPDATE si se está editando
            Dim sql As String
            If idProducto = 0 Then
                sql = "INSERT INTO productos (codigo, nombre, tipo_producto, precio_venta, precio_compra, stock_actual, stock_minimo) " &
                      "VALUES (@codigo, @nombre, @tipo, @pventa, @pcompra, @stock, @stockmin)"
            Else
                sql = "UPDATE productos SET codigo = @codigo, nombre = @nombre, tipo_producto = @tipo, " &
                      "precio_venta = @pventa, precio_compra = @pcompra, stock_actual = @stock, stock_minimo = @stockmin " &
                      "WHERE id = @id"
            End If

            BaseDatos.Ejecutar(sql,
                New MySqlParameter("@codigo", TxtCodigo.Text.Trim()),
                New MySqlParameter("@nombre", TxtNombre.Text.Trim()),
                New MySqlParameter("@tipo", CboTipo.Text.Trim()),
                New MySqlParameter("@pventa", NumPrecioVenta.Value),
                New MySqlParameter("@pcompra", NumPrecioCompra.Value),
                New MySqlParameter("@stock", NumStock.Value),
                New MySqlParameter("@stockmin", NumStockMinimo.Value),
                New MySqlParameter("@id", idProducto))

            Registro.Anotar(If(idProducto = 0, "PRODUCTO_ALTA", "PRODUCTO_EDITAR"),
                            TxtCodigo.Text.Trim() & " - " & TxtNombre.Text.Trim())

            Me.DialogResult = DialogResult.OK
            Me.Close()
        Catch ex As MySqlException
            LblError.Text = "No se pudo guardar el producto."
        End Try
    End Sub

    Private Sub BtnCancelar_Click(sender As Object, e As EventArgs) Handles BtnCancelar.Click
        Me.DialogResult = DialogResult.Cancel
        Me.Close()
    End Sub

    ' Muestra el error y pone el cursor en el campo que falla (accesibilidad)
    Private Sub MostrarError(mensaje As String, campo As Control)
        LblError.Text = mensaje
        campo.Focus()
    End Sub

End Class