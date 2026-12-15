<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmPrincipal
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
        PnlSuperior = New Panel()
        LblApp = New Label()
        LblUsuario = New Label()
        PnlMenu = New Panel()
        BtnPresupuestos = New Button()
        BtnOportunidades = New Button()
        BtnCerrarSesion = New Button()
        BtnClientes = New Button()
        BtnInventario = New Button()
        PnlContenido = New Panel()
        BtnInformes = New Button()
        BtnActividad = New Button()
        PnlSuperior.SuspendLayout()
        PnlMenu.SuspendLayout()
        SuspendLayout()
        ' 
        ' PnlSuperior
        ' 
        PnlSuperior.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        PnlSuperior.Controls.Add(LblApp)
        PnlSuperior.Controls.Add(LblUsuario)
        PnlSuperior.Dock = DockStyle.Top
        PnlSuperior.Location = New Point(0, 0)
        PnlSuperior.Name = "PnlSuperior"
        PnlSuperior.Size = New Size(1217, 50)
        PnlSuperior.TabIndex = 0
        ' 
        ' LblApp
        ' 
        LblApp.AutoSize = True
        LblApp.Font = New Font("Segoe UI", 13.8F, FontStyle.Bold, GraphicsUnit.Point, CByte(0))
        LblApp.ForeColor = Color.White
        LblApp.Location = New Point(15, 12)
        LblApp.Name = "LblApp"
        LblApp.Size = New Size(173, 31)
        LblApp.TabIndex = 0
        LblApp.Text = "DecaSport ERP"
        ' 
        ' LblUsuario
        ' 
        LblUsuario.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblUsuario.AutoSize = True
        LblUsuario.ForeColor = Color.White
        LblUsuario.Location = New Point(900, 15)
        LblUsuario.Name = "LblUsuario"
        LblUsuario.Size = New Size(68, 23)
        LblUsuario.TabIndex = 1
        LblUsuario.Text = "Usuario"
        ' 
        ' PnlMenu
        ' 
        PnlMenu.BackColor = Color.WhiteSmoke
        PnlMenu.Controls.Add(BtnActividad)
        PnlMenu.Controls.Add(BtnInformes)
        PnlMenu.Controls.Add(BtnPresupuestos)
        PnlMenu.Controls.Add(BtnOportunidades)
        PnlMenu.Controls.Add(BtnCerrarSesion)
        PnlMenu.Controls.Add(BtnClientes)
        PnlMenu.Controls.Add(BtnInventario)
        PnlMenu.Dock = DockStyle.Left
        PnlMenu.Location = New Point(0, 50)
        PnlMenu.Name = "PnlMenu"
        PnlMenu.AccessibleName = "Menú principal"
        PnlMenu.Size = New Size(200, 701)
        PnlMenu.TabIndex = 1
        ' 
        ' BtnPresupuestos
        ' 
        BtnPresupuestos.Cursor = Cursors.Hand
        BtnPresupuestos.Dock = DockStyle.Top
        BtnPresupuestos.FlatAppearance.BorderSize = 0
        BtnPresupuestos.FlatStyle = FlatStyle.Flat
        BtnPresupuestos.Location = New Point(0, 135)
        BtnPresupuestos.Name = "BtnPresupuestos"
        BtnPresupuestos.Padding = New Padding(15, 0, 0, 0)
        BtnPresupuestos.Size = New Size(200, 45)
        BtnPresupuestos.TabIndex = 6
        BtnPresupuestos.Text = "Presupuestos"
        BtnPresupuestos.TextAlign = ContentAlignment.MiddleLeft
        BtnPresupuestos.UseVisualStyleBackColor = True
        ' 
        ' BtnOportunidades
        ' 
        BtnOportunidades.Cursor = Cursors.Hand
        BtnOportunidades.Dock = DockStyle.Top
        BtnOportunidades.FlatAppearance.BorderSize = 0
        BtnOportunidades.FlatStyle = FlatStyle.Flat
        BtnOportunidades.Location = New Point(0, 90)
        BtnOportunidades.Name = "BtnOportunidades"
        BtnOportunidades.Padding = New Padding(15, 0, 0, 0)
        BtnOportunidades.Size = New Size(200, 45)
        BtnOportunidades.TabIndex = 5
        BtnOportunidades.Text = "Oportunidades"
        BtnOportunidades.TextAlign = ContentAlignment.MiddleLeft
        BtnOportunidades.UseVisualStyleBackColor = True
        ' 
        ' BtnCerrarSesion
        ' 
        BtnCerrarSesion.BackColor = Color.WhiteSmoke
        BtnCerrarSesion.Cursor = Cursors.Hand
        BtnCerrarSesion.Dock = DockStyle.Bottom
        BtnCerrarSesion.FlatAppearance.BorderSize = 0
        BtnCerrarSesion.FlatStyle = FlatStyle.Flat
        BtnCerrarSesion.Location = New Point(0, 656)
        BtnCerrarSesion.Name = "BtnCerrarSesion"
        BtnCerrarSesion.Padding = New Padding(15, 0, 0, 0)
        BtnCerrarSesion.Size = New Size(200, 45)
        BtnCerrarSesion.TabIndex = 4
        BtnCerrarSesion.Text = "Cerrar sesión"
        BtnCerrarSesion.TextAlign = ContentAlignment.MiddleLeft
        BtnCerrarSesion.UseVisualStyleBackColor = False
        ' 
        ' BtnClientes
        ' 
        BtnClientes.BackColor = Color.WhiteSmoke
        BtnClientes.Cursor = Cursors.Hand
        BtnClientes.Dock = DockStyle.Top
        BtnClientes.FlatAppearance.BorderSize = 0
        BtnClientes.FlatStyle = FlatStyle.Flat
        BtnClientes.Location = New Point(0, 45)
        BtnClientes.Name = "BtnClientes"
        BtnClientes.Padding = New Padding(15, 0, 0, 0)
        BtnClientes.Size = New Size(200, 45)
        BtnClientes.TabIndex = 3
        BtnClientes.Text = "Clientes"
        BtnClientes.TextAlign = ContentAlignment.MiddleLeft
        BtnClientes.UseVisualStyleBackColor = False
        ' 
        ' BtnInventario
        ' 
        BtnInventario.BackColor = Color.WhiteSmoke
        BtnInventario.Cursor = Cursors.Hand
        BtnInventario.Dock = DockStyle.Top
        BtnInventario.FlatAppearance.BorderSize = 0
        BtnInventario.FlatStyle = FlatStyle.Flat
        BtnInventario.Location = New Point(0, 0)
        BtnInventario.Name = "BtnInventario"
        BtnInventario.Padding = New Padding(15, 0, 0, 0)
        BtnInventario.Size = New Size(200, 45)
        BtnInventario.TabIndex = 2
        BtnInventario.Text = "Inventario"
        BtnInventario.TextAlign = ContentAlignment.MiddleLeft
        BtnInventario.UseVisualStyleBackColor = False
        ' 
        ' PnlContenido
        ' 
        PnlContenido.Dock = DockStyle.Fill
        PnlContenido.Location = New Point(200, 50)
        PnlContenido.Name = "PnlContenido"
        PnlContenido.Size = New Size(1017, 701)
        PnlContenido.TabIndex = 2
        ' 
        ' BtnInformes
        ' 
        BtnInformes.Cursor = Cursors.Hand
        BtnInformes.Dock = DockStyle.Top
        BtnInformes.FlatAppearance.BorderSize = 0
        BtnInformes.FlatStyle = FlatStyle.Flat
        BtnInformes.Location = New Point(0, 180)
        BtnInformes.Name = "BtnInformes"
        BtnInformes.Padding = New Padding(15, 0, 0, 0)
        BtnInformes.Size = New Size(200, 45)
        BtnInformes.TabIndex = 7
        BtnInformes.Text = "Informes"
        BtnInformes.TextAlign = ContentAlignment.MiddleLeft
        BtnInformes.UseVisualStyleBackColor = True
        ' 
        ' BtnActividad
        ' 
        BtnActividad.Cursor = Cursors.Hand
        BtnActividad.Dock = DockStyle.Top
        BtnActividad.FlatAppearance.BorderSize = 0
        BtnActividad.FlatStyle = FlatStyle.Flat
        BtnActividad.Location = New Point(0, 225)
        BtnActividad.Name = "BtnActividad"
        BtnActividad.Padding = New Padding(15, 0, 0, 0)
        BtnActividad.Size = New Size(200, 45)
        BtnActividad.TabIndex = 8
        BtnActividad.Text = "Actividad"
        BtnActividad.TextAlign = ContentAlignment.MiddleLeft
        BtnActividad.UseVisualStyleBackColor = True
        ' 
        ' FrmPrincipal
        ' 
        AutoScaleDimensions = New SizeF(9F, 23F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(1217, 751)
        Controls.Add(PnlContenido)
        Controls.Add(PnlMenu)
        Controls.Add(PnlSuperior)
        Font = New Font("Segoe UI", 10.2F, FontStyle.Regular, GraphicsUnit.Point, CByte(0))
        MinimumSize = New Size(1000, 650)
        Name = "FrmPrincipal"
        StartPosition = FormStartPosition.CenterScreen
        Text = "DecaSport ERP"
        WindowState = FormWindowState.Maximized
        PnlSuperior.ResumeLayout(False)
        PnlSuperior.PerformLayout()
        PnlMenu.ResumeLayout(False)
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlSuperior As Panel
    Friend WithEvents PnlMenu As Panel
    Friend WithEvents PnlContenido As Panel
    Friend WithEvents BtnClientes As Button
    Friend WithEvents BtnInventario As Button
    Friend WithEvents LblUsuario As Label
    Friend WithEvents LblApp As Label
    Friend WithEvents BtnCerrarSesion As Button
    Friend WithEvents BtnOportunidades As Button
    Friend WithEvents BtnPresupuestos As Button
    Friend WithEvents BtnInformes As Button
    Friend WithEvents BtnActividad As Button
End Class
