Imports MySqlConnector
Imports System.Security.Cryptography
Imports System.Text

Public Class FrmLogin

    Private Sub BtnEntrar_Click(sender As Object, e As EventArgs) Handles BtnEntrar.Click
        LblError.Text = ""

        ' 1. Comprobar que ha escrito algo
        If TxtEmail.Text.Trim() = "" OrElse TxtPassword.Text = "" Then
            LblError.Text = "Escribe el email y la contraseña."
            Return
        End If

        ' 2. Calcular el hash SHA-256 de la contraseña escrita
        Dim hash As String = Convert.ToHexString(
            SHA256.HashData(Encoding.UTF8.GetBytes(TxtPassword.Text))).ToLower()

        Try
            ' 3. Buscar un usuario activo con ese email y ese hash
            Dim filas = BaseDatos.Consultar(
                "SELECT id, nombre FROM usuarios " &
                "WHERE email = @email AND password_hash = @hash AND activo = TRUE",
                New MySqlParameter("@email", TxtEmail.Text.Trim()),
                New MySqlParameter("@hash", hash))

            If filas.Rows.Count = 0 Then
                Registro.Anotar("LOGIN_ERROR", "Email: " & TxtEmail.Text.Trim())
                LblError.Text = "Email o contraseña incorrectos."
                TxtPassword.Clear()
                TxtPassword.Focus()
                Return
            End If

            ' 4. Guardar quién ha entrado
            BaseDatos.UsuarioId = CInt(filas.Rows(0)("id"))
            BaseDatos.UsuarioNombre = filas.Rows(0)("nombre").ToString()
            Registro.Anotar("LOGIN_OK", "Inicio de sesión")

            ' De momento solo un mensaje; luego abriremos la ventana principal
            Dim principal As New FrmPrincipal()
            principal.Show()
            Me.Hide()

        Catch ex As MySqlException
            LblError.Text = "No se puede conectar con la base de datos."
        End Try
    End Sub

End Class