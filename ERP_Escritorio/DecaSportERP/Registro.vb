Imports System.IO

Public Module Registro

    ' Fichero de texto plano donde se guarda el uso de la aplicación
    Public ReadOnly RutaLog As String = Path.Combine(AppContext.BaseDirectory, "registro_uso.txt")

    ' Añade una línea al final del fichero: fecha;usuario;acción;detalle
    Public Sub Anotar(accion As String, detalle As String)
        Dim usuario As String = If(String.IsNullOrEmpty(BaseDatos.UsuarioNombre), "-", BaseDatos.UsuarioNombre)
        ' El ; separa los campos, así que no puede ir dentro del detalle
        Dim linea As String = Date.Now.ToString("yyyy-MM-dd HH:mm:ss") & ";" &
                              usuario & ";" & accion & ";" & detalle.Replace(";", ",")
        Try
            File.AppendAllText(RutaLog, linea & Environment.NewLine)
        Catch ex As IOException
            ' Si no se puede escribir el registro, la aplicación sigue funcionando
        End Try
    End Sub

End Module