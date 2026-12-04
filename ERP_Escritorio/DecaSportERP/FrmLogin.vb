Imports System.Net.Http

Public Class FrmLogin

    Private Async Sub BtnEntrar_Click(sender As Object, e As EventArgs) Handles BtnEntrar.Click
        LblError.Text = ""

        ' 1. Comprobar que ha escrito algo
        If TxtEmail.Text.Trim() = "" OrElse TxtPassword.Text = "" Then
            LblError.Text = "Escribe el email y la contraseña."
            Return
        End If

        BtnEntrar.Enabled = False   ' evita pulsar dos veces mientras espera
        Try
            ' 2. Enviar email y contraseña al simulador (él calcula el hash y lo comprueba)
            Dim usuario = Await Api.EnviarAsync(Of Usuario)("api/login",
                New With {.Email = TxtEmail.Text.Trim(), .Password = TxtPassword.Text})

            ' 3. Guardar quién ha entrado y abrir la ventana principal
            Api.UsuarioId = usuario.Id
            Api.UsuarioNombre = usuario.Nombre
            Registro.Anotar("LOGIN_OK", "Inicio de sesión")

            Dim principal As New FrmPrincipal()
            principal.Show()
            Me.Hide()

        Catch ex As ErrorApi
            ' El simulador ha respondido 401: email o contraseña incorrectos
            Registro.Anotar("LOGIN_ERROR", "Email: " & TxtEmail.Text.Trim())
            LblError.Text = ex.Message
            TxtPassword.Clear()
            TxtPassword.Focus()
        Catch ex As HttpRequestException
            LblError.Text = Api.SinConexion
        Catch ex As TaskCanceledException
            LblError.Text = Api.SinConexion
        Finally
            BtnEntrar.Enabled = True
        End Try
    End Sub

End Class