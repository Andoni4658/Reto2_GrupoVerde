Imports System.Net.Http

Public Class FrmCliente

    Private ReadOnly idCliente As Integer   ' 0 = alta nueva

    Public Sub New(Optional id As Integer = 0)
        InitializeComponent()
        idCliente = id
    End Sub

    ' Si es una edición, pide el cliente al simulador y rellena los campos
    Private Async Sub FrmCliente_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblError.Text = ""
        If idCliente = 0 Then
            Text = "Nuevo cliente"
            Return
        End If

        Text = "Editar cliente"
        Try
            Dim c = Await Api.LeerAsync(Of Cliente)("api/clientes/" & idCliente)
            TxtNombre.Text = c.Nombre
            TxtNif.Text = c.Nif
            TxtContacto.Text = c.Contacto
            TxtEmail.Text = c.Email
            TxtTelefono.Text = c.Telefono
            TxtCiudad.Text = c.Ciudad
            TxtPais.Text = c.Pais
        Catch ex As ErrorApi
            MessageBox.Show(ex.Message, "Cliente", MessageBoxButtons.OK, MessageBoxIcon.Warning)  ' 404
            DialogResult = DialogResult.Cancel
        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        End Try
    End Sub

    Private Async Sub BtnGuardar_Click(sender As Object, e As EventArgs) Handles BtnGuardar.Click
        LblError.Text = ""

        ' 1. Validar en la app antes de enviar (respuesta rápida al usuario)
        If TxtNombre.Text.Trim() = "" Then
            MostrarError("El nombre es obligatorio.", TxtNombre) : Return
        End If
        If TxtNif.Text.Trim() = "" Then
            MostrarError("El NIF es obligatorio.", TxtNif) : Return
        End If

        Dim datos As New Cliente With {
            .Nombre = TxtNombre.Text.Trim(),
            .Nif = TxtNif.Text.Trim().ToUpper(),
            .Contacto = TxtContacto.Text.Trim(),
            .Email = TxtEmail.Text.Trim(),
            .Telefono = TxtTelefono.Text.Trim(),
            .Ciudad = TxtCiudad.Text.Trim(),
            .Pais = TxtPais.Text.Trim(),
            .UsuarioComercialId = Api.UsuarioId
        }

        ' 2. Enviar al simulador: POST si es nuevo, PUT si es edición
        BtnGuardar.Enabled = False
        Try
            If idCliente = 0 Then
                Dim nuevo = Await Api.EnviarAsync(Of Cliente)("api/clientes", datos)
                Registro.Anotar("CLIENTE_ALTA", "Id " & nuevo.Id & ": " & nuevo.Nombre)
            Else
                Await Api.ModificarAsync(Of Cliente)("api/clientes/" & idCliente, datos)
                Registro.Anotar("CLIENTE_EDITAR", "Id " & idCliente & ": " & datos.Nombre)
            End If
            DialogResult = DialogResult.OK   ' cierra la ficha; el listado se recarga

        Catch ex As ErrorApi
            ' El simulador ha rechazado los datos (400 o 409): marcar el campo que dice
            MostrarError(ex.Message, ControlDelCampo(ex.Campo))
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        Finally
            BtnGuardar.Enabled = True
        End Try
    End Sub

    ' Traduce el "campo" del error del simulador al TextBox de la ficha
    Private Function ControlDelCampo(campo As String) As Control
        Select Case campo
            Case "nombre" : Return TxtNombre
            Case "nif" : Return TxtNif
            Case "email" : Return TxtEmail
            Case Else : Return Nothing
        End Select
    End Function

    Private Sub MostrarError(mensaje As String, campo As Control)
        LblError.Text = mensaje
        If campo IsNot Nothing Then campo.Focus()
    End Sub

End Class
