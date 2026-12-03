Imports MySqlConnector

Public Module BaseDatos
    ' La cadena se lee de conexion.txt, que no se sube a GitHub (está en el .gitignore).
    ' Cada uno crea el suyo copiando conexion.ejemplo.txt y poniendo su contraseña.
    Private ReadOnly Cadena As String =
        IO.File.ReadAllText(IO.Path.Combine(AppContext.BaseDirectory, "conexion.txt")).Trim()

    ' Ejecuta un SELECT y devuelve las filas en una tabla
    Public Function Consultar(sql As String, ParamArray parametros() As MySqlParameter) As DataTable
        Using con As New MySqlConnection(Cadena)
            Using cmd As New MySqlCommand(sql, con)
                cmd.Parameters.AddRange(parametros)
                Dim tabla As New DataTable()
                Using da As New MySqlDataAdapter(cmd)
                    da.Fill(tabla)
                End Using
                Return tabla
            End Using
        End Using
    End Function
    ' Ejecuta un INSERT, UPDATE o DELETE y devuelve cuántas filas ha cambiado
    Public Function Ejecutar(sql As String, ParamArray parametros() As MySqlParameter) As Integer
        Using con As New MySqlConnection(Cadena)
            con.Open()
            Using cmd As New MySqlCommand(sql, con)
                cmd.Parameters.AddRange(parametros)
                Return cmd.ExecuteNonQuery()
            End Using
        End Using
    End Function
    ' Usuario que ha iniciado sesión
    Public UsuarioId As Integer
    Public UsuarioNombre As String
End Module