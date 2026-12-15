Public Class FrmPrincipal

    ' Al abrirse, muestra quién ha iniciado sesión
    Private Sub FrmPrincipal_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblUsuario.Text = Api.UsuarioNombre
    End Sub

    ' Cierra la sesión y vuelve a la pantalla de login
    Private Sub BtnCerrarSesion_Click(sender As Object, e As EventArgs) Handles BtnCerrarSesion.Click
        Registro.Anotar("LOGOUT", "Cierre de sesión")
        Application.Restart()
    End Sub

    ' Mete un formulario dentro de la zona blanca (como cambiar de módulo en Odoo)
    Private Sub AbrirPantalla(pantalla As Form)
        PnlContenido.Controls.Clear()
        pantalla.TopLevel = False
        pantalla.FormBorderStyle = FormBorderStyle.None
        pantalla.Dock = DockStyle.Fill
        PnlContenido.Controls.Add(pantalla)
        pantalla.Show()
    End Sub

    Private Sub BtnInventario_Click(sender As Object, e As EventArgs) Handles BtnInventario.Click
        Registro.Anotar("ABRIR", "Inventario")
        AbrirPantalla(New FrmProductos())
    End Sub

    Private Sub BtnClientes_Click(sender As Object, e As EventArgs) Handles BtnClientes.Click
        Registro.Anotar("ABRIR", "Clientes")
        AbrirPantalla(New FrmClientes())
    End Sub

    Private Sub BtnOportunidades_Click(sender As Object, e As EventArgs) Handles BtnOportunidades.Click
        Registro.Anotar("ABRIR", "Oportunidades")
        AbrirPantalla(New FrmOportunidades())
    End Sub

    Private Sub BtnPresupuestos_Click(sender As Object, e As EventArgs) Handles BtnPresupuestos.Click
        Registro.Anotar("ABRIR", "Presupuestos")
        AbrirPantalla(New FrmPresupuestos())
    End Sub
    Private Sub BtnInformes_Click(sender As Object, e As EventArgs) Handles BtnInformes.Click
        Registro.Anotar("ABRIR", "Informe de oportunidades")
        AbrirPantalla(New FrmInformeOportunidades())
    End Sub

    Private Sub BtnActividad_Click(sender As Object, e As EventArgs) Handles BtnActividad.Click
        Registro.Anotar("ABRIR", "Actividad")
        AbrirPantalla(New FrmActividad())
    End Sub
End Class