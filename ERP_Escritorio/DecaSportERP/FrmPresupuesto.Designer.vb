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
        PnlCabecera.SuspendLayout()
        CType(NumCantidad, System.ComponentModel.ISupportInitialize).BeginInit()
        CType(NumPrecio, System.ComponentModel.ISupportInitialize).BeginInit()
        CType(DgvLineas, System.ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        Font = New Font("Segoe UI", 10.0F)

        ' PnlCabecera
        PnlCabecera.Name = "PnlCabecera"
        PnlCabecera.Location = New Point(0, 0)
        PnlCabecera.Size = New Size(902, 50)
        PnlCabecera.Dock = DockStyle.Top
        PnlCabecera.BackColor = Color.WhiteSmoke

        ' LblEstado
        LblEstado.Name = "LblEstado"
        LblEstado.Location = New Point(600, 14)
        LblEstado.Size = New Size(280, 25)
        LblEstado.Text = "Presupuesto · Borrador"
        LblEstado.TextAlign = ContentAlignment.MiddleRight
        LblEstado.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblEstado.Font = New Font("Segoe UI", 10.0F, FontStyle.Bold)
        LblEstado.ForeColor = Color.FromArgb(113, 75, 103)

        ' BtnConfirmar
        BtnConfirmar.Name = "BtnConfirmar"
        BtnConfirmar.Text = "Confirmar"
        BtnConfirmar.Location = New Point(15, 9)
        BtnConfirmar.Size = New Size(130, 32)
        BtnConfirmar.BackColor = Color.FromArgb(113, 75, 103)
        BtnConfirmar.ForeColor = Color.White
        BtnConfirmar.FlatStyle = FlatStyle.Flat
        BtnConfirmar.FlatAppearance.BorderSize = 0
        BtnConfirmar.Cursor = Cursors.Hand
        BtnConfirmar.UseVisualStyleBackColor = False

        ' BtnCancelarDocumento
        BtnCancelarDocumento.Name = "BtnCancelarDocumento"
        BtnCancelarDocumento.Text = "Cancelar presupuesto"
        BtnCancelarDocumento.Location = New Point(155, 9)
        BtnCancelarDocumento.Size = New Size(190, 32)
        BtnCancelarDocumento.BackColor = Color.White
        BtnCancelarDocumento.ForeColor = Color.FromArgb(113, 75, 103)
        BtnCancelarDocumento.FlatStyle = FlatStyle.Flat
        BtnCancelarDocumento.FlatAppearance.BorderSize = 1
        BtnCancelarDocumento.FlatAppearance.BorderColor = Color.FromArgb(113, 75, 103)
        BtnCancelarDocumento.Cursor = Cursors.Hand
        BtnCancelarDocumento.UseVisualStyleBackColor = False

        ' LblClienteTitulo
        LblClienteTitulo.Name = "LblClienteTitulo"
        LblClienteTitulo.Location = New Point(20, 70)
        LblClienteTitulo.Text = "Cliente *"
        LblClienteTitulo.AutoSize = True

        ' LblOportunidadTitulo
        LblOportunidadTitulo.Name = "LblOportunidadTitulo"
        LblOportunidadTitulo.Location = New Point(340, 70)
        LblOportunidadTitulo.Text = "Oportunidad"
        LblOportunidadTitulo.AutoSize = True

        ' LblFechaTitulo
        LblFechaTitulo.Name = "LblFechaTitulo"
        LblFechaTitulo.Location = New Point(660, 70)
        LblFechaTitulo.Text = "Fecha"
        LblFechaTitulo.AutoSize = True

        ' LblFecha
        LblFecha.Name = "LblFecha"
        LblFecha.Location = New Point(660, 96)
        LblFecha.Text = "-"
        LblFecha.AutoSize = True

        ' LblLineasTitulo
        LblLineasTitulo.Name = "LblLineasTitulo"
        LblLineasTitulo.Location = New Point(20, 140)
        LblLineasTitulo.Text = "Líneas"
        LblLineasTitulo.AutoSize = True
        LblLineasTitulo.Font = New Font("Segoe UI", 11.0F, FontStyle.Bold)
        LblLineasTitulo.ForeColor = Color.FromArgb(113, 75, 103)

        ' LblProductoTitulo
        LblProductoTitulo.Name = "LblProductoTitulo"
        LblProductoTitulo.Location = New Point(20, 170)
        LblProductoTitulo.Text = "Producto"
        LblProductoTitulo.AutoSize = True

        ' LblCantidadTitulo
        LblCantidadTitulo.Name = "LblCantidadTitulo"
        LblCantidadTitulo.Location = New Point(310, 170)
        LblCantidadTitulo.Text = "Cantidad"
        LblCantidadTitulo.AutoSize = True

        ' LblPrecioTitulo
        LblPrecioTitulo.Name = "LblPrecioTitulo"
        LblPrecioTitulo.Location = New Point(410, 170)
        LblPrecioTitulo.Text = "Precio (€)"
        LblPrecioTitulo.AutoSize = True

        ' LblIvaTitulo
        LblIvaTitulo.Name = "LblIvaTitulo"
        LblIvaTitulo.Location = New Point(530, 170)
        LblIvaTitulo.Text = "IVA %"
        LblIvaTitulo.AutoSize = True

        ' CboCliente
        CboCliente.Name = "CboCliente"
        CboCliente.Location = New Point(20, 92)
        CboCliente.Size = New Size(300, 31)
        CboCliente.DropDownStyle = ComboBoxStyle.DropDownList
        CboCliente.TabIndex = 0

        ' CboOportunidad
        CboOportunidad.Name = "CboOportunidad"
        CboOportunidad.Location = New Point(340, 92)
        CboOportunidad.Size = New Size(300, 31)
        CboOportunidad.DropDownStyle = ComboBoxStyle.DropDownList
        CboOportunidad.TabIndex = 1

        ' CboProducto
        CboProducto.Name = "CboProducto"
        CboProducto.Location = New Point(20, 192)
        CboProducto.Size = New Size(280, 31)
        CboProducto.DropDownStyle = ComboBoxStyle.DropDownList
        CboProducto.TabIndex = 2

        ' CboIva
        CboIva.Name = "CboIva"
        CboIva.Location = New Point(530, 192)
        CboIva.Size = New Size(80, 31)
        CboIva.DropDownStyle = ComboBoxStyle.DropDownList
        CboIva.TabIndex = 5

        ' NumCantidad
        NumCantidad.Name = "NumCantidad"
        NumCantidad.Location = New Point(310, 192)
        NumCantidad.Size = New Size(90, 30)
        NumCantidad.Minimum = 1D
        NumCantidad.Maximum = 100000D
        NumCantidad.Value = 1D
        NumCantidad.TabIndex = 3

        ' NumPrecio
        NumPrecio.Name = "NumPrecio"
        NumPrecio.Location = New Point(410, 192)
        NumPrecio.Size = New Size(110, 30)
        NumPrecio.Maximum = 100000D
        NumPrecio.DecimalPlaces = 2
        NumPrecio.TabIndex = 4

        ' BtnAnadirLinea
        BtnAnadirLinea.Name = "BtnAnadirLinea"
        BtnAnadirLinea.Location = New Point(620, 190)
        BtnAnadirLinea.Size = New Size(140, 34)
        BtnAnadirLinea.Text = "Añadir línea"
        BtnAnadirLinea.TabIndex = 6
        BtnAnadirLinea.BackColor = Color.FromArgb(113, 75, 103)
        BtnAnadirLinea.ForeColor = Color.White
        BtnAnadirLinea.FlatStyle = FlatStyle.Flat
        BtnAnadirLinea.FlatAppearance.BorderSize = 0
        BtnAnadirLinea.FlatAppearance.BorderColor = Color.FromArgb(113, 75, 103)
        BtnAnadirLinea.Cursor = Cursors.Hand
        BtnAnadirLinea.UseVisualStyleBackColor = False

        ' BtnQuitarLinea
        BtnQuitarLinea.Name = "BtnQuitarLinea"
        BtnQuitarLinea.Location = New Point(770, 190)
        BtnQuitarLinea.Size = New Size(110, 34)
        BtnQuitarLinea.Text = "Quitar línea"
        BtnQuitarLinea.TabIndex = 7
        BtnQuitarLinea.BackColor = Color.White
        BtnQuitarLinea.ForeColor = Color.FromArgb(113, 75, 103)
        BtnQuitarLinea.FlatStyle = FlatStyle.Flat
        BtnQuitarLinea.FlatAppearance.BorderSize = 1
        BtnQuitarLinea.FlatAppearance.BorderColor = Color.FromArgb(113, 75, 103)
        BtnQuitarLinea.Cursor = Cursors.Hand
        BtnQuitarLinea.UseVisualStyleBackColor = False

        ' BtnGuardar
        BtnGuardar.Name = "BtnGuardar"
        BtnGuardar.Location = New Point(20, 540)
        BtnGuardar.Size = New Size(145, 35)
        BtnGuardar.Text = "Guardar"
        BtnGuardar.TabIndex = 9
        BtnGuardar.BackColor = Color.FromArgb(113, 75, 103)
        BtnGuardar.ForeColor = Color.White
        BtnGuardar.FlatStyle = FlatStyle.Flat
        BtnGuardar.FlatAppearance.BorderSize = 0
        BtnGuardar.FlatAppearance.BorderColor = Color.FromArgb(113, 75, 103)
        BtnGuardar.Cursor = Cursors.Hand
        BtnGuardar.UseVisualStyleBackColor = False

        ' BtnCancelar
        BtnCancelar.Name = "BtnCancelar"
        BtnCancelar.Location = New Point(175, 540)
        BtnCancelar.Size = New Size(145, 35)
        BtnCancelar.Text = "Cancelar"
        BtnCancelar.TabIndex = 10
        BtnCancelar.BackColor = Color.White
        BtnCancelar.ForeColor = Color.FromArgb(113, 75, 103)
        BtnCancelar.FlatStyle = FlatStyle.Flat
        BtnCancelar.FlatAppearance.BorderSize = 1
        BtnCancelar.FlatAppearance.BorderColor = Color.FromArgb(113, 75, 103)
        BtnCancelar.Cursor = Cursors.Hand
        BtnCancelar.UseVisualStyleBackColor = False
        BtnCancelar.DialogResult = DialogResult.Cancel

        ' DgvLineas
        DgvLineas.Name = "DgvLineas"
        DgvLineas.Location = New Point(20, 240)
        DgvLineas.Size = New Size(860, 200)
        DgvLineas.AllowUserToAddRows = False
        DgvLineas.AllowUserToDeleteRows = False
        DgvLineas.ReadOnly = True
        DgvLineas.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvLineas.MultiSelect = False
        DgvLineas.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvLineas.BackgroundColor = Color.White
        DgvLineas.RowHeadersVisible = False
        DgvLineas.TabIndex = 8

        ' LblBase
        LblBase.Name = "LblBase"
        LblBase.Location = New Point(580, 450)
        LblBase.Size = New Size(300, 25)
        LblBase.Text = "Base imponible: 0,00 €"
        LblBase.TextAlign = ContentAlignment.MiddleRight
        LblBase.Anchor = AnchorStyles.Top Or AnchorStyles.Right

        ' LblIva
        LblIva.Name = "LblIva"
        LblIva.Location = New Point(580, 475)
        LblIva.Size = New Size(300, 25)
        LblIva.Text = "IVA: 0,00 €"
        LblIva.TextAlign = ContentAlignment.MiddleRight
        LblIva.Anchor = AnchorStyles.Top Or AnchorStyles.Right

        ' LblTotal
        LblTotal.Name = "LblTotal"
        LblTotal.Location = New Point(580, 502)
        LblTotal.Size = New Size(300, 30)
        LblTotal.Text = "Total: 0,00 €"
        LblTotal.TextAlign = ContentAlignment.MiddleRight
        LblTotal.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblTotal.Font = New Font("Segoe UI", 12.0F, FontStyle.Bold)
        LblTotal.ForeColor = Color.FromArgb(113, 75, 103)

        ' LblError
        LblError.Name = "LblError"
        LblError.Location = New Point(20, 450)
        LblError.Size = New Size(500, 40)
        LblError.ForeColor = Color.Red

        PnlCabecera.Controls.Add(LblEstado)
        PnlCabecera.Controls.Add(BtnConfirmar)
        PnlCabecera.Controls.Add(BtnCancelarDocumento)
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
        AcceptButton = BtnGuardar
        CancelButton = BtnCancelar
        AutoScaleDimensions = New SizeF(96.0F, 96.0F)
        AutoScaleMode = AutoScaleMode.Dpi
        BackColor = Color.White
        ClientSize = New Size(902, 601)
        FormBorderStyle = FormBorderStyle.FixedDialog
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmPresupuesto"
        StartPosition = FormStartPosition.CenterParent
        Text = "Presupuesto"

        PnlCabecera.ResumeLayout(False)
        CType(NumCantidad, System.ComponentModel.ISupportInitialize).EndInit()
        CType(NumPrecio, System.ComponentModel.ISupportInitialize).EndInit()
        CType(DgvLineas, System.ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
        PerformLayout()
    End Sub

    Friend WithEvents PnlCabecera As Panel
    Friend WithEvents LblEstado As Label
    Friend WithEvents BtnConfirmar As Button
    Friend WithEvents BtnCancelarDocumento As Button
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
End Class
