<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()>
Partial Class FrmLogin
    Inherits System.Windows.Forms.Form

    'Form overrides dispose to clean up the component list.
    <System.Diagnostics.DebuggerNonUserCode()>
    Protected Overrides Sub Dispose(disposing As Boolean)
        Try
            If disposing AndAlso components IsNot Nothing Then
                components.Dispose()
            End If
        Finally
            MyBase.Dispose(disposing)
        End Try
    End Sub

    'Required by the Windows Form Designer
    Private components As System.ComponentModel.IContainer

    'NOTE: The following procedure is required by the Windows Form Designer
    'It can be modified using the Windows Form Designer.
    'Do not modify it using the code editor.
    <System.Diagnostics.DebuggerStepThrough()>
    Private Sub InitializeComponent()
        LblEmail = New Label()
        TxtEmail = New TextBox()
        PnlCabecera = New Panel()
        LblTitulo = New Label()
        LblSubtitulo = New Label()
        LblPassword = New Label()
        TxtPassword = New TextBox()
        LblError = New Label()
        BtnEntrar = New Button()
        PnlCabecera.SuspendLayout()
        SuspendLayout()
        ' 
        ' LblEmail
        ' 
        LblEmail.AutoSize = True
        LblEmail.ForeColor = Color.FromArgb(CByte(64), CByte(64), CByte(64))
        LblEmail.Location = New Point(50, 150)
        LblEmail.Name = "LblEmail"
        LblEmail.Size = New Size(51, 23)
        LblEmail.TabIndex = 1
        LblEmail.Text = "Email"
        ' 
        ' TxtEmail
        ' 
        TxtEmail.Font = New Font("Microsoft Sans Serif", 11F)
        TxtEmail.Location = New Point(50, 175)
        TxtEmail.Name = "TxtEmail"
        TxtEmail.AccessibleName = "Email"
        TxtEmail.Size = New Size(300, 28)
        TxtEmail.TabIndex = 0
        ' 
        ' PnlCabecera
        ' 
        PnlCabecera.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        PnlCabecera.Controls.Add(LblTitulo)
        PnlCabecera.Dock = DockStyle.Top
        PnlCabecera.Location = New Point(0, 0)
        PnlCabecera.Name = "PnlCabecera"
        PnlCabecera.Size = New Size(402, 90)
        PnlCabecera.TabIndex = 3
        ' 
        ' LblTitulo
        ' 
        LblTitulo.Dock = DockStyle.Fill
        LblTitulo.Font = New Font("Segoe UI", 18F, FontStyle.Bold)
        LblTitulo.ForeColor = Color.White
        LblTitulo.Location = New Point(0, 0)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Size = New Size(402, 90)
        LblTitulo.TabIndex = 4
        LblTitulo.Text = "DecaSport ERP"
        LblTitulo.TextAlign = ContentAlignment.MiddleCenter
        ' 
        ' LblSubtitulo
        ' 
        LblSubtitulo.AutoSize = True
        LblSubtitulo.ForeColor = Color.Gray
        LblSubtitulo.Location = New Point(50, 110)
        LblSubtitulo.Name = "LblSubtitulo"
        LblSubtitulo.Size = New Size(219, 23)
        LblSubtitulo.TabIndex = 4
        LblSubtitulo.Text = "Inicia sesión para continuar"
        ' 
        ' LblPassword
        ' 
        LblPassword.AutoSize = True
        LblPassword.ForeColor = Color.FromArgb(CByte(64), CByte(64), CByte(64))
        LblPassword.Location = New Point(50, 220)
        LblPassword.Name = "LblPassword"
        LblPassword.Size = New Size(97, 23)
        LblPassword.TabIndex = 5
        LblPassword.Text = "Contraseña"
        ' 
        ' TxtPassword
        ' 
        TxtPassword.Font = New Font("Segoe UI", 11F)
        TxtPassword.Location = New Point(50, 245)
        TxtPassword.Name = "TxtPassword"
        TxtPassword.AccessibleName = "Contraseña"
        TxtPassword.Size = New Size(300, 32)
        TxtPassword.TabIndex = 1
        TxtPassword.UseSystemPasswordChar = True
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.Red
        LblError.Location = New Point(31, 285)
        LblError.Name = "LblError"
        LblError.Size = New Size(359, 40)
        LblError.TabIndex = 7
        ' 
        ' BtnEntrar
        ' 
        BtnEntrar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnEntrar.Cursor = Cursors.Hand
        BtnEntrar.FlatAppearance.BorderSize = 0
        BtnEntrar.FlatStyle = FlatStyle.Flat
        BtnEntrar.Font = New Font("Segoe UI", 10.8F, FontStyle.Bold, GraphicsUnit.Point, CByte(0))
        BtnEntrar.ForeColor = Color.White
        BtnEntrar.Location = New Point(50, 330)
        BtnEntrar.Name = "BtnEntrar"
        BtnEntrar.Size = New Size(300, 42)
        BtnEntrar.TabIndex = 2
        BtnEntrar.Text = "Entrar"
        BtnEntrar.UseVisualStyleBackColor = False
        ' 
        ' FrmLogin
        ' 
        AcceptButton = BtnEntrar
        AutoScaleDimensions = New SizeF(9F, 23F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(402, 413)
        Controls.Add(BtnEntrar)
        Controls.Add(LblError)
        Controls.Add(TxtPassword)
        Controls.Add(LblPassword)
        Controls.Add(LblSubtitulo)
        Controls.Add(PnlCabecera)
        Controls.Add(TxtEmail)
        Controls.Add(LblEmail)
        Font = New Font("Segoe UI", 10F)
        FormBorderStyle = FormBorderStyle.FixedDialog
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmLogin"
        StartPosition = FormStartPosition.CenterScreen
        Text = "DecaSport - Inicio de sesión"
        PnlCabecera.ResumeLayout(False)
        ResumeLayout(False)
        PerformLayout()
    End Sub
    Friend WithEvents LblEmail As Label
    Friend WithEvents TxtEmail As TextBox
    Friend WithEvents PnlCabecera As Panel
    Friend WithEvents LblTitulo As Label
    Friend WithEvents LblSubtitulo As Label
    Friend WithEvents LblPassword As Label
    Public WithEvents TxtPassword As TextBox
    Friend WithEvents LblError As Label
    Friend WithEvents BtnEntrar As Button

End Class
