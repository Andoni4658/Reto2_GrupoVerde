<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmActividad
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
        LblTitulo = New Label()
        LblMostrar = New Label()
        CboCantidad = New ComboBox()
        BtnActualizar = New Button()
        LblError = New Label()
        BtnExportar = New Button()
        DgvActividad = New DataGridView()
        PnlBarra.SuspendLayout()
        CType(DgvActividad, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlBarra
        ' 
        PnlBarra.BackColor = Color.WhiteSmoke
        PnlBarra.Controls.Add(BtnExportar)
        PnlBarra.Controls.Add(LblError)
        PnlBarra.Controls.Add(BtnActualizar)
        PnlBarra.Controls.Add(CboCantidad)
        PnlBarra.Controls.Add(LblMostrar)
        PnlBarra.Controls.Add(LblTitulo)
        PnlBarra.Dock = DockStyle.Top
        PnlBarra.Location = New Point(0, 0)
        PnlBarra.Name = "PnlBarra"
        PnlBarra.Size = New Size(900, 60)
        PnlBarra.TabIndex = 0
        ' 
        ' LblTitulo
        ' 
        LblTitulo.AutoSize = True
        LblTitulo.Font = New Font("Segoe UI", 13.8F, FontStyle.Bold, GraphicsUnit.Point, CByte(0))
        LblTitulo.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblTitulo.Location = New Point(15, 15)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Size = New Size(100, 31)
        LblTitulo.TabIndex = 0
        LblTitulo.Text = "Actividad"
        ' 
        ' LblMostrar
        ' 
        LblMostrar.AutoSize = True
        LblMostrar.Location = New Point(200, 21)
        LblMostrar.Name = "LblMostrar"
        LblMostrar.Size = New Size(62, 20)
        LblMostrar.TabIndex = 3
        LblMostrar.Text = "Mostrar"
        ' 
        ' CboCantidad
        ' 
        CboCantidad.AccessibleName = "Número de entradas"
        CboCantidad.DropDownStyle = ComboBoxStyle.DropDownList
        CboCantidad.FormattingEnabled = True
        CboCantidad.Location = New Point(270, 17)
        CboCantidad.Name = "CboCantidad"
        CboCantidad.Size = New Size(80, 28)
        CboCantidad.TabIndex = 0
        ' 
        ' BtnActualizar
        ' 
        BtnActualizar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnActualizar.Cursor = Cursors.Hand
        BtnActualizar.FlatAppearance.BorderSize = 0
        BtnActualizar.FlatStyle = FlatStyle.Flat
        BtnActualizar.ForeColor = Color.White
        BtnActualizar.Location = New Point(365, 14)
        BtnActualizar.Name = "BtnActualizar"
        BtnActualizar.Size = New Size(120, 34)
        BtnActualizar.TabIndex = 1
        BtnActualizar.Text = "Actualizar"
        BtnActualizar.UseVisualStyleBackColor = False
        ' 
        ' BtnExportar
        ' 
        BtnExportar.AccessibleName = "Exportar actividad a HTML"
        BtnExportar.BackColor = Color.White
        BtnExportar.Cursor = Cursors.Hand
        BtnExportar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnExportar.FlatStyle = FlatStyle.Flat
        BtnExportar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnExportar.Location = New Point(500, 14)
        BtnExportar.Name = "BtnExportar"
        BtnExportar.Size = New Size(150, 34)
        BtnExportar.TabIndex = 2
        BtnExportar.Text = "Exportar HTML"
        BtnExportar.UseVisualStyleBackColor = False
        ' 
        ' LblError
        ' 
        LblError.AutoSize = False
        LblError.ForeColor = Color.FromArgb(CByte(192), CByte(0), CByte(0))
        LblError.Location = New Point(665, 21)
        LblError.Name = "LblError"
        LblError.Size = New Size(225, 40)
        LblError.TabIndex = 4
        ' 
        ' DgvActividad
        ' 
        DgvActividad.AccessibleName = "Últimas actividades"
        DgvActividad.AllowUserToAddRows = False
        DgvActividad.AllowUserToDeleteRows = False
        DgvActividad.AutoSizeColumnsMode = DataGridViewAutoSizeColumnsMode.Fill
        DgvActividad.BackgroundColor = Color.White
        DgvActividad.BorderStyle = BorderStyle.None
        DgvActividad.ColumnHeadersHeightSizeMode = DataGridViewColumnHeadersHeightSizeMode.AutoSize
        DgvActividad.Dock = DockStyle.Fill
        DgvActividad.Location = New Point(0, 60)
        DgvActividad.MultiSelect = False
        DgvActividad.Name = "DgvActividad"
        DgvActividad.ReadOnly = True
        DgvActividad.RowHeadersVisible = False
        DgvActividad.RowHeadersWidth = 51
        DgvActividad.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvActividad.Size = New Size(900, 500)
        DgvActividad.TabIndex = 2
        ' 
        ' FrmActividad
        ' 
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(900, 560)
        Controls.Add(DgvActividad)
        Controls.Add(PnlBarra)
        Name = "FrmActividad"
        Text = "Actividad"
        PnlBarra.ResumeLayout(False)
        PnlBarra.PerformLayout()
        CType(DgvActividad, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlBarra As Panel
    Friend WithEvents LblTitulo As Label
    Friend WithEvents LblMostrar As Label
    Friend WithEvents CboCantidad As ComboBox
    Friend WithEvents BtnActualizar As Button
    Friend WithEvents LblError As Label
    Friend WithEvents DgvActividad As DataGridView
    Friend WithEvents BtnExportar As Button
End Class
