<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmOportunidad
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
        PnlCabecera = New Panel()
        LblEstado = New Label()
        Label1 = New Label()
        Label2 = New Label()
        Label3 = New Label()
        Label4 = New Label()
        CboCliente = New ComboBox()
        TxtTitulo = New TextBox()
        CboFase = New ComboBox()
        NumValor = New NumericUpDown()
        LblError = New Label()
        BtnGuardar = New Button()
        BtnCancelar = New Button()
        PnlCabecera.SuspendLayout()
        CType(NumValor, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlCabecera
        ' 
        PnlCabecera.BackColor = Color.WhiteSmoke
        PnlCabecera.Controls.Add(LblEstado)
        PnlCabecera.Dock = DockStyle.Top
        PnlCabecera.Location = New Point(0, 0)
        PnlCabecera.Name = "PnlCabecera"
        PnlCabecera.Size = New Size(742, 50)
        PnlCabecera.TabIndex = 0
        ' 
        ' LblEstado
        ' 
        LblEstado.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblEstado.AutoSize = True
        LblEstado.Font = New Font("Segoe UI", 10F, FontStyle.Bold)
        LblEstado.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblEstado.Location = New Point(620, 14)
        LblEstado.Name = "LblEstado"
        LblEstado.Size = New Size(70, 23)
        LblEstado.TabIndex = 0
        LblEstado.Text = "Abierta"
        ' 
        ' Label1
        ' 
        Label1.AutoSize = True
        Label1.Location = New Point(20, 70)
        Label1.Name = "Label1"
        Label1.Size = New Size(65, 20)
        Label1.TabIndex = 1
        Label1.Text = "Cliente *"
        ' 
        ' Label2
        ' 
        Label2.AutoSize = True
        Label2.Location = New Point(20, 130)
        Label2.Name = "Label2"
        Label2.Size = New Size(57, 20)
        Label2.TabIndex = 2
        Label2.Text = "Título *"
        ' 
        ' Label3
        ' 
        Label3.AutoSize = True
        Label3.Location = New Point(20, 190)
        Label3.Name = "Label3"
        Label3.Size = New Size(37, 20)
        Label3.TabIndex = 3
        Label3.Text = "Fase"
        ' 
        ' Label4
        ' 
        Label4.AutoSize = True
        Label4.Location = New Point(20, 250)
        Label4.Name = "Label4"
        Label4.Size = New Size(131, 20)
        Label4.TabIndex = 4
        Label4.Text = "Valor estimado (€)"
        ' 
        ' CboCliente
        ' 
        CboCliente.DropDownStyle = ComboBoxStyle.DropDownList
        CboCliente.FormattingEnabled = True
        CboCliente.Location = New Point(20, 92)
        CboCliente.Name = "CboCliente"
        CboCliente.Size = New Size(300, 28)
        CboCliente.TabIndex = 5
        ' 
        ' TxtTitulo
        ' 
        TxtTitulo.Location = New Point(20, 152)
        TxtTitulo.Name = "TxtTitulo"
        TxtTitulo.Size = New Size(300, 27)
        TxtTitulo.TabIndex = 6
        ' 
        ' CboFase
        ' 
        CboFase.DropDownStyle = ComboBoxStyle.DropDownList
        CboFase.FormattingEnabled = True
        CboFase.Location = New Point(20, 212)
        CboFase.Name = "CboFase"
        CboFase.Size = New Size(300, 28)
        CboFase.TabIndex = 7
        ' 
        ' NumValor
        ' 
        NumValor.DecimalPlaces = 2
        NumValor.Location = New Point(20, 272)
        NumValor.Maximum = New Decimal(New Integer() {10000000, 0, 0, 0})
        NumValor.Name = "NumValor"
        NumValor.Size = New Size(300, 27)
        NumValor.TabIndex = 8
        NumValor.ThousandsSeparator = True
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.Red
        LblError.Location = New Point(20, 320)
        LblError.Name = "LblError"
        LblError.Size = New Size(300, 40)
        LblError.TabIndex = 9
        ' 
        ' BtnGuardar
        ' 
        BtnGuardar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGuardar.Cursor = Cursors.Hand
        BtnGuardar.FlatAppearance.BorderSize = 0
        BtnGuardar.FlatStyle = FlatStyle.Flat
        BtnGuardar.ForeColor = Color.White
        BtnGuardar.Location = New Point(20, 420)
        BtnGuardar.Name = "BtnGuardar"
        BtnGuardar.Size = New Size(145, 35)
        BtnGuardar.TabIndex = 10
        BtnGuardar.Text = "Guardar"
        BtnGuardar.UseVisualStyleBackColor = False
        ' 
        ' BtnCancelar
        ' 
        BtnCancelar.Cursor = Cursors.Hand
        BtnCancelar.DialogResult = DialogResult.Cancel
        BtnCancelar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelar.FlatStyle = FlatStyle.Flat
        BtnCancelar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelar.Location = New Point(175, 420)
        BtnCancelar.Name = "BtnCancelar"
        BtnCancelar.Size = New Size(145, 35)
        BtnCancelar.TabIndex = 11
        BtnCancelar.Text = "Cancelar"
        BtnCancelar.UseVisualStyleBackColor = True
        ' 
        ' FrmOportunidad
        ' 
        AcceptButton = BtnGuardar
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        CancelButton = BtnCancelar
        ClientSize = New Size(742, 473)
        Controls.Add(BtnCancelar)
        Controls.Add(BtnGuardar)
        Controls.Add(LblError)
        Controls.Add(NumValor)
        Controls.Add(CboFase)
        Controls.Add(TxtTitulo)
        Controls.Add(CboCliente)
        Controls.Add(Label4)
        Controls.Add(Label3)
        Controls.Add(Label2)
        Controls.Add(Label1)
        Controls.Add(PnlCabecera)
        FormBorderStyle = FormBorderStyle.FixedDialog
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmOportunidad"
        StartPosition = FormStartPosition.CenterParent
        Text = "Oportunidad"
        PnlCabecera.ResumeLayout(False)
        PnlCabecera.PerformLayout()
        CType(NumValor, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
        PerformLayout()
    End Sub

    Friend WithEvents PnlCabecera As Panel
    Friend WithEvents LblEstado As Label
    Friend WithEvents Label1 As Label
    Friend WithEvents Label2 As Label
    Friend WithEvents Label3 As Label
    Friend WithEvents Label4 As Label
    Friend WithEvents CboCliente As ComboBox
    Friend WithEvents TxtTitulo As TextBox
    Friend WithEvents CboFase As ComboBox
    Friend WithEvents NumValor As NumericUpDown
    Friend WithEvents LblError As Label
    Friend WithEvents BtnGuardar As Button
    Friend WithEvents BtnCancelar As Button
End Class
