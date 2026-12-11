Imports System.ComponentModel
Imports System.IO
Imports System.Text

Public Module Registro

    ' Fichero de texto plano donde se guarda el uso de la aplicación
    Public ReadOnly RutaLog As String = Path.Combine(AppContext.BaseDirectory, "registro_uso.txt")

    ' Registro de actividad: lo escribe y lo lee el programa Java RegistroActividad.jar
    Public ReadOnly RutaJar As String = Path.Combine(AppContext.BaseDirectory, "RegistroActividad.jar")
    Public ReadOnly RutaActividad As String = Path.Combine(AppContext.BaseDirectory, "actividad.log")

    ' Añade una línea al final del fichero: fecha;usuario;acción;detalle
    Public Sub Anotar(accion As String, detalle As String)
        Dim usuario As String = If(String.IsNullOrEmpty(Api.UsuarioNombre), "-", Api.UsuarioNombre)
        ' El ; separa los campos, así que no puede ir dentro del detalle
        Dim linea As String = Date.Now.ToString("yyyy-MM-dd HH:mm:ss") & ";" &
                              usuario & ";" & accion & ";" & detalle.Replace(";", ",")
        Try
            File.AppendAllText(RutaLog, linea & Environment.NewLine)
        Catch ex As IOException
            ' Si no se puede escribir el registro, la aplicación sigue funcionando
        End Try
    End Sub

    ' Pide al .jar que añada una entrada: fecha y hora (la pone Java);módulo;id;operación;resultado
    ' Si Java no está instalado o falla, la aplicación sigue funcionando
    Public Sub Actividad(modulo As String, id As String, operacion As String, resultado As String)
        Try
            LlamarJar("escribir", RutaActividad, modulo, id, operacion, resultado)
        Catch ex As Win32Exception
            ' No se encuentra java.exe
        Catch ex As IOException
            ' El .jar ha devuelto un error
        End Try
    End Sub

    ' Pide al .jar las últimas entradas (la más nueva primero). Cada una viene como un array de 5 textos.
    ' Lanza Win32Exception si no está Java e IOException si el .jar falla: la pantalla lo muestra.
    Public Function UltimasActividades(cuantas As Integer) As List(Of String())
        Dim entradas As New List(Of String())
        Dim texto As String = LlamarJar("leer", RutaActividad, cuantas.ToString())
        For Each linea In texto.Split({vbCrLf, vbLf}, StringSplitOptions.RemoveEmptyEntries)
            Dim partes() As String = linea.Split(";"c)
            If partes.Length = 5 Then entradas.Add(partes)
        Next
        Return entradas
    End Function

    ' Ejecuta "java -jar RegistroActividad.jar ..." sin abrir ventana y devuelve lo que escribe
    Private Function LlamarJar(ParamArray argumentos() As String) As String
        Dim info As New ProcessStartInfo("java")
        info.ArgumentList.Add("-jar")
        info.ArgumentList.Add(RutaJar)
        For Each argumento In argumentos
            info.ArgumentList.Add(argumento)      ' ArgumentList pone las comillas si hay espacios
        Next
        info.UseShellExecute = False
        info.CreateNoWindow = True
        info.RedirectStandardOutput = True
        info.RedirectStandardError = True
        info.StandardOutputEncoding = Encoding.UTF8

        Using proceso As Process = Process.Start(info)
            Dim salida As String = proceso.StandardOutput.ReadToEnd()
            Dim errores As String = proceso.StandardError.ReadToEnd()
            proceso.WaitForExit()
            If proceso.ExitCode <> 0 Then
                Throw New IOException((salida & " " & errores).Trim())
            End If
            Return salida
        End Using
    End Function

End Module