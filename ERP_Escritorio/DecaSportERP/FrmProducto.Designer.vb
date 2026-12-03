<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmProducto
    Inherits System.Windows.Forms.Form

    'Form reemplaza a Dispose para limpiar la lista de componentes.
    <System.Diagnostics.DebuggerNonUserCode()> _
    Protected Overrides Sub Dispose(ByVal disposing As Boolean)
        Try
            If disposing AndAlso components IsNot Nothing Then
                components.Dispose()
            End If
        Finally
            MyBase.Dispose(disposing)
        End Try
    End Sub

    'Requerido por el Diseñador de Windows Forms
    Private components As System.ComponentModel.IContainer

    'NOTA: el Diseñador de Windows Forms necesita el siguiente procedimiento
    'Se puede modificar usando el Diseñador de Windows Forms.  
    'No lo modifique con el editor de código.
    <System.Diagnostics.DebuggerStepThrough()> _
    Private Sub InitializeComponent()
        LblTitulo = New Label()
        LblCodigo = New Label()
        LblNombre = New Label()
        LblTipo = New Label()
        LblPrecioVenta = New Label()
        LblPrecioCompra = New Label()
        LblStock = New Label()
        LblStockMinimo = New Label()
        TxtCodigo = New TextBox()
        TxtNombre = New TextBox()
        CboTipo = New ComboBox()
        NumPrecioCompra = New NumericUpDown()
        NumStock = New NumericUpDown()
        NumStockMinimo = New NumericUpDown()
        NumPrecioVenta = New NumericUpDown()
        LblError = New Label()
        BtnGuardar = New Button()
        BtnCancelar = New Button()
        CType(NumPrecioCompra, ComponentModel.ISupportInitialize).BeginInit()
        CType(NumStock, ComponentModel.ISupportInitialize).BeginInit()
        CType(NumStockMinimo, ComponentModel.ISupportInitialize).BeginInit()
        CType(NumPrecioVenta, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' LblTitulo
        ' 
        LblTitulo.AutoSize = True
        LblTitulo.Font = New Font("Segoe UI", 13.8F, FontStyle.Bold, GraphicsUnit.Point, CByte(0))
        LblTitulo.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblTitulo.Location = New Point(30, 20)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Size = New Size(189, 31)
        LblTitulo.TabIndex = 0
        LblTitulo.Text = "Nuevo producto"
        ' 
        ' LblCodigo
        ' 
        LblCodigo.AutoSize = True
        LblCodigo.Location = New Point(30, 73)
        LblCodigo.Name = "LblCodigo"
        LblCodigo.Size = New Size(58, 20)
        LblCodigo.TabIndex = 1
        LblCodigo.Text = "Código"
        ' 
        ' LblNombre
        ' 
        LblNombre.AutoSize = True
        LblNombre.Location = New Point(30, 118)
        LblNombre.Name = "LblNombre"
        LblNombre.Size = New Size(64, 20)
        LblNombre.TabIndex = 2
        LblNombre.Text = "Nombre"
        ' 
        ' LblTipo
        ' 
        LblTipo.AutoSize = True
        LblTipo.Location = New Point(30, 163)
        LblTipo.Name = "LblTipo"
        LblTipo.Size = New Size(39, 20)
        LblTipo.TabIndex = 3
        LblTipo.Text = "Tipo"
        ' 
        ' LblPrecioVenta
        ' 
        LblPrecioVenta.AutoSize = True
        LblPrecioVenta.Location = New Point(30, 208)
        LblPrecioVenta.Name = "LblPrecioVenta"
        LblPrecioVenta.Size = New Size(90, 20)
        LblPrecioVenta.TabIndex = 4
        LblPrecioVenta.Text = "Precio venta"
        ' 
        ' LblPrecioCompra
        ' 
        LblPrecioCompra.AutoSize = True
        LblPrecioCompra.Location = New Point(30, 253)
        LblPrecioCompra.Name = "LblPrecioCompra"
        LblPrecioCompra.Size = New Size(105, 20)
        LblPrecioCompra.TabIndex = 5
        LblPrecioCompra.Text = "Precio compra"
        ' 
        ' LblStock
        ' 
        LblStock.AutoSize = True
        LblStock.Location = New Point(30, 298)
        LblStock.Name = "LblStock"
        LblStock.Size = New Size(89, 20)
        LblStock.TabIndex = 6
        LblStock.Text = "Stock actual"
        ' 
        ' LblStockMinimo
        ' 
        LblStockMinimo.AutoSize = True
        LblStockMinimo.Location = New Point(30, 343)
        LblStockMinimo.Name = "LblStockMinimo"
        LblStockMinimo.Size = New Size(100, 20)
        LblStockMinimo.TabIndex = 7
        LblStockMinimo.Text = "Stock mínimo"
        ' 
        ' TxtCodigo
        ' 
        TxtCodigo.Location = New Point(170, 70)
        TxtCodigo.Name = "TxtCodigo"
        TxtCodigo.Size = New Size(300, 27)
        TxtCodigo.TabIndex = 8
        ' 
        ' TxtNombre
        ' 
        TxtNombre.Location = New Point(170, 115)
        TxtNombre.Name = "TxtNombre"
        TxtNombre.Size = New Size(300, 27)
        TxtNombre.TabIndex = 9
        ' 
        ' CboTipo
        ' 
        CboTipo.FormattingEnabled = True
        CboTipo.Items.AddRange(New Object() {"Camisetas", "Pantalones", "Balones", "Calzado"})
        CboTipo.Location = New Point(170, 160)
        CboTipo.Name = "CboTipo"
        CboTipo.Size = New Size(300, 28)
        CboTipo.TabIndex = 10
        ' 
        ' NumPrecioCompra
        ' 
        NumPrecioCompra.DecimalPlaces = 2
        NumPrecioCompra.Location = New Point(170, 250)
        NumPrecioCompra.Maximum = New Decimal(New Integer() {100000, 0, 0, 0})
        NumPrecioCompra.Name = "NumPrecioCompra"
        NumPrecioCompra.Size = New Size(150, 27)
        NumPrecioCompra.TabIndex = 12
        NumPrecioCompra.TextAlign = HorizontalAlignment.Right
        ' 
        ' NumStock
        ' 
        NumStock.Location = New Point(170, 295)
        NumStock.Maximum = New Decimal(New Integer() {100000, 0, 0, 0})
        NumStock.Name = "NumStock"
        NumStock.Size = New Size(150, 27)
        NumStock.TabIndex = 13
        NumStock.TextAlign = HorizontalAlignment.Right
        ' 
        ' NumStockMinimo
        ' 
        NumStockMinimo.Location = New Point(170, 340)
        NumStockMinimo.Maximum = New Decimal(New Integer() {100000, 0, 0, 0})
        NumStockMinimo.Name = "NumStockMinimo"
        NumStockMinimo.Size = New Size(150, 27)
        NumStockMinimo.TabIndex = 14
        NumStockMinimo.TextAlign = HorizontalAlignment.Right
        ' 
        ' NumPrecioVenta
        ' 
        NumPrecioVenta.DecimalPlaces = 2
        NumPrecioVenta.Location = New Point(170, 205)
        NumPrecioVenta.Maximum = New Decimal(New Integer() {100000, 0, 0, 0})
        NumPrecioVenta.Name = "NumPrecioVenta"
        NumPrecioVenta.Size = New Size(150, 27)
        NumPrecioVenta.TabIndex = 11
        NumPrecioVenta.TextAlign = HorizontalAlignment.Right
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.Red
        LblError.Location = New Point(30, 385)
        LblError.Name = "LblError"
        LblError.Size = New Size(440, 40)
        LblError.TabIndex = 15
        ' 
        ' BtnGuardar
        ' 
        BtnGuardar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGuardar.Cursor = Cursors.Hand
        BtnGuardar.FlatAppearance.BorderSize = 0
        BtnGuardar.FlatStyle = FlatStyle.Flat
        BtnGuardar.ForeColor = Color.White
        BtnGuardar.Location = New Point(170, 435)
        BtnGuardar.Name = "BtnGuardar"
        BtnGuardar.Size = New Size(140, 38)
        BtnGuardar.TabIndex = 16
        BtnGuardar.Text = "Guardar"
        BtnGuardar.UseVisualStyleBackColor = False
        ' 
        ' BtnCancelar
        ' 
        BtnCancelar.Cursor = Cursors.Hand
        BtnCancelar.FlatStyle = FlatStyle.Flat
        BtnCancelar.Location = New Point(330, 435)
        BtnCancelar.Name = "BtnCancelar"
        BtnCancelar.Size = New Size(140, 38)
        BtnCancelar.TabIndex = 17
        BtnCancelar.Text = "Cancelar"
        BtnCancelar.UseVisualStyleBackColor = True
        ' 
        ' FrmProducto
        ' 
        AcceptButton = BtnGuardar
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        CancelButton = BtnCancelar
        ClientSize = New Size(502, 493)
        Controls.Add(BtnCancelar)
        Controls.Add(BtnGuardar)
        Controls.Add(LblError)
        Controls.Add(NumPrecioVenta)
        Controls.Add(NumStockMinimo)
        Controls.Add(NumStock)
        Controls.Add(NumPrecioCompra)
        Controls.Add(CboTipo)
        Controls.Add(TxtNombre)
        Controls.Add(TxtCodigo)
        Controls.Add(LblStockMinimo)
        Controls.Add(LblStock)
        Controls.Add(LblPrecioCompra)
        Controls.Add(LblPrecioVenta)
        Controls.Add(LblTipo)
        Controls.Add(LblNombre)
        Controls.Add(LblCodigo)
        Controls.Add(LblTitulo)
        FormBorderStyle = FormBorderStyle.FixedDialog
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmProducto"
        StartPosition = FormStartPosition.CenterParent
        Text = "Producto"
        CType(NumPrecioCompra, ComponentModel.ISupportInitialize).EndInit()
        CType(NumStock, ComponentModel.ISupportInitialize).EndInit()
        CType(NumStockMinimo, ComponentModel.ISupportInitialize).EndInit()
        CType(NumPrecioVenta, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
        PerformLayout()
    End Sub

    Friend WithEvents LblTitulo As Label
    Friend WithEvents LblCodigo As Label
    Friend WithEvents LblNombre As Label
    Friend WithEvents LblTipo As Label
    Friend WithEvents LblPrecioVenta As Label
    Friend WithEvents LblPrecioCompra As Label
    Friend WithEvents LblStock As Label
    Friend WithEvents LblStockMinimo As Label
    Friend WithEvents TxtCodigo As TextBox
    Friend WithEvents TxtNombre As TextBox
    Friend WithEvents CboTipo As ComboBox
    Friend WithEvents NumPrecioCompra As NumericUpDown
    Friend WithEvents NumStock As NumericUpDown
    Friend WithEvents NumStockMinimo As NumericUpDown
    Friend WithEvents NumPrecioVenta As NumericUpDown
    Friend WithEvents LblError As Label
    Friend WithEvents BtnGuardar As Button
    Friend WithEvents BtnCancelar As Button
End Class
