<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()>
Partial Class FrmPresupuesto
    Inherits System.Windows.Forms.Form

    Private components As System.ComponentModel.IContainer

    <System.Diagnostics.DebuggerNonUserCode()>
    Protected Overrides Sub Dispose(disposing As Boolean)
        Try
            If disposing AndAlso components IsNot Nothing Then components.Dispose()
        Finally
            MyBase.Dispose(disposing)
        End Try
    End Sub

    <System.Diagnostics.DebuggerStepThrough()>
    Private Sub InitializeComponent()
        PnlCabecera = New Panel()
        LblEstado = New Label()
        BtnConfirmar = New Button()
        BtnCancelarDocumento = New Button()
        BtnInforme = New Button()
        LblClienteTitulo = New Label()
        LblOportunidadTitulo = New Label()
        LblFechaTitulo = New Label()
        LblFecha = New Label()
        LblLineasTitulo = New Label()
        LblProductoTitulo = New Label()
        LblCantidadTitulo = New Label()
        LblPrecioTitulo = New Label()
        LblIvaTitulo = New Label()
        CboCliente = New ComboBox()
        CboOportunidad = New ComboBox()
        CboProducto = New ComboBox()
        CboIva = New ComboBox()
        NumCantidad = New NumericUpDown()
        NumPrecio = New NumericUpDown()
        BtnAnadirLinea = New Button()
        BtnQuitarLinea = New Button()
        BtnGuardar = New Button()
        BtnCancelar = New Button()
        DgvLineas = New DataGridView()
        LblBase = New Label()
        LblIva = New Label()
        LblTotal = New Label()
        LblError = New Label()
        LblValidezTitulo = New Label()
        DtpValidez = New DateTimePicker()
        PnlCabecera.SuspendLayout()
        CType(NumCantidad, ComponentModel.ISupportInitialize).BeginInit()
        CType(NumPrecio, ComponentModel.ISupportInitialize).BeginInit()
        CType(DgvLineas, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlCabecera
        ' 
        PnlCabecera.BackColor = Color.WhiteSmoke
        PnlCabecera.Controls.Add(LblEstado)
        PnlCabecera.Controls.Add(BtnConfirmar)
        PnlCabecera.Controls.Add(BtnCancelarDocumento)
        PnlCabecera.Controls.Add(BtnInforme)
        PnlCabecera.Dock = DockStyle.Top
        PnlCabecera.Location = New Point(0, 0)
        PnlCabecera.Margin = New Padding(4, 4, 4, 4)
        PnlCabecera.Name = "PnlCabecera"
        PnlCabecera.Size = New Size(1128, 62)
        PnlCabecera.TabIndex = 15
        ' 
        ' LblEstado
        ' 
        LblEstado.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblEstado.Font = New Font("Segoe UI", 10F, FontStyle.Bold)
        LblEstado.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblEstado.Location = New Point(750, 18)
        LblEstado.Margin = New Padding(4, 0, 4, 0)
        LblEstado.Name = "LblEstado"
        LblEstado.Size = New Size(350, 31)
        LblEstado.TabIndex = 0
        LblEstado.Text = "Presupuesto · Borrador"
        LblEstado.TextAlign = ContentAlignment.MiddleRight
        ' 
        ' BtnConfirmar
        ' 
        BtnConfirmar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnConfirmar.Cursor = Cursors.Hand
        BtnConfirmar.FlatAppearance.BorderSize = 0
        BtnConfirmar.FlatStyle = FlatStyle.Flat
        BtnConfirmar.ForeColor = Color.White
        BtnConfirmar.Location = New Point(19, 11)
        BtnConfirmar.Margin = New Padding(4, 4, 4, 4)
        BtnConfirmar.Name = "BtnConfirmar"
        BtnConfirmar.Size = New Size(162, 40)
        BtnConfirmar.TabIndex = 1
        BtnConfirmar.Text = "Confirmar"
        BtnConfirmar.UseVisualStyleBackColor = False
        ' 
        ' BtnCancelarDocumento
        ' 
        BtnCancelarDocumento.BackColor = Color.White
        BtnCancelarDocumento.Cursor = Cursors.Hand
        BtnCancelarDocumento.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelarDocumento.FlatStyle = FlatStyle.Flat
        BtnCancelarDocumento.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelarDocumento.Location = New Point(194, 11)
        BtnCancelarDocumento.Margin = New Padding(4, 4, 4, 4)
        BtnCancelarDocumento.Name = "BtnCancelarDocumento"
        BtnCancelarDocumento.Size = New Size(238, 40)
        BtnCancelarDocumento.TabIndex = 2
        BtnCancelarDocumento.Text = "Cancelar presupuesto"
        BtnCancelarDocumento.UseVisualStyleBackColor = False
        '
        ' BtnInforme
        '
        BtnInforme.BackColor = Color.White
        BtnInforme.Cursor = Cursors.Hand
        BtnInforme.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnInforme.FlatAppearance.BorderSize = 1
        BtnInforme.FlatStyle = FlatStyle.Flat
        BtnInforme.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnInforme.Location = New Point(444, 11)
        BtnInforme.Margin = New Padding(4, 4, 4, 4)
        BtnInforme.Name = "BtnInforme"
        BtnInforme.Size = New Size(163, 40)
        BtnInforme.TabIndex = 3
        BtnInforme.Text = "Documento"
        BtnInforme.UseVisualStyleBackColor = False
        BtnInforme.Visible = False
        ' 
        ' LblClienteTitulo
        ' 
        LblClienteTitulo.AutoSize = True
        LblClienteTitulo.Location = New Point(25, 88)
        LblClienteTitulo.Margin = New Padding(4, 0, 4, 0)
        LblClienteTitulo.Name = "LblClienteTitulo"
        LblClienteTitulo.Size = New Size(75, 23)
        LblClienteTitulo.TabIndex = 0
        LblClienteTitulo.Text = "Cliente *"
        ' 
        ' LblOportunidadTitulo
        ' 
        LblOportunidadTitulo.AutoSize = True
        LblOportunidadTitulo.Location = New Point(425, 88)
        LblOportunidadTitulo.Margin = New Padding(4, 0, 4, 0)
        LblOportunidadTitulo.Name = "LblOportunidadTitulo"
        LblOportunidadTitulo.Size = New Size(108, 23)
        LblOportunidadTitulo.TabIndex = 1
        LblOportunidadTitulo.Text = "Oportunidad"
        ' 
        ' LblFechaTitulo
        ' 
        LblFechaTitulo.AutoSize = True
        LblFechaTitulo.Location = New Point(825, 88)
        LblFechaTitulo.Margin = New Padding(4, 0, 4, 0)
        LblFechaTitulo.Name = "LblFechaTitulo"
        LblFechaTitulo.Size = New Size(54, 23)
        LblFechaTitulo.TabIndex = 2
        LblFechaTitulo.Text = "Fecha"
        ' 
        ' LblFecha
        ' 
        LblFecha.AutoSize = True
        LblFecha.Location = New Point(825, 120)
        LblFecha.Margin = New Padding(4, 0, 4, 0)
        LblFecha.Name = "LblFecha"
        LblFecha.Size = New Size(17, 23)
        LblFecha.TabIndex = 3
        LblFecha.Text = "-"
        ' 
        ' LblLineasTitulo
        ' 
        LblLineasTitulo.AutoSize = True
        LblLineasTitulo.Font = New Font("Segoe UI", 11F, FontStyle.Bold)
        LblLineasTitulo.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblLineasTitulo.Location = New Point(25, 175)
        LblLineasTitulo.Margin = New Padding(4, 0, 4, 0)
        LblLineasTitulo.Name = "LblLineasTitulo"
        LblLineasTitulo.Size = New Size(67, 25)
        LblLineasTitulo.TabIndex = 4
        LblLineasTitulo.Text = "Líneas"
        ' 
        ' LblProductoTitulo
        ' 
        LblProductoTitulo.AutoSize = True
        LblProductoTitulo.Location = New Point(25, 212)
        LblProductoTitulo.Margin = New Padding(4, 0, 4, 0)
        LblProductoTitulo.Name = "LblProductoTitulo"
        LblProductoTitulo.Size = New Size(80, 23)
        LblProductoTitulo.TabIndex = 5
        LblProductoTitulo.Text = "Producto"
        ' 
        ' LblCantidadTitulo
        ' 
        LblCantidadTitulo.AutoSize = True
        LblCantidadTitulo.Location = New Point(388, 212)
        LblCantidadTitulo.Margin = New Padding(4, 0, 4, 0)
        LblCantidadTitulo.Name = "LblCantidadTitulo"
        LblCantidadTitulo.Size = New Size(79, 23)
        LblCantidadTitulo.TabIndex = 6
        LblCantidadTitulo.Text = "Cantidad"
        ' 
        ' LblPrecioTitulo
        ' 
        LblPrecioTitulo.AutoSize = True
        LblPrecioTitulo.Location = New Point(512, 212)
        LblPrecioTitulo.Margin = New Padding(4, 0, 4, 0)
        LblPrecioTitulo.Name = "LblPrecioTitulo"
        LblPrecioTitulo.Size = New Size(81, 23)
        LblPrecioTitulo.TabIndex = 7
        LblPrecioTitulo.Text = "Precio (€)"
        ' 
        ' LblIvaTitulo
        ' 
        LblIvaTitulo.AutoSize = True
        LblIvaTitulo.Location = New Point(662, 212)
        LblIvaTitulo.Margin = New Padding(4, 0, 4, 0)
        LblIvaTitulo.Name = "LblIvaTitulo"
        LblIvaTitulo.Size = New Size(55, 23)
        LblIvaTitulo.TabIndex = 8
        LblIvaTitulo.Text = "IVA %"
        ' 
        ' CboCliente
        ' 
        CboCliente.DropDownStyle = ComboBoxStyle.DropDownList
        CboCliente.Location = New Point(25, 115)
        CboCliente.Margin = New Padding(4, 4, 4, 4)
        CboCliente.Name = "CboCliente"
        CboCliente.AccessibleName = "Cliente"
        CboCliente.Size = New Size(374, 31)
        CboCliente.TabIndex = 0
        ' 
        ' CboOportunidad
        ' 
        CboOportunidad.DropDownStyle = ComboBoxStyle.DropDownList
        CboOportunidad.Location = New Point(425, 115)
        CboOportunidad.Margin = New Padding(4, 4, 4, 4)
        CboOportunidad.Name = "CboOportunidad"
        CboOportunidad.AccessibleName = "Oportunidad"
        CboOportunidad.Size = New Size(374, 31)
        CboOportunidad.TabIndex = 1
        ' 
        ' CboProducto
        ' 
        CboProducto.DropDownStyle = ComboBoxStyle.DropDownList
        CboProducto.Location = New Point(25, 240)
        CboProducto.Margin = New Padding(4, 4, 4, 4)
        CboProducto.Name = "CboProducto"
        CboProducto.AccessibleName = "Producto"
        CboProducto.Size = New Size(349, 31)
        CboProducto.TabIndex = 3
        ' 
        ' CboIva
        ' 
        CboIva.DropDownStyle = ComboBoxStyle.DropDownList
        CboIva.Location = New Point(662, 240)
        CboIva.Margin = New Padding(4, 4, 4, 4)
        CboIva.Name = "CboIva"
        CboIva.AccessibleName = "IVA"
        CboIva.Size = New Size(99, 31)
        CboIva.TabIndex = 6
        ' 
        ' NumCantidad
        ' 
        NumCantidad.Location = New Point(388, 240)
        NumCantidad.Margin = New Padding(4, 4, 4, 4)
        NumCantidad.Maximum = New Decimal(New Integer() {100000, 0, 0, 0})
        NumCantidad.Minimum = New Decimal(New Integer() {1, 0, 0, 0})
        NumCantidad.Name = "NumCantidad"
        NumCantidad.AccessibleName = "Cantidad"
        NumCantidad.Size = New Size(112, 30)
        NumCantidad.TabIndex = 4
        NumCantidad.Value = New Decimal(New Integer() {1, 0, 0, 0})
        ' 
        ' NumPrecio
        ' 
        NumPrecio.DecimalPlaces = 2
        NumPrecio.Location = New Point(512, 240)
        NumPrecio.Margin = New Padding(4, 4, 4, 4)
        NumPrecio.Maximum = New Decimal(New Integer() {100000, 0, 0, 0})
        NumPrecio.Name = "NumPrecio"
        NumPrecio.AccessibleName = "Precio unitario"
        NumPrecio.Size = New Size(138, 30)
        NumPrecio.TabIndex = 5
        ' 
        ' BtnAnadirLinea
        ' 
        BtnAnadirLinea.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnAnadirLinea.Cursor = Cursors.Hand
        BtnAnadirLinea.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnAnadirLinea.FlatAppearance.BorderSize = 0
        BtnAnadirLinea.FlatStyle = FlatStyle.Flat
        BtnAnadirLinea.ForeColor = Color.White
        BtnAnadirLinea.Location = New Point(775, 238)
        BtnAnadirLinea.Margin = New Padding(4, 4, 4, 4)
        BtnAnadirLinea.Name = "BtnAnadirLinea"
        BtnAnadirLinea.Size = New Size(175, 42)
        BtnAnadirLinea.TabIndex = 7
        BtnAnadirLinea.Text = "Añadir línea"
        BtnAnadirLinea.UseVisualStyleBackColor = False
        ' 
        ' BtnQuitarLinea
        ' 
        BtnQuitarLinea.BackColor = Color.White
        BtnQuitarLinea.Cursor = Cursors.Hand
        BtnQuitarLinea.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnQuitarLinea.FlatStyle = FlatStyle.Flat
        BtnQuitarLinea.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnQuitarLinea.Location = New Point(962, 238)
        BtnQuitarLinea.Margin = New Padding(4, 4, 4, 4)
        BtnQuitarLinea.Name = "BtnQuitarLinea"
        BtnQuitarLinea.Size = New Size(138, 42)
        BtnQuitarLinea.TabIndex = 8
        BtnQuitarLinea.Text = "Quitar línea"
        BtnQuitarLinea.UseVisualStyleBackColor = False
        ' 
        ' BtnGuardar
        ' 
        BtnGuardar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGuardar.Cursor = Cursors.Hand
        BtnGuardar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGuardar.FlatAppearance.BorderSize = 0
        BtnGuardar.FlatStyle = FlatStyle.Flat
        BtnGuardar.ForeColor = Color.White
        BtnGuardar.Location = New Point(25, 675)
        BtnGuardar.Margin = New Padding(4, 4, 4, 4)
        BtnGuardar.Name = "BtnGuardar"
        BtnGuardar.Size = New Size(181, 44)
        BtnGuardar.TabIndex = 10
        BtnGuardar.Text = "Guardar"
        BtnGuardar.UseVisualStyleBackColor = False
        ' 
        ' BtnCancelar
        ' 
        BtnCancelar.BackColor = Color.White
        BtnCancelar.Cursor = Cursors.Hand
        BtnCancelar.DialogResult = DialogResult.Cancel
        BtnCancelar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelar.FlatStyle = FlatStyle.Flat
        BtnCancelar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelar.Location = New Point(219, 675)
        BtnCancelar.Margin = New Padding(4, 4, 4, 4)
        BtnCancelar.Name = "BtnCancelar"
        BtnCancelar.Size = New Size(181, 44)
        BtnCancelar.TabIndex = 11
        BtnCancelar.Text = "Cancelar"
        BtnCancelar.UseVisualStyleBackColor = False
        ' 
        ' DgvLineas
        ' 
        DgvLineas.AllowUserToAddRows = False
        DgvLineas.AllowUserToDeleteRows = False
        DgvLineas.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvLineas.BackgroundColor = Color.White
        DgvLineas.ColumnHeadersHeight = 29
        DgvLineas.Location = New Point(25, 300)
        DgvLineas.Margin = New Padding(4, 4, 4, 4)
        DgvLineas.MultiSelect = False
        DgvLineas.Name = "DgvLineas"
        DgvLineas.AccessibleName = "Líneas del presupuesto"
        DgvLineas.ReadOnly = True
        DgvLineas.RowHeadersVisible = False
        DgvLineas.RowHeadersWidth = 51
        DgvLineas.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvLineas.Size = New Size(1075, 250)
        DgvLineas.TabIndex = 9
        ' 
        ' LblBase
        ' 
        LblBase.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblBase.Location = New Point(725, 562)
        LblBase.Margin = New Padding(4, 0, 4, 0)
        LblBase.Name = "LblBase"
        LblBase.Size = New Size(375, 31)
        LblBase.TabIndex = 11
        LblBase.Text = "Base imponible: 0,00 €"
        LblBase.TextAlign = ContentAlignment.MiddleRight
        ' 
        ' LblIva
        ' 
        LblIva.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblIva.Location = New Point(725, 594)
        LblIva.Margin = New Padding(4, 0, 4, 0)
        LblIva.Name = "LblIva"
        LblIva.Size = New Size(375, 31)
        LblIva.TabIndex = 12
        LblIva.Text = "IVA: 0,00 €"
        LblIva.TextAlign = ContentAlignment.MiddleRight
        ' 
        ' LblTotal
        ' 
        LblTotal.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblTotal.Font = New Font("Segoe UI", 12F, FontStyle.Bold)
        LblTotal.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblTotal.Location = New Point(725, 628)
        LblTotal.Margin = New Padding(4, 0, 4, 0)
        LblTotal.Name = "LblTotal"
        LblTotal.Size = New Size(375, 38)
        LblTotal.TabIndex = 13
        LblTotal.Text = "Total: 0,00 €"
        LblTotal.TextAlign = ContentAlignment.MiddleRight
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.Red
        LblError.Location = New Point(25, 562)
        LblError.Margin = New Padding(4, 0, 4, 0)
        LblError.Name = "LblError"
        LblError.Size = New Size(625, 50)
        LblError.TabIndex = 14
        ' 
        ' LblValidezTitulo
        ' 
        LblValidezTitulo.AutoSize = True
        LblValidezTitulo.Location = New Point(950, 88)
        LblValidezTitulo.Name = "LblValidezTitulo"
        LblValidezTitulo.Size = New Size(103, 23)
        LblValidezTitulo.TabIndex = 3
        LblValidezTitulo.Text = "Válido hasta"
        ' 
        ' DtpValidez
        ' 
        DtpValidez.AccessibleName = "Válido hasta"
        DtpValidez.Format = DateTimePickerFormat.Short
        DtpValidez.Location = New Point(950, 115)
        DtpValidez.Name = "DtpValidez"
        DtpValidez.Size = New Size(150, 30)
        DtpValidez.TabIndex = 2
        ' 
        ' FrmPresupuesto
        ' 
        AcceptButton = BtnGuardar
        AutoScaleDimensions = New SizeF(120F, 120F)
        AutoScaleMode = AutoScaleMode.Dpi
        BackColor = Color.White
        CancelButton = BtnCancelar
        ClientSize = New Size(1128, 751)
        Controls.Add(DtpValidez)
        Controls.Add(LblValidezTitulo)
        Controls.Add(LblClienteTitulo)
        Controls.Add(LblOportunidadTitulo)
        Controls.Add(LblFechaTitulo)
        Controls.Add(LblFecha)
        Controls.Add(LblLineasTitulo)
        Controls.Add(LblProductoTitulo)
        Controls.Add(LblCantidadTitulo)
        Controls.Add(LblPrecioTitulo)
        Controls.Add(LblIvaTitulo)
        Controls.Add(CboCliente)
        Controls.Add(CboOportunidad)
        Controls.Add(CboProducto)
        Controls.Add(CboIva)
        Controls.Add(NumCantidad)
        Controls.Add(NumPrecio)
        Controls.Add(BtnAnadirLinea)
        Controls.Add(BtnQuitarLinea)
        Controls.Add(BtnGuardar)
        Controls.Add(BtnCancelar)
        Controls.Add(DgvLineas)
        Controls.Add(LblBase)
        Controls.Add(LblIva)
        Controls.Add(LblTotal)
        Controls.Add(LblError)
        Controls.Add(PnlCabecera)
        Font = New Font("Segoe UI", 10F)
        FormBorderStyle = FormBorderStyle.FixedDialog
        Margin = New Padding(4, 4, 4, 4)
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmPresupuesto"
        StartPosition = FormStartPosition.CenterParent
        Text = "Presupuesto"
        PnlCabecera.ResumeLayout(False)
        CType(NumCantidad, ComponentModel.ISupportInitialize).EndInit()
        CType(NumPrecio, ComponentModel.ISupportInitialize).EndInit()
        CType(DgvLineas, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
        PerformLayout()
    End Sub

    Friend WithEvents PnlCabecera As Panel
    Friend WithEvents LblEstado As Label
    Friend WithEvents BtnConfirmar As Button
    Friend WithEvents BtnCancelarDocumento As Button
    Friend WithEvents BtnInforme As Button
    Friend WithEvents LblClienteTitulo As Label
    Friend WithEvents LblOportunidadTitulo As Label
    Friend WithEvents LblFechaTitulo As Label
    Friend WithEvents LblFecha As Label
    Friend WithEvents LblLineasTitulo As Label
    Friend WithEvents LblProductoTitulo As Label
    Friend WithEvents LblCantidadTitulo As Label
    Friend WithEvents LblPrecioTitulo As Label
    Friend WithEvents LblIvaTitulo As Label
    Friend WithEvents CboCliente As ComboBox
    Friend WithEvents CboOportunidad As ComboBox
    Friend WithEvents CboProducto As ComboBox
    Friend WithEvents CboIva As ComboBox
    Friend WithEvents NumCantidad As NumericUpDown
    Friend WithEvents NumPrecio As NumericUpDown
    Friend WithEvents BtnAnadirLinea As Button
    Friend WithEvents BtnQuitarLinea As Button
    Friend WithEvents BtnGuardar As Button
    Friend WithEvents BtnCancelar As Button
    Friend WithEvents DgvLineas As DataGridView
    Friend WithEvents LblBase As Label
    Friend WithEvents LblIva As Label
    Friend WithEvents LblTotal As Label
    Friend WithEvents LblError As Label
    Friend WithEvents LblValidezTitulo As Label
    Friend WithEvents DtpValidez As DateTimePicker
End Class
