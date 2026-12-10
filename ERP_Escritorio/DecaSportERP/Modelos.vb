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
Public Class Cliente
    Public Property Id As Integer
    Public Property Nombre As String
    Public Property Nif As String
    Public Property Contacto As String
    Public Property Email As String
    Public Property Telefono As String
    Public Property Ciudad As String
    Public Property Pais As String
    Public Property UsuarioComercialId As Integer
End Class

Public Class Oportunidad
    Public Property Id As Integer
    Public Property ClienteId As Integer
    Public Property ClienteNombre As String
    Public Property UsuarioId As Integer
    Public Property Titulo As String
    Public Property Fase As String
    Public Property Estado As String
    Public Property ValorEstimado As Decimal
    Public Property FechaCreacion As Date
    Public Property FechaCierre As String
    Public Property MotivoPerdida As String
End Class
Public Class Actuacion
    Public Property Id As Integer
    Public Property OportunidadId As Integer
    Public Property Tipo As String
    Public Property Fecha As Date
    Public Property Descripcion As String
    Public Property UsuarioId As Integer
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

Public Class LineaDocumento
    Public Property ProductoId As Integer
    Public Property ProductoNombre As String
    Public Property Descripcion As String
    Public Property Cantidad As Decimal
    Public Property PrecioUnitario As Decimal
    Public Property Iva As Integer
    Public Property Subtotal As Decimal
End Class

' Presupuesto o pedido (es el mismo documento: al confirmar cambia el tipo, no el id)
Public Class Documento
    Public Property Id As Integer
    Public Property Tipo As String
    Public Property Estado As String
    Public Property ClienteId As Integer
    Public Property ClienteNombre As String
    Public Property OportunidadId As Integer?      ' el ? permite que venga vacío (null)
    Public Property UsuarioId As Integer
    Public Property Fecha As Date
    Public Property FechaValidez As String
    Public Property Lineas As List(Of LineaDocumento)
    Public Property BaseImponible As Decimal
    Public Property TotalIva As Decimal
    Public Property Total As Decimal
End Class
