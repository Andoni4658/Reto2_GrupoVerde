Public Class FrmPrincipal

    ' Al abrirse, muestra quién ha iniciado sesión
    Private Sub FrmPrincipal_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblUsuario.Text = BaseDatos.UsuarioNombre
    End Sub

    ' Cierra la sesión y vuelve a la pantalla de login
    Private Sub BtnCerrarSesion_Click(sender As Object, e As EventArgs) Handles BtnCerrarSesion.Click
        Application.Restart()
    End Sub

End Class