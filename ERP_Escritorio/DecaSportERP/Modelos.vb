' Clases con la misma forma que el JSON del simulador (ver Documentacion/contrato_http.md).
' En VB van en PascalCase; Api.vb las convierte a snake_case (PrecioVenta <-> precio_venta).

Public Class Usuario
    Public Property Id As Integer
    Public Property Nombre As String
    Public Property Departamento As String
End Class

Public Class Producto
    Public Property Id As Integer
    Public Property Codigo As String
    Public Property Nombre As String
    Public Property TipoProducto As String
    Public Property PrecioVenta As Decimal
    Public Property StockActual As Decimal
End Class

' Lo que devuelve el simulador cuando algo va mal: { campo, mensaje }
Public Class RespuestaError
    Public Property Campo As String
    Public Property Mensaje As String
End Class

' Error que lanza Api.vb cuando el simulador responde 400, 401, 404 o 409
Public Class ErrorApi
    Inherits Exception

    Public ReadOnly Property Codigo As Integer
    Public ReadOnly Property Campo As String

    Public Sub New(codigo As Integer, campo As String, mensaje As String)
        MyBase.New(mensaje)
        Me.Codigo = codigo
        Me.Campo = campo
    End Sub
End Class