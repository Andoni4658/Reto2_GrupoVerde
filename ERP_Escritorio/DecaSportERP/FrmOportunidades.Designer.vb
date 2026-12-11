<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmOportunidades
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
        CboEstado = New ComboBox()
        CboFase = New ComboBox()
        BtnNuevo = New Button()
        LblTitulo = New Label()
        DgvOportunidades = New DataGridView()
        TxtBuscar = New TextBox()
        BtnLimpiar = New Button()
        PnlBarra.SuspendLayout()
        CType(DgvOportunidades, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlBarra
        ' 
        PnlBarra.Controls.Add(BtnLimpiar)
        PnlBarra.Controls.Add(TxtBuscar)
        PnlBarra.Controls.Add(CboEstado)
        PnlBarra.Controls.Add(CboFase)
        PnlBarra.Controls.Add(BtnNuevo)
        PnlBarra.Controls.Add(LblTitulo)
        PnlBarra.Dock = DockStyle.Top
        PnlBarra.Location = New Point(0, 0)
        PnlBarra.Name = "PnlBarra"
        PnlBarra.Size = New Size(900, 105)
        PnlBarra.TabIndex = 0
        ' 
        ' CboEstado
        ' 
        CboEstado.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        CboEstado.DropDownStyle = ComboBoxStyle.DropDownList
        CboEstado.FormattingEnabled = True
        CboEstado.Location = New Point(760, 15)
        CboEstado.Name = "CboEstado"
        CboEstado.AccessibleName = "Situación"
        CboEstado.Size = New Size(128, 28)
        CboEstado.TabIndex = 4
        ' 
        ' CboFase
        ' 
        CboFase.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        CboFase.DropDownStyle = ComboBoxStyle.DropDownList
        CboFase.FormattingEnabled = True
        CboFase.Location = New Point(600, 15)
        CboFase.Name = "CboFase"
        CboFase.AccessibleName = "Fase"
        CboFase.Size = New Size(150, 28)
        CboFase.TabIndex = 3
        ' 
        ' BtnNuevo
        ' 
        BtnNuevo.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnNuevo.Cursor = Cursors.Hand
        BtnNuevo.FlatAppearance.BorderSize = 0
        BtnNuevo.FlatStyle = FlatStyle.Flat
        BtnNuevo.ForeColor = Color.White
        BtnNuevo.Location = New Point(230, 15)
        BtnNuevo.Name = "BtnNuevo"
        BtnNuevo.Size = New Size(94, 32)
        BtnNuevo.TabIndex = 2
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
        LblTitulo.Size = New Size(186, 32)
        LblTitulo.TabIndex = 1
        LblTitulo.Text = "Oportunidades"
        ' 
        ' DgvOportunidades
        ' 
        DgvOportunidades.AllowUserToAddRows = False
        DgvOportunidades.AllowUserToDeleteRows = False
        DgvOportunidades.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvOportunidades.BackgroundColor = Color.White
        DgvOportunidades.ColumnHeadersHeightSizeMode = DataGridViewColumnHeadersHeightSizeMode.AutoSize
        DgvOportunidades.Dock = DockStyle.Fill
        DgvOportunidades.Location = New Point(0, 105)
        DgvOportunidades.Name = "DgvOportunidades"
        DgvOportunidades.AccessibleName = "Lista de oportunidades"
        DgvOportunidades.ReadOnly = True
        DgvOportunidades.RowHeadersVisible = False
        DgvOportunidades.RowHeadersWidth = 51
        DgvOportunidades.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvOportunidades.Size = New Size(900, 413)
        DgvOportunidades.TabIndex = 1
        ' 
        ' TxtBuscar
        ' 
        TxtBuscar.AccessibleName = "Buscar oportunidades"
        TxtBuscar.Location = New Point(15, 65)
        TxtBuscar.Name = "TxtBuscar"
        TxtBuscar.PlaceholderText = "Buscar por título o cliente…"
        TxtBuscar.Size = New Size(300, 27)
        TxtBuscar.TabIndex = 3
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
        ' FrmOportunidades
        ' 
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(900, 518)
        Controls.Add(DgvOportunidades)
        Controls.Add(PnlBarra)
        Name = "FrmOportunidades"
        Text = "FrmOportunidades"
        PnlBarra.ResumeLayout(False)
        PnlBarra.PerformLayout()
        CType(DgvOportunidades, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlBarra As Panel
    Friend WithEvents LblTitulo As Label
    Friend WithEvents BtnNuevo As Button
    Friend WithEvents CboEstado As ComboBox
    Friend WithEvents CboFase As ComboBox
    Friend WithEvents DgvOportunidades As DataGridView
    Friend WithEvents BtnLimpiar As Button
    Friend WithEvents TxtBuscar As TextBox
End Class
