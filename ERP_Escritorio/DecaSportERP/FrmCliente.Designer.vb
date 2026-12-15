<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmCliente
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
        Label1 = New Label()
        Label2 = New Label()
        Label3 = New Label()
        Label4 = New Label()
        Label5 = New Label()
        Label6 = New Label()
        TxtNombre = New TextBox()
        TxtNif = New TextBox()
        TxtEmail = New TextBox()
        TxtTelefono = New TextBox()
        TxtCiudad = New TextBox()
        TxtPais = New TextBox()
        LblError = New Label()
        BtnGuardar = New Button()
        BtnCancelar = New Button()
        LblContacto = New Label()
        TxtContacto = New TextBox()
        SuspendLayout()
        ' 
        ' Label1
        ' 
        Label1.AutoSize = True
        Label1.Location = New Point(20, 20)
        Label1.Name = "Label1"
        Label1.Size = New Size(74, 20)
        Label1.TabIndex = 0
        Label1.Text = "Nombre *"
        ' 
        ' Label2
        ' 
        Label2.AutoSize = True
        Label2.Location = New Point(20, 80)
        Label2.Name = "Label2"
        Label2.Size = New Size(41, 20)
        Label2.TabIndex = 1
        Label2.Text = "NIF *"
        ' 
        ' Label3
        ' 
        Label3.AutoSize = True
        Label3.Location = New Point(20, 140)
        Label3.Name = "Label3"
        Label3.Size = New Size(46, 20)
        Label3.TabIndex = 2
        Label3.Text = "Email"
        ' 
        ' Label4
        ' 
        Label4.AutoSize = True
        Label4.Location = New Point(20, 200)
        Label4.Name = "Label4"
        Label4.Size = New Size(67, 20)
        Label4.TabIndex = 3
        Label4.Text = "Teléfono"
        ' 
        ' Label5
        ' 
        Label5.AutoSize = True
        Label5.Location = New Point(20, 260)
        Label5.Name = "Label5"
        Label5.Size = New Size(56, 20)
        Label5.TabIndex = 4
        Label5.Text = "Ciudad"
        ' 
        ' Label6
        ' 
        Label6.AutoSize = True
        Label6.Location = New Point(20, 320)
        Label6.Name = "Label6"
        Label6.Size = New Size(34, 20)
        Label6.TabIndex = 5
        Label6.Text = "País"
        ' 
        ' TxtNombre
        ' 
        TxtNombre.Location = New Point(20, 42)
        TxtNombre.Name = "TxtNombre"
        TxtNombre.AccessibleName = "Nombre"
        TxtNombre.Size = New Size(300, 27)
        TxtNombre.TabIndex = 6
        ' 
        ' TxtNif
        ' 
        TxtNif.Location = New Point(20, 102)
        TxtNif.Name = "TxtNif"
        TxtNif.AccessibleName = "NIF"
        TxtNif.Size = New Size(300, 27)
        TxtNif.TabIndex = 7
        ' 
        ' TxtEmail
        ' 
        TxtEmail.Location = New Point(20, 162)
        TxtEmail.Name = "TxtEmail"
        TxtEmail.AccessibleName = "Email"
        TxtEmail.Size = New Size(300, 27)
        TxtEmail.TabIndex = 8
        ' 
        ' TxtTelefono
        ' 
        TxtTelefono.Location = New Point(20, 222)
        TxtTelefono.Name = "TxtTelefono"
        TxtTelefono.AccessibleName = "Teléfono"
        TxtTelefono.Size = New Size(300, 27)
        TxtTelefono.TabIndex = 9
        ' 
        ' TxtCiudad
        ' 
        TxtCiudad.Location = New Point(20, 282)
        TxtCiudad.Name = "TxtCiudad"
        TxtCiudad.AccessibleName = "Ciudad"
        TxtCiudad.Size = New Size(300, 27)
        TxtCiudad.TabIndex = 10
        ' 
        ' TxtPais
        ' 
        TxtPais.Location = New Point(20, 342)
        TxtPais.Name = "TxtPais"
        TxtPais.AccessibleName = "País"
        TxtPais.Size = New Size(300, 27)
        TxtPais.TabIndex = 11
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.Red
        LblError.Location = New Point(20, 440)
        LblError.Name = "LblError"
        LblError.Size = New Size(300, 40)
        LblError.TabIndex = 16
        ' 
        ' BtnGuardar
        ' 
        BtnGuardar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGuardar.Cursor = Cursors.Hand
        BtnGuardar.FlatAppearance.BorderSize = 0
        BtnGuardar.FlatStyle = FlatStyle.Flat
        BtnGuardar.ForeColor = Color.White
        BtnGuardar.Location = New Point(20, 490)
        BtnGuardar.Name = "BtnGuardar"
        BtnGuardar.Size = New Size(145, 35)
        BtnGuardar.TabIndex = 13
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
        BtnCancelar.Location = New Point(175, 490)
        BtnCancelar.Name = "BtnCancelar"
        BtnCancelar.Size = New Size(145, 35)
        BtnCancelar.TabIndex = 14
        BtnCancelar.Text = "Cancelar"
        BtnCancelar.UseVisualStyleBackColor = False
        ' 
        ' LblContacto
        ' 
        LblContacto.AutoSize = True
        LblContacto.Location = New Point(20, 380)
        LblContacto.Name = "LblContacto"
        LblContacto.Size = New Size(143, 20)
        LblContacto.TabIndex = 15
        LblContacto.Text = "Persona de contacto"
        ' 
        ' TxtContacto
        ' 
        TxtContacto.AccessibleName = "Persona de contacto"
        TxtContacto.Location = New Point(20, 402)
        TxtContacto.Name = "TxtContacto"
        TxtContacto.Size = New Size(300, 27)
        TxtContacto.TabIndex = 12
        ' 
        ' FrmCliente
        ' 
        AcceptButton = BtnGuardar
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        CancelButton = BtnCancelar
        ClientSize = New Size(342, 533)
        Controls.Add(TxtContacto)
        Controls.Add(LblContacto)
        Controls.Add(BtnCancelar)
        Controls.Add(BtnGuardar)
        Controls.Add(LblError)
        Controls.Add(TxtPais)
        Controls.Add(TxtCiudad)
        Controls.Add(TxtTelefono)
        Controls.Add(TxtEmail)
        Controls.Add(TxtNif)
        Controls.Add(TxtNombre)
        Controls.Add(Label6)
        Controls.Add(Label5)
        Controls.Add(Label4)
        Controls.Add(Label3)
        Controls.Add(Label2)
        Controls.Add(Label1)
        FormBorderStyle = FormBorderStyle.FixedDialog
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmCliente"
        StartPosition = FormStartPosition.CenterScreen
        Text = "Cliente"
        ResumeLayout(False)
        PerformLayout()
    End Sub

    Friend WithEvents Label1 As Label
    Friend WithEvents Label2 As Label
    Friend WithEvents Label3 As Label
    Friend WithEvents Label4 As Label
    Friend WithEvents Label5 As Label
    Friend WithEvents Label6 As Label
    Friend WithEvents TxtNombre As TextBox
    Friend WithEvents TxtNif As TextBox
    Friend WithEvents TxtEmail As TextBox
    Friend WithEvents TxtTelefono As TextBox
    Friend WithEvents TxtCiudad As TextBox
    Friend WithEvents TxtPais As TextBox
    Friend WithEvents LblError As Label
    Friend WithEvents BtnGuardar As Button
    Friend WithEvents BtnCancelar As Button
    Friend WithEvents LblContacto As Label
    Friend WithEvents TxtContacto As TextBox
End Class
