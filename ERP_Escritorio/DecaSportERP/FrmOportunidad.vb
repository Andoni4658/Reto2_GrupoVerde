Imports System.Net.Http

Public Class FrmOportunidad

    Private ReadOnly idOportunidad As Integer   ' 0 = alta nueva
    Private cambiado As Boolean = False
    Private presupuestoId As Integer = 0      ' 0 = la oportunidad aún no tiene presupuesto
    Private estadoActual As String = ""       ' abierta, ganada o perdida
    Public Sub New(Optional id As Integer = 0)
        InitializeComponent()
        idOportunidad = id
    End Sub

    Private Async Sub FrmOportunidad_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblError.Text = ""
        CboFase.Items.AddRange({"nueva", "calificada", "propuesta"})
        CboFase.SelectedIndex = 0
        CboTipoActuacion.Items.AddRange({"llamada", "reunion", "nota"})
        CboTipoActuacion.SelectedIndex = 0
        DtpFecha.Value = Date.Now
        DtpCierre.Value = Date.Today.AddMonths(1)

        Try
            ' 1. Llenar el desplegable de clientes: se ve el nombre, por dentro se guarda el id
            CboCliente.DataSource = Await Api.LeerAsync(Of List(Of Cliente))("api/clientes")
            CboCliente.DisplayMember = "Nombre"
            CboCliente.ValueMember = "Id"
            CboCliente.SelectedIndex = -1

            If idOportunidad = 0 Then
                Text = "Nueva oportunidad"
                LblEstado.Text = "Nueva"
                BtnGanar.Visible = False
                BtnPerder.Visible = False
                BtnReabrir.Visible = False
                BtnPresupuesto.Visible = False    ' primero hay que guardar la oportunidad
                PnlActuaciones.Visible = False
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
            If String.IsNullOrEmpty(o.FechaCierre) Then
                DtpCierre.Checked = False
            Else
                DtpCierre.Value = Date.ParseExact(o.FechaCierre, "yyyy-MM-dd", Nothing)
                DtpCierre.Checked = True
            End If
            MostrarEstado(o)
            Await BuscarPresupuesto()
            Await CargarActuaciones()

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
    ' Muestra el estado arriba, decide qué botones se ven y bloquea la edición si no está abierta
    Private Sub MostrarEstado(o As Oportunidad)
        Dim abierta As Boolean = (o.Estado = "abierta")
        estadoActual = o.Estado

        ' "ganada" -> "Ganada": primera letra en mayúscula y el resto igual
        Dim estado As String = o.Estado.Substring(0, 1).ToUpper() & o.Estado.Substring(1)
        LblEstado.Text = If(o.Estado = "perdida", "Perdida: " & o.MotivoPerdida, estado)

        ' Abierta: se puede ganar o perder. Perdida: solo reabrir. Ganada: nada.
        BtnGanar.Visible = abierta
        BtnPerder.Visible = abierta
        BtnReabrir.Visible = (o.Estado = "perdida")

        TxtTitulo.ReadOnly = Not abierta
        CboFase.Enabled = abierta
        NumValor.Enabled = abierta
        DtpCierre.Enabled = abierta
        BtnGuardar.Enabled = abierta
    End Sub

    Private Async Sub BtnGuardar_Click(sender As Object, e As EventArgs) Handles BtnGuardar.Click
        LblError.Text = ""

        If CboCliente.SelectedIndex < 0 Then
            MostrarError("Elige un cliente.", CboCliente) : Return
        End If
        If TxtTitulo.Text.Trim() = "" Then
            MostrarError("El título es obligatorio.", TxtTitulo) : Return
        End If

        Dim cierre As String = If(DtpCierre.Checked, DtpCierre.Value.ToString("yyyy-MM-dd"), "")

        BtnGuardar.Enabled = False

        Try
            If idOportunidad = 0 Then
                Dim nueva = Await Api.EnviarAsync(Of Oportunidad)("api/oportunidades", New With {
                    .ClienteId = CInt(CboCliente.SelectedValue),
                    .UsuarioId = Api.UsuarioId,
                    .Titulo = TxtTitulo.Text.Trim(),
                    .Fase = CboFase.Text,
                     .ValorEstimado = NumValor.Value,
                    .FechaCierre = cierre})
                Registro.Anotar("OPORTUNIDAD_ALTA", "Id " & nueva.Id & ": " & nueva.Titulo)
                Registro.Actividad("CRM", nueva.Id.ToString(), "CREAR_OPORTUNIDAD", "OK")
            Else
                Await Api.ModificarAsync(Of Oportunidad)("api/oportunidades/" & idOportunidad, New With {
                    .Titulo = TxtTitulo.Text.Trim(),
                    .Fase = CboFase.Text,
                     .ValorEstimado = NumValor.Value,
                    .FechaCierre = cierre})
                Registro.Anotar("OPORTUNIDAD_EDITAR", "Id " & idOportunidad & ": fase " & CboFase.Text)
                Registro.Actividad("CRM", idOportunidad.ToString(), "MODIFICAR_OPORTUNIDAD", "OK")
            End If
            DialogResult = DialogResult.OK   ' cierra la ficha; el listado se recarga

        Catch ex As ErrorApi
            ' El simulador ha rechazado los datos (400 o 409): marcar el campo que dice
            MostrarError(ex.Message, ControlDelCampo(ex.Campo))
            Registro.Actividad("CRM", If(idOportunidad = 0, "-", idOportunidad.ToString()),
                               If(idOportunidad = 0, "CREAR_OPORTUNIDAD", "MODIFICAR_OPORTUNIDAD"),
                               "ERROR " & ex.Codigo & ": " & ex.Message)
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
            Case "fecha_cierre" : Return DtpCierre
            Case "valor_estimado" : Return NumValor
            Case "tipo" : Return CboTipoActuacion
            Case "descripcion" : Return TxtDescripcion
            Case Else : Return Nothing
        End Select
    End Function

    Private Sub MostrarError(mensaje As String, campo As Control)
        LblError.Text = mensaje
        If campo IsNot Nothing Then campo.Focus()
    End Sub

    ' ---------------------------------------------------------
    ' Ganar / Perder / Reabrir
    ' Ganar NO confirma ningún presupuesto: son operaciones separadas (como en Odoo)
    ' ---------------------------------------------------------
    Private Async Sub BtnGanar_Click(sender As Object, e As EventArgs) Handles BtnGanar.Click
        Await CambiarEstado("ganar", New Object(), "OPORTUNIDAD_GANADA")
    End Sub

    Private Async Sub BtnPerder_Click(sender As Object, e As EventArgs) Handles BtnPerder.Click
        ' Odoo pide el motivo de la pérdida antes de marcarla
        Dim motivo As String = InputBox("¿Por qué se ha perdido esta oportunidad?",
                                        "Marcar como perdida").Trim()
        If motivo = "" Then Return   ' ha cancelado o no ha escrito nada
        Await CambiarEstado("perder", New With {.Motivo = motivo}, "OPORTUNIDAD_PERDIDA")
    End Sub

    Private Async Sub BtnReabrir_Click(sender As Object, e As EventArgs) Handles BtnReabrir.Click
        Await CambiarEstado("reabrir", New Object(), "OPORTUNIDAD_REABIERTA")
    End Sub

    ' Envía la operación al simulador y muestra cómo queda la oportunidad
    Private Async Function CambiarEstado(operacion As String, datos As Object, accionLog As String) As Task
        LblError.Text = ""
        Try
            Dim o = Await Api.EnviarAsync(Of Oportunidad)(
                "api/oportunidades/" & idOportunidad & "/" & operacion, datos)
            MostrarEstado(o)
            cambiado = True
            Await BuscarPresupuesto()
            Registro.Anotar(accionLog, "Id " & idOportunidad & ": " & o.Titulo)
            Registro.Actividad("CRM", idOportunidad.ToString(), accionLog, "OK")
        Catch ex As ErrorApi
            MostrarError(ex.Message, Nothing)     ' p. ej. 409: ya estaba ganada
            Registro.Actividad("CRM", idOportunidad.ToString(), accionLog, "ERROR " & ex.Codigo & ": " & ex.Message)
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        End Try
    End Function

    ' Si ha cambiado el estado, al cerrar con Cancelar o Esc el listado también se recarga
    Private Sub FrmOportunidad_FormClosing(sender As Object, e As FormClosingEventArgs) Handles MyBase.FormClosing
        If cambiado Then DialogResult = DialogResult.OK
    End Sub

    ' ---------------------------------------------------------
    ' Presupuesto de la oportunidad (como el botón "Presupuestos" de Odoo)
    ' ---------------------------------------------------------

    ' Busca el presupuesto de esta oportunidad (como máximo uno, sin contar los cancelados)
    Private Async Function BuscarPresupuesto() As Task
        BtnPresupuesto.Visible = False
        Dim documentos = Await Api.LeerAsync(Of List(Of Documento))(
            "api/documentos?oportunidad_id=" & idOportunidad)
        Dim doc = documentos.FirstOrDefault(Function(d) d.Estado <> "cancelado")

        If doc IsNot Nothing Then
            presupuestoId = doc.Id
            BtnPresupuesto.Text = If(doc.Tipo = "pedido", "Pedido ", "Presupuesto ") & doc.Id.ToString("'S'00000")
            BtnPresupuesto.Visible = True
        Else
            ' Sin presupuesto: solo se puede crear si la oportunidad sigue abierta
            presupuestoId = 0
            BtnPresupuesto.Text = "Nuevo presupuesto"
            BtnPresupuesto.Visible = (estadoActual = "abierta")
        End If
    End Function

    ' Abre el presupuesto que ya tiene, o uno nuevo con el cliente y la oportunidad ya puestos
    Private Async Sub BtnPresupuesto_Click(sender As Object, e As EventArgs) Handles BtnPresupuesto.Click
        Dim ficha As FrmPresupuesto
        If presupuestoId > 0 Then
            ficha = New FrmPresupuesto(presupuestoId)
        Else
            ficha = New FrmPresupuesto()
            ficha.ClienteInicial = CInt(CboCliente.SelectedValue)
            ficha.OportunidadInicial = idOportunidad
        End If

        Using ficha
            ficha.ShowDialog(Me)
        End Using

        ' Al volver, se consulta otra vez al simulador (puede que se haya creado o confirmado)
        Try
            Await BuscarPresupuesto()
        Catch ex As ErrorApi
            MostrarError(ex.Message, Nothing)
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        End Try
    End Sub

    ' ---------------------------------------------------------
    ' Actuaciones (seguimiento de la oportunidad)
    ' ---------------------------------------------------------

    ' Pide al simulador las actuaciones de esta oportunidad
    Private Async Function CargarActuaciones() As Task
        DgvActuaciones.DataSource = Await Api.LeerAsync(Of List(Of Actuacion))(
            "api/oportunidades/" & idOportunidad & "/actuaciones")

        DgvActuaciones.Columns("Id").Visible = False
        DgvActuaciones.Columns("OportunidadId").Visible = False
        DgvActuaciones.Columns("UsuarioId").Visible = False
        DgvActuaciones.Columns("Fecha").DefaultCellStyle.Format = "dd/MM/yyyy HH:mm"
        DgvActuaciones.Columns("Descripcion").HeaderText = "Descripción"
        DgvActuaciones.Columns("Descripcion").AutoSizeMode = DataGridViewAutoSizeColumnMode.Fill
    End Function

    Private Async Sub BtnAnadirActuacion_Click(sender As Object, e As EventArgs) Handles BtnAnadirActuacion.Click
        LblError.Text = ""
        If TxtDescripcion.Text.Trim() = "" Then
            MostrarError("Escribe una descripción de la actuación.", TxtDescripcion) : Return
        End If

        BtnAnadirActuacion.Enabled = False
        Try
            ' La fecha se envía como texto ISO, que es el formato del contrato
            Await Api.EnviarAsync(Of Actuacion)(
                "api/oportunidades/" & idOportunidad & "/actuaciones", New With {
                    .Tipo = CboTipoActuacion.Text,
                    .Fecha = DtpFecha.Value.ToString("yyyy-MM-ddTHH:mm:ss"),
                    .Descripcion = TxtDescripcion.Text.Trim(),
                    .UsuarioId = Api.UsuarioId})

            Registro.Anotar("ACTUACION_ALTA", "Oportunidad " & idOportunidad & ": " & CboTipoActuacion.Text)
            TxtDescripcion.Clear()
            Await CargarActuaciones()   ' se vuelve a consultar al simulador

        Catch ex As ErrorApi
            MostrarError(ex.Message, ControlDelCampo(ex.Campo))
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        Finally
            BtnAnadirActuacion.Enabled = True
        End Try
    End Sub

End Class