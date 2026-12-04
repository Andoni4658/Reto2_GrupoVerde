Imports System.Net.Http

Public Class FrmOportunidad

    Private ReadOnly idOportunidad As Integer   ' 0 = alta nueva

    Public Sub New(Optional id As Integer = 0)
        InitializeComponent()
        idOportunidad = id
    End Sub

    Private Async Sub FrmOportunidad_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblError.Text = ""
        CboFase.Items.AddRange({"nueva", "calificada", "propuesta"})
        CboFase.SelectedIndex = 0

        Try
            ' 1. Llenar el desplegable de clientes: se ve el nombre, por dentro se guarda el id
            CboCliente.DataSource = Await Api.LeerAsync(Of List(Of Cliente))("api/clientes")
            CboCliente.DisplayMember = "Nombre"
            CboCliente.ValueMember = "Id"
            CboCliente.SelectedIndex = -1

            If idOportunidad = 0 Then
                Text = "Nueva oportunidad"
                LblEstado.Text = "Nueva"
                Return
            End If

            ' 2. Si es una edición, pedir la oportunidad y rellenar los campos
            Text = "Oportunidad"
            Dim o = Await Api.LeerAsync(Of Oportunidad)("api/oportunidades/" & idOportunidad)
            CboCliente.SelectedValue = o.ClienteId
            CboCliente.Enabled = False          ' el cliente no se cambia una vez creada
            TxtTitulo.Text = o.Titulo
            CboFase.Text = o.Fase
            NumValor.Value = o.ValorEstimado
            MostrarEstado(o)

        Catch ex As ErrorApi
            MessageBox.Show(ex.Message, "Oportunidad", MessageBoxButtons.OK, MessageBoxIcon.Warning)
            DialogResult = DialogResult.Cancel
        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        End Try
    End Sub

    ' Muestra el estado arriba y bloquea la edición si ya no está abierta (el simulador daría 409)
    Private Sub MostrarEstado(o As Oportunidad)
        Dim abierta As Boolean = (o.Estado = "abierta")
        LblEstado.Text = If(o.Estado = "perdida",
                            "Perdida: " & o.MotivoPerdida,
                            StrConv(o.Estado, VbStrConv.ProperCase))
        TxtTitulo.ReadOnly = Not abierta
        CboFase.Enabled = abierta
        NumValor.Enabled = abierta
        BtnGuardar.Enabled = abierta
    End Sub

    Private Async Sub BtnGuardar_Click(sender As Object, e As EventArgs) Handles BtnGuardar.Click
        LblError.Text = ""

        ' 1. Validar en la app
        If CboCliente.SelectedIndex < 0 Then
            MostrarError("Elige un cliente.", CboCliente) : Return
        End If
        If TxtTitulo.Text.Trim() = "" Then
            MostrarError("El título es obligatorio.", TxtTitulo) : Return
        End If

        ' 2. Enviar al simulador: POST si es nueva, PUT si es edición
        BtnGuardar.Enabled = False
        Try
            If idOportunidad = 0 Then
                Dim nueva = Await Api.EnviarAsync(Of Oportunidad)("api/oportunidades", New With {
                    .ClienteId = CInt(CboCliente.SelectedValue),
                    .UsuarioId = Api.UsuarioId,
                    .Titulo = TxtTitulo.Text.Trim(),
                    .Fase = CboFase.Text,
                    .ValorEstimado = NumValor.Value})
                Registro.Anotar("OPORTUNIDAD_ALTA", "Id " & nueva.Id & ": " & nueva.Titulo)
            Else
                Await Api.ModificarAsync(Of Oportunidad)("api/oportunidades/" & idOportunidad, New With {
                    .Titulo = TxtTitulo.Text.Trim(),
                    .Fase = CboFase.Text,
                    .ValorEstimado = NumValor.Value})
                Registro.Anotar("OPORTUNIDAD_EDITAR", "Id " & idOportunidad & ": fase " & CboFase.Text)
            End If
            DialogResult = DialogResult.OK   ' cierra la ficha; el listado se recarga

        Catch ex As ErrorApi
            ' El simulador ha rechazado los datos (400 o 409): marcar el campo que dice
            MostrarError(ex.Message, ControlDelCampo(ex.Campo))
            BtnGuardar.Enabled = True
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
            BtnGuardar.Enabled = True
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
            BtnGuardar.Enabled = True
        End Try
    End Sub

    ' Traduce el "campo" del error del simulador al control de la ficha
    Private Function ControlDelCampo(campo As String) As Control
        Select Case campo
            Case "cliente_id" : Return CboCliente
            Case "titulo" : Return TxtTitulo
            Case "fase" : Return CboFase
            Case "valor_estimado" : Return NumValor
            Case Else : Return Nothing
        End Select
    End Function

    Private Sub MostrarError(mensaje As String, campo As Control)
        LblError.Text = mensaje
        If campo IsNot Nothing Then campo.Focus()
    End Sub

End Class