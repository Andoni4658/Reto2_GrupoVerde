Imports System.Net.Http
Imports System.Net.Http.Json
Imports System.Text.Json

' Sustituye a BaseDatos.vb: en vez de hablar con MySQL, habla con el simulador por HTTP
Public Module Api

    ' Una sola conexión HttpClient para toda la aplicación
    Private ReadOnly Cliente As New HttpClient() With {
        .BaseAddress = New Uri("http://127.0.0.1:3001/"),
        .Timeout = TimeSpan.FromSeconds(5)
    }

    ' Convierte los nombres: PrecioVenta (VB) <-> precio_venta (JSON)
    Private ReadOnly OpcionesJson As New JsonSerializerOptions With {
        .PropertyNamingPolicy = JsonNamingPolicy.SnakeCaseLower,
        .PropertyNameCaseInsensitive = True
    }

    Public Const SinConexion As String =
        "No se puede conectar con el servidor. Compruebe que el simulador está en marcha."

    ' Usuario que ha iniciado sesión
    Public UsuarioId As Integer
    Public UsuarioNombre As String

    ' GET: consulta datos
    Public Async Function LeerAsync(Of T)(ruta As String) As Task(Of T)
        Dim respuesta = Await Cliente.GetAsync(ruta)
        Await ComprobarAsync(respuesta)
        Return Await respuesta.Content.ReadFromJsonAsync(Of T)(OpcionesJson)
    End Function

    ' POST: altas y operaciones (login, ganar, confirmar...)
    Public Async Function EnviarAsync(Of T)(ruta As String, datos As Object) As Task(Of T)
        Dim respuesta = Await Cliente.PostAsJsonAsync(ruta, datos, OpcionesJson)
        Await ComprobarAsync(respuesta)
        Return Await respuesta.Content.ReadFromJsonAsync(Of T)(OpcionesJson)
    End Function

    ' PUT: modificaciones
    Public Async Function ModificarAsync(Of T)(ruta As String, datos As Object) As Task(Of T)
        Dim respuesta = Await Cliente.PutAsJsonAsync(ruta, datos, OpcionesJson)
        Await ComprobarAsync(respuesta)
        Return Await respuesta.Content.ReadFromJsonAsync(Of T)(OpcionesJson)
    End Function

    ' Si el simulador responde con error, lee { campo, mensaje } y lanza un ErrorApi
    Private Async Function ComprobarAsync(respuesta As HttpResponseMessage) As Task
        If respuesta.IsSuccessStatusCode Then Return
        Dim fallo = Await respuesta.Content.ReadFromJsonAsync(Of RespuestaError)(OpcionesJson)
        Throw New ErrorApi(CInt(respuesta.StatusCode), fallo.Campo, fallo.Mensaje)
    End Function

End Module