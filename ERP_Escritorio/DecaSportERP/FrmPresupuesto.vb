Imports System.ComponentModel
Imports System.Globalization
Imports System.Net.Http

Public Class FrmPresupuesto

    Private ReadOnly idDocumento As Integer                       ' 0 = presupuesto nuevo
    Private ReadOnly lineas As New BindingList(Of LineaDocumento)  ' las líneas que se ven en la tabla
    Private oportunidades As New List(Of Oportunidad)              ' todas, para filtrarlas por cliente
    Private listo As Boolean = False                               ' evita eventos mientras se carga

    ' Formato de moneda fijo para los importes de la ficha.
    Private Shared ReadOnly CulturaEuros As CultureInfo = CultureInfo.GetCultureInfo("es-ES")
    Private editable As Boolean = True
    Private guardando As Boolean
    ' Una oportunidad puede abrir el alta con su cliente y su identificador ya elegidos.
    Public ClienteInicial As Integer = 0
    Public OportunidadInicial As Integer = 0
    Private cambiado As Boolean = False   ' True si se confirma o cancela: al cerrar, el listado se recarga

    ' Sin argumentos para abrir la ficha nueva y para el diseñador de Visual Studio.
    Public Sub New()
        Me.New(0)
    End Sub

    Public Sub New(id As Integer)
        InitializeComponent()
        idDocumento = id
        ActualizarControles()
    End Sub

    Private Async Sub FrmPresupuesto_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        LblError.Text = ""
        CboIva.Items.AddRange({"21", "10", "4", "0"})
        CboIva.SelectedIndex = 0

        ' La tabla muestra la lista de líneas: al añadir o quitar, se actualiza sola
        DgvLineas.DataSource = lineas
        DgvLineas.DefaultCellStyle.FormatProvider = CulturaEuros
        DgvLineas.Columns("ProductoId").Visible = False
        DgvLineas.Columns("ProductoNombre").HeaderText = "Producto"
        DgvLineas.Columns("Descripcion").HeaderText = "Descripción (editable)"
        DgvLineas.ReadOnly = False
        DgvLineas.Columns("PrecioUnitario").HeaderText = "Precio"
        DgvLineas.Columns("PrecioUnitario").DefaultCellStyle.Format = "C2"
        DgvLineas.Columns("Iva").HeaderText = "IVA %"
        DgvLineas.Columns("Subtotal").DefaultCellStyle.Format = "C2"

        Try
            ' 1. Datos para los desplegables
            CboCliente.DataSource = Await Api.LeerAsync(Of List(Of Cliente))("api/clientes")
            CboCliente.DisplayMember = "Nombre"
            CboCliente.ValueMember = "Id"
            CboCliente.SelectedIndex = -1

            CboProducto.DataSource = Await Api.LeerAsync(Of List(Of Producto))("api/productos")
            CboProducto.DisplayMember = "Nombre"
            CboProducto.ValueMember = "Id"

            oportunidades = Await Api.LeerAsync(Of List(Of Oportunidad))("api/oportunidades?estado=todas")

            If idDocumento = 0 Then
                ' 2a. Presupuesto nuevo
                Text = "Nuevo presupuesto"
                LblEstado.Text = "Presupuesto · Borrador"
                LblFecha.Text = Date.Now.ToString("dd/MM/yyyy")
                DtpValidez.Value = Date.Today.AddDays(30)
                BtnConfirmar.Visible = False      ' aun no esta guardado: no se puede confirmar ni cancelar
                BtnCancelarDocumento.Visible = False
                BtnInforme.Visible = False    ' el informe solo existe después de guardar
                If ClienteInicial > 0 Then CboCliente.SelectedValue = ClienteInicial
                ' Primero se filtran las oportunidades del cliente; después se elige la correcta.
                CargarOportunidadesDelCliente()
                If OportunidadInicial > 0 Then CboOportunidad.SelectedValue = OportunidadInicial
            Else
                ' 2b. Presupuesto o pedido existente: pedirlo al simulador y rellenar la ficha
                Dim d = Await Api.LeerAsync(Of Documento)("api/documentos/" & idDocumento)
                Text = If(d.Tipo = "pedido", "Pedido ", "Presupuesto ") & d.Id.ToString("'S'00000")
                CboCliente.SelectedValue = d.ClienteId
                CargarOportunidadesDelCliente()
                CboOportunidad.SelectedValue = If(d.OportunidadId, 0)
                LblFecha.Text = d.Fecha.ToString("dd/MM/yyyy")
                If Not String.IsNullOrEmpty(d.FechaValidez) Then
                    DtpValidez.Value = Date.ParseExact(d.FechaValidez, "yyyy-MM-dd", Nothing)
                End If
                For Each l In d.Lineas
                    lineas.Add(l)
                Next
                MostrarEstado(d)
                BtnInforme.Visible = True
            End If

            ActualizarTotales()
            listo = True
            ActualizarControles()

        Catch ex As ErrorApi
            MessageBox.Show(ex.Message, "Presupuesto", MessageBoxButtons.OK, MessageBoxIcon.Warning)
            DialogResult = DialogResult.Cancel
        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
            DialogResult = DialogResult.Cancel
        End Try
    End Sub

    ' Rellena el desplegable de oportunidades con las del cliente elegido (y "(Ninguna)")
    Private Sub CargarOportunidadesDelCliente()
        Dim lista As New List(Of Oportunidad)
        lista.Add(New Oportunidad With {.Id = 0, .Titulo = "(Ninguna)"})
        If CboCliente.SelectedValue IsNot Nothing Then
            Dim idCliente As Integer = CInt(CboCliente.SelectedValue)
            lista.AddRange(oportunidades.Where(Function(o) o.ClienteId = idCliente))
        End If
        CboOportunidad.DataSource = lista
        CboOportunidad.DisplayMember = "Titulo"
        CboOportunidad.ValueMember = "Id"
    End Sub

    Private Sub CboCliente_SelectedIndexChanged(sender As Object, e As EventArgs) Handles CboCliente.SelectedIndexChanged
        If listo Then CargarOportunidadesDelCliente()
    End Sub

    ' Al elegir un producto, se propone su precio de venta del catálogo
    Private Sub CboProducto_SelectedIndexChanged(sender As Object, e As EventArgs) Handles CboProducto.SelectedIndexChanged
        Dim p = TryCast(CboProducto.SelectedItem, Producto)
        If p IsNot Nothing Then NumPrecio.Value = Math.Clamp(p.PrecioVenta, NumPrecio.Minimum, NumPrecio.Maximum)
    End Sub

    ' ---------------------------------------------------------
    ' Líneas
    ' ---------------------------------------------------------
    Private Sub BtnAnadirLinea_Click(sender As Object, e As EventArgs) Handles BtnAnadirLinea.Click
        LblError.Text = ""
        Dim p = TryCast(CboProducto.SelectedItem, Producto)
        If p Is Nothing Then
            MostrarError("Elige un producto.", CboProducto) : Return
        End If

        lineas.Add(New LineaDocumento With {
            .ProductoId = p.Id,
            .ProductoNombre = p.Nombre,
            .Descripcion = p.Nombre,
            .Cantidad = NumCantidad.Value,
            .PrecioUnitario = NumPrecio.Value,
            .Iva = CInt(CboIva.Text),
            .Subtotal = Math.Round(NumCantidad.Value * NumPrecio.Value, 2, MidpointRounding.AwayFromZero)})

        ActualizarTotales()
        NumCantidad.Value = 1
        CboProducto.Focus()
    End Sub

    Private Sub BtnQuitarLinea_Click(sender As Object, e As EventArgs) Handles BtnQuitarLinea.Click
        LblError.Text = ""
        Dim lineaSeleccionada = TryCast(DgvLineas.CurrentRow?.DataBoundItem, LineaDocumento)
        If lineaSeleccionada Is Nothing Then
            MostrarError("Selecciona la línea que quieres quitar.", DgvLineas) : Return
        End If
        lineas.Remove(lineaSeleccionada)
        ActualizarTotales()
    End Sub

    ' Mismo cálculo que el simulador: base = suma de subtotales; IVA = subtotal x IVA / 100
    Private Sub ActualizarTotales()
        Dim base As Decimal = lineas.Sum(Function(l) l.Subtotal)
        Dim iva As Decimal = Math.Round(lineas.Sum(Function(l) l.Subtotal * l.Iva / 100D), 2, MidpointRounding.AwayFromZero)
        LblBase.Text = "Base imponible: " & base.ToString("C2", CulturaEuros)
        LblIva.Text = "IVA: " & iva.ToString("C2", CulturaEuros)
        LblTotal.Text = "Total: " & (base + iva).ToString("C2", CulturaEuros)
    End Sub

    ' Solo se puede editar un presupuesto en borrador (si no, el simulador responde 409)
    Private Sub MostrarEstado(d As Documento)
        Dim estado As String = d.Estado.Substring(0, 1).ToUpper() & d.Estado.Substring(1)
        LblEstado.Text = If(d.Tipo = "pedido", "Pedido", "Presupuesto") & " · " & estado

        editable = (d.Estado = "borrador")
        LblValidezTitulo.Visible = (d.Tipo = "presupuesto")
        DtpValidez.Visible = (d.Tipo = "presupuesto")

        ' Confirmar: solo un presupuesto en borrador. Cancelar: todo lo que no este ya cancelado.
        BtnConfirmar.Visible = (d.Estado = "borrador")
        BtnCancelarDocumento.Visible = (d.Estado <> "cancelado")
        BtnCancelarDocumento.Text = If(d.Tipo = "pedido", "Cancelar pedido", "Cancelar presupuesto")
        Text = If(d.Tipo = "pedido", "Pedido ", "Presupuesto ") & d.Id.ToString("'S'00000")
    End Sub

    ' Bloquea la edición antes de cargar, mientras se guarda y fuera de borrador.
    Private Sub ActualizarControles()
        Dim permitirCambios As Boolean = listo AndAlso editable AndAlso Not guardando
        CboCliente.Enabled = permitirCambios
        CboOportunidad.Enabled = permitirCambios
        CboProducto.Enabled = permitirCambios
        NumCantidad.Enabled = permitirCambios
        NumPrecio.Enabled = permitirCambios
        CboIva.Enabled = permitirCambios
        DtpValidez.Enabled = permitirCambios
        BtnAnadirLinea.Enabled = permitirCambios
        BtnQuitarLinea.Enabled = permitirCambios
        BtnGuardar.Enabled = permitirCambios
        BtnCancelar.Enabled = Not guardando
        BtnConfirmar.Enabled = Not guardando
        BtnCancelarDocumento.Enabled = Not guardando
        BtnInforme.Enabled = listo AndAlso Not guardando
    End Sub

    ' ---------------------------------------------------------
    ' Guardar: POST si es nuevo, PUT si es edición
    ' ---------------------------------------------------------
    Private Async Sub BtnGuardar_Click(sender As Object, e As EventArgs) Handles BtnGuardar.Click
        LblError.Text = ""

        ' 1. Validar en la app
        If CboCliente.SelectedIndex < 0 Then
            MostrarError("Elige un cliente.", CboCliente) : Return
        End If
        If lineas.Count = 0 Then
            MostrarError("Añade al menos una línea.", CboProducto) : Return
            If idDocumento = 0 AndAlso DtpValidez.Value.Date < Date.Today Then
                MostrarError("La fecha de validez no puede ser anterior a hoy.", DtpValidez) : Return
            End If
        End If

        ' 2. Preparar los datos como dice el contrato (la oportunidad es opcional)
        Dim idOportunidad As Integer? = Nothing
        If CboOportunidad.SelectedValue IsNot Nothing AndAlso CInt(CboOportunidad.SelectedValue) > 0 Then
            idOportunidad = CInt(CboOportunidad.SelectedValue)
        End If

        Dim datos = New With {
            .ClienteId = CInt(CboCliente.SelectedValue),
            .OportunidadId = idOportunidad,
            .UsuarioId = Api.UsuarioId,
            .FechaValidez = DtpValidez.Value.ToString("yyyy-MM-dd"),
            .Lineas = lineas.Select(Function(l) New With {
                .ProductoId = l.ProductoId,
                .Descripcion = l.Descripcion,
                .Cantidad = l.Cantidad,
                .PrecioUnitario = l.PrecioUnitario,
                .Iva = l.Iva}).ToList()}

        ' 3. Enviar al simulador
        guardando = True
        ActualizarControles()
        Try
            If idDocumento = 0 Then
                Dim nuevo = Await Api.EnviarAsync(Of Documento)("api/documentos", datos)
                Registro.Anotar("PRESUPUESTO_ALTA", nuevo.Id.ToString("'S'00000") & ": " & nuevo.Total.ToString("C2", CulturaEuros))
                Registro.Actividad("VENTAS", nuevo.Id.ToString("'S'00000"), "CREAR_PRESUPUESTO", "OK")
            Else
                Dim editado = Await Api.ModificarAsync(Of Documento)("api/documentos/" & idDocumento, datos)
                Registro.Anotar("PRESUPUESTO_EDITAR", editado.Id.ToString("'S'00000") & ": " & editado.Total.ToString("C2", CulturaEuros))
                Registro.Actividad("VENTAS", editado.Id.ToString("'S'00000"), "MODIFICAR_PRESUPUESTO", "OK")
            End If
            DialogResult = DialogResult.OK   ' cierra la ficha; el listado se recarga

        Catch ex As ErrorApi
            MostrarError(ex.Message, ControlDelCampo(ex.Campo))
            Registro.Actividad("VENTAS", If(idDocumento = 0, "-", idDocumento.ToString("'S'00000")),
                               If(idDocumento = 0, "CREAR_PRESUPUESTO", "MODIFICAR_PRESUPUESTO"),
                               "ERROR " & ex.Codigo & ": " & ex.Message)
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        Finally
            guardando = False
            ActualizarControles()
        End Try
    End Sub

    ' Traduce el "campo" del error del simulador al control de la ficha
    Private Function ControlDelCampo(campo As String) As Control
        Select Case campo
            Case "cliente_id" : Return CboCliente
            Case "oportunidad_id" : Return CboOportunidad
            Case "lineas" : Return CboProducto
            Case "fecha_validez" : Return DtpValidez
            Case Else : Return Nothing
        End Select
    End Function

    ' En la tabla de líneas solo se puede escribir en Descripción, y solo si la ficha es editable
    Private Sub DgvLineas_CellBeginEdit(sender As Object, e As DataGridViewCellCancelEventArgs) Handles DgvLineas.CellBeginEdit
        Dim esDescripcion As Boolean = (DgvLineas.Columns(e.ColumnIndex).Name = "Descripcion")
        e.Cancel = Not (esDescripcion AndAlso listo AndAlso editable AndAlso Not guardando)
    End Sub

    ' Si se deja la descripción vacía, vuelve a poner el nombre del producto
    Private Sub DgvLineas_CellEndEdit(sender As Object, e As DataGridViewCellEventArgs) Handles DgvLineas.CellEndEdit
        Dim linea = TryCast(DgvLineas.Rows(e.RowIndex).DataBoundItem, LineaDocumento)
        If linea IsNot Nothing AndAlso String.IsNullOrWhiteSpace(linea.Descripcion) Then
            linea.Descripcion = linea.ProductoNombre
            DgvLineas.Refresh()
        End If
    End Sub

    Private Sub MostrarError(mensaje As String, campo As Control)
        LblError.Text = mensaje
        If campo IsNot Nothing Then campo.Focus()
    End Sub

    ' ---------------------------------------------------------
    ' Confirmar y cancelar (como en Odoo)
    ' ---------------------------------------------------------

    ' Confirmar: el presupuesto pasa a ser un pedido con el MISMO numero
    Private Async Sub BtnConfirmar_Click(sender As Object, e As EventArgs) Handles BtnConfirmar.Click
        Dim respuesta = MessageBox.Show(
            "Confirmar el presupuesto? Pasara a ser un pedido y ya no se podra modificar.",
            "Confirmar presupuesto", MessageBoxButtons.YesNo, MessageBoxIcon.Question)
        If respuesta <> DialogResult.Yes Then Return
        Await CambiarEstado("confirmar", "PEDIDO_CONFIRMADO")
    End Sub

    ' Cancelar: el documento NO se borra, se queda guardado como cancelado
    Private Async Sub BtnCancelarDocumento_Click(sender As Object, e As EventArgs) Handles BtnCancelarDocumento.Click
        Dim respuesta = MessageBox.Show(
            "Cancelar este documento? No se borra: quedara guardado como cancelado.",
            "Cancelar documento", MessageBoxButtons.YesNo, MessageBoxIcon.Warning)
        If respuesta <> DialogResult.Yes Then Return
        Await CambiarEstado("cancelar", "DOCUMENTO_CANCELADO")
    End Sub

    ' Envia la operacion al simulador y muestra como queda el documento
    Private Async Function CambiarEstado(operacion As String, accionLog As String) As Task
        LblError.Text = ""
        guardando = True
        ActualizarControles()
        Try
            Dim d = Await Api.EnviarAsync(Of Documento)(
                "api/documentos/" & idDocumento & "/" & operacion, New Object())
            MostrarEstado(d)
            cambiado = True
            Registro.Anotar(accionLog, d.Id.ToString("'S'00000") & ": " & d.Total.ToString("C2", CulturaEuros))
            Registro.Actividad("VENTAS", d.Id.ToString("'S'00000"), accionLog, "OK")
        Catch ex As ErrorApi
            MostrarError(ex.Message, Nothing)     ' p. ej. 409: ya estaba confirmado o cancelado
            Registro.Actividad("VENTAS", idDocumento.ToString("'S'00000"), accionLog, "ERROR " & ex.Codigo & ": " & ex.Message)
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        Finally
            guardando = False
            ActualizarControles()
        End Try
    End Function

    ' Abre el HTML del documento guardado para consultarlo, exportarlo o imprimirlo.
    Private Sub BtnInforme_Click(sender As Object, e As EventArgs) Handles BtnInforme.Click
        If idDocumento = 0 OrElse Not listo OrElse guardando Then Return
        Using informe As New FrmInformeDocumento(idDocumento)
            informe.ShowDialog(Me)
        End Using
    End Sub

    ' Si se ha confirmado o cancelado, al cerrar con Cancelar o Esc el listado tambien se recarga
    Private Sub FrmPresupuesto_FormClosing(sender As Object, e As FormClosingEventArgs) Handles MyBase.FormClosing
        If cambiado Then DialogResult = DialogResult.OK
    End Sub

End Class
