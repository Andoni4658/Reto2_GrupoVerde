<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmClientes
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
        TxtBuscar = New TextBox()
        BtnNuevo = New Button()
        LblTitulo = New Label()
        DgvClientes = New DataGridView()
        PnlBarra.SuspendLayout()
        CType(DgvClientes, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlBarra
        ' 
        PnlBarra.Controls.Add(TxtBuscar)
        PnlBarra.Controls.Add(BtnNuevo)
        PnlBarra.Controls.Add(LblTitulo)
        PnlBarra.Dock = DockStyle.Top
        PnlBarra.Location = New Point(0, 0)
        PnlBarra.Name = "PnlBarra"
        PnlBarra.Size = New Size(900, 60)
        PnlBarra.TabIndex = 0
        ' 
        ' TxtBuscar
        ' 
        TxtBuscar.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        TxtBuscar.Location = New Point(638, 15)
        TxtBuscar.Name = "TxtBuscar"
        TxtBuscar.AccessibleName = "Buscar clientes"
        TxtBuscar.PlaceholderText = "Buscar por nombre o NIF…"
        TxtBuscar.Size = New Size(250, 30)
        TxtBuscar.TabIndex = 2
        ' 
        ' BtnNuevo
        ' 
        BtnNuevo.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnNuevo.Cursor = Cursors.Hand
        BtnNuevo.FlatAppearance.BorderSize = 0
        BtnNuevo.FlatStyle = FlatStyle.Flat
        BtnNuevo.ForeColor = Color.White
        BtnNuevo.Location = New Point(156, 18)
        BtnNuevo.Name = "BtnNuevo"
        BtnNuevo.Size = New Size(94, 29)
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
        LblTitulo.Size = New Size(104, 32)
        LblTitulo.TabIndex = 1
        LblTitulo.Text = "Clientes"
        ' 
        ' DgvClientes
        ' 
        DgvClientes.AllowUserToAddRows = False
        DgvClientes.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvClientes.BackgroundColor = Color.White
        DgvClientes.ColumnHeadersHeightSizeMode = DataGridViewColumnHeadersHeightSizeMode.AutoSize
        DgvClientes.Dock = DockStyle.Fill
        DgvClientes.Location = New Point(0, 60)
        DgvClientes.Name = "DgvClientes"
        DgvClientes.AccessibleName = "Lista de clientes"
        DgvClientes.ReadOnly = True
        DgvClientes.RowHeadersVisible = False
        DgvClientes.RowHeadersWidth = 51
        DgvClientes.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvClientes.Size = New Size(900, 458)
        DgvClientes.TabIndex = 2
        ' 
        ' FrmClientes
        ' 
        AutoScaleDimensions = New SizeF(9F, 23F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(900, 518)
        Controls.Add(DgvClientes)
        Controls.Add(PnlBarra)
        Font = New Font("Segoe UI", 10F)
        Name = "FrmClientes"
        Text = "FrmClientes"
        PnlBarra.ResumeLayout(False)
        PnlBarra.PerformLayout()
        CType(DgvClientes, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlBarra As Panel
    Friend WithEvents TxtBuscar As TextBox
    Friend WithEvents BtnNuevo As Button
    Friend WithEvents LblTitulo As Label
    Friend WithEvents DgvClientes As DataGridView
End Class
