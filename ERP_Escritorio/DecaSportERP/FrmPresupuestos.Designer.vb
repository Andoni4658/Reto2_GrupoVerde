<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmPresupuestos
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
        PnlBarra = New Panel()
        BtnLimpiar = New Button()
        TxtBuscar = New TextBox()
        CboEstado = New ComboBox()
        CboTipo = New ComboBox()
        BtnNuevo = New Button()
        LblTitulo = New Label()
        DgvPresupuestos = New DataGridView()
        PnlBarra.SuspendLayout()
        CType(DgvPresupuestos, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlBarra
        ' 
        PnlBarra.Controls.Add(BtnLimpiar)
        PnlBarra.Controls.Add(TxtBuscar)
        PnlBarra.Controls.Add(CboEstado)
        PnlBarra.Controls.Add(CboTipo)
        PnlBarra.Controls.Add(BtnNuevo)
        PnlBarra.Controls.Add(LblTitulo)
        PnlBarra.Dock = DockStyle.Top
        PnlBarra.Location = New Point(0, 0)
        PnlBarra.Name = "PnlBarra"
        PnlBarra.Size = New Size(900, 105)
        PnlBarra.TabIndex = 0
        ' 
        ' BtnLimpiar
        ' 
        BtnLimpiar.Cursor = Cursors.Hand
        BtnLimpiar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnLimpiar.FlatStyle = FlatStyle.Flat
        BtnLimpiar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnLimpiar.Location = New Point(325, 63)
        BtnLimpiar.Name = "BtnLimpiar"
        BtnLimpiar.Size = New Size(140, 34)
        BtnLimpiar.TabIndex = 4
        BtnLimpiar.Text = "Limpiar filtros"
        BtnLimpiar.UseVisualStyleBackColor = True
        ' 
        ' TxtBuscar
        ' 
        TxtBuscar.AccessibleName = "Buscar presupuestos y pedidos"
        TxtBuscar.Location = New Point(15, 65)
        TxtBuscar.Name = "TxtBuscar"
        TxtBuscar.PlaceholderText = "Buscar por número (S00001) o cliente…"
        TxtBuscar.Size = New Size(300, 27)
        TxtBuscar.TabIndex = 3
        ' 
        ' CboEstado
        ' 
        CboEstado.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        CboEstado.DropDownStyle = ComboBoxStyle.DropDownList
        CboEstado.FormattingEnabled = True
        CboEstado.Location = New Point(420, 15)
        CboEstado.Name = "CboEstado"
        CboEstado.AccessibleName = "Estado"
        CboEstado.Size = New Size(170, 28)
        CboEstado.TabIndex = 3
        ' 
        ' CboTipo
        ' 
        CboTipo.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        CboTipo.DropDownStyle = ComboBoxStyle.DropDownList
        CboTipo.FormattingEnabled = True
        CboTipo.Location = New Point(600, 15)
        CboTipo.Name = "CboTipo"
        CboTipo.AccessibleName = "Tipo de documento"
        CboTipo.Size = New Size(150, 28)
        CboTipo.TabIndex = 2
        ' 
        ' BtnNuevo
        ' 
        BtnNuevo.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnNuevo.Cursor = Cursors.Hand
        BtnNuevo.FlatAppearance.BorderSize = 0
        BtnNuevo.FlatStyle = FlatStyle.Flat
        BtnNuevo.ForeColor = Color.White
        BtnNuevo.Location = New Point(200, 15)
        BtnNuevo.Name = "BtnNuevo"
        BtnNuevo.Size = New Size(94, 32)
        BtnNuevo.TabIndex = 1
        BtnNuevo.Text = "Nuevo"
        BtnNuevo.UseVisualStyleBackColor = False
        ' 
        ' LblTitulo
        ' 
        LblTitulo.AutoSize = True
        LblTitulo.Font = New Font("Segoe UI", 14F, FontStyle.Bold)
        LblTitulo.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblTitulo.Location = New Point(15, 15)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Size = New Size(167, 32)
        LblTitulo.TabIndex = 0
        LblTitulo.Text = "Presupuestos"
        ' 
        ' DgvPresupuestos
        ' 
        DgvPresupuestos.AllowUserToAddRows = False
        DgvPresupuestos.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvPresupuestos.BackgroundColor = Color.White
        DgvPresupuestos.ColumnHeadersHeightSizeMode = DataGridViewColumnHeadersHeightSizeMode.AutoSize
        DgvPresupuestos.Dock = DockStyle.Fill
        DgvPresupuestos.Location = New Point(0, 105)
        DgvPresupuestos.Name = "DgvPresupuestos"
        DgvPresupuestos.AccessibleName = "Lista de presupuestos y pedidos"
        DgvPresupuestos.ReadOnly = True
        DgvPresupuestos.RowHeadersVisible = False
        DgvPresupuestos.RowHeadersWidth = 51
        DgvPresupuestos.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvPresupuestos.Size = New Size(900, 413)
        DgvPresupuestos.TabIndex = 3
        ' 
        ' FrmPresupuestos
        ' 
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(900, 518)
        Controls.Add(DgvPresupuestos)
        Controls.Add(PnlBarra)
        Name = "FrmPresupuestos"
        Text = "FrmPresupuestos"
        PnlBarra.ResumeLayout(False)
        PnlBarra.PerformLayout()
        CType(DgvPresupuestos, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlBarra As Panel
    Friend WithEvents CboTipo As ComboBox
    Friend WithEvents BtnNuevo As Button
    Friend WithEvents LblTitulo As Label
    Friend WithEvents DgvPresupuestos As DataGridView
    Friend WithEvents CboEstado As ComboBox
    Friend WithEvents BtnLimpiar As Button
    Friend WithEvents TxtBuscar As TextBox
End Class
