<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmProductos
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
        LblTitulo = New Label()
        DgvProductos = New DataGridView()
        PnlBarra.SuspendLayout()
        CType(DgvProductos, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlBarra
        ' 
        PnlBarra.Controls.Add(TxtBuscar)
        PnlBarra.Controls.Add(LblTitulo)
        PnlBarra.Dock = DockStyle.Top
        PnlBarra.Location = New Point(0, 0)
        PnlBarra.Name = "PnlBarra"
        PnlBarra.Size = New Size(882, 60)
        PnlBarra.TabIndex = 0
        ' 
        ' TxtBuscar
        ' 
        TxtBuscar.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        TxtBuscar.Location = New Point(540, 17)
        TxtBuscar.Name = "TxtBuscar"
        TxtBuscar.AccessibleName = "Buscar productos"
        TxtBuscar.PlaceholderText = "Buscar por nombre o código…"
        TxtBuscar.Size = New Size(300, 27)
        TxtBuscar.TabIndex = 1
        ' 
        ' LblTitulo
        ' 
        LblTitulo.AutoSize = True
        LblTitulo.Font = New Font("Segoe UI", 13.8F, FontStyle.Bold, GraphicsUnit.Point, CByte(0))
        LblTitulo.ForeColor = Color.FromArgb(CByte(64), CByte(64), CByte(64))
        LblTitulo.Location = New Point(15, 15)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Size = New Size(123, 31)
        LblTitulo.TabIndex = 0
        LblTitulo.Text = "Productos" & vbTab
        ' 
        ' DgvProductos
        ' 
        DgvProductos.AllowUserToAddRows = False
        DgvProductos.AllowUserToDeleteRows = False
        DgvProductos.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvProductos.BackgroundColor = Color.White
        DgvProductos.BorderStyle = BorderStyle.None
        DgvProductos.ColumnHeadersHeightSizeMode = DataGridViewColumnHeadersHeightSizeMode.AutoSize
        DgvProductos.Dock = DockStyle.Fill
        DgvProductos.Location = New Point(0, 60)
        DgvProductos.MultiSelect = False
        DgvProductos.Name = "DgvProductos"
        DgvProductos.AccessibleName = "Catálogo de productos"
        DgvProductos.ReadOnly = True
        DgvProductos.RowHeadersVisible = False
        DgvProductos.RowHeadersWidth = 51
        DgvProductos.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvProductos.Size = New Size(882, 493)
        DgvProductos.TabIndex = 1
        ' 
        ' FrmProductos
        ' 
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(882, 553)
        Controls.Add(DgvProductos)
        Controls.Add(PnlBarra)
        Name = "FrmProductos"
        Text = "FrmProductos"
        PnlBarra.ResumeLayout(False)
        PnlBarra.PerformLayout()
        CType(DgvProductos, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlBarra As Panel
    Friend WithEvents TxtBuscar As TextBox
    Friend WithEvents LblTitulo As Label
    Friend WithEvents DgvProductos As DataGridView
End Class
