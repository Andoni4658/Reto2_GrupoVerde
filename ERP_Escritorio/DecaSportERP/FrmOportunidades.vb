Imports System.Net.Http

Public Class FrmOportunidades

    ' Evita cargar varias veces mientras se rellenan los desplegables en el Load
    Private listo As Boolean = False

    Private Async Sub FrmOportunidades_Load(sender As Object, e As EventArgs) Handles MyBase.Load
        CboFase.Items.AddRange({"Todas las fases", "nueva", "calificada", "propuesta"})
        CboEstado.Items.AddRange({"Abiertas", "Ganadas", "Perdidas", "Todas"})
        CboFase.SelectedIndex = 0
        CboEstado.SelectedIndex = 0   ' como en Odoo: por defecto solo las abiertas
        listo = True
        Await CargarOportunidades()
    End Sub

    ' Pide las oportunidades al simulador con los filtros elegidos
    Private Async Function CargarOportunidades() As Task
        ' El texto del desplegable se traduce al valor que espera el simulador
        Dim estados() As String = {"", "ganada", "perdida", "todas"}
        Dim ruta As String = "api/oportunidades?estado=" & estados(CboEstado.SelectedIndex)
        If CboFase.SelectedIndex > 0 Then ruta &= "&fase=" & CboFase.Text

        Try
            DgvOportunidades.DataSource = Await Api.LeerAsync(Of List(Of Oportunidad))(ruta)

            DgvOportunidades.Columns("Id").Visible = False
            DgvOportunidades.Columns("ClienteId").Visible = False
            DgvOportunidades.Columns("UsuarioId").Visible = False
            DgvOportunidades.Columns("Titulo").HeaderText = "Título"
            DgvOportunidades.Columns("ClienteNombre").HeaderText = "Cliente"
            DgvOportunidades.Columns("ValorEstimado").HeaderText = "Valor estimado"
            DgvOportunidades.Columns("ValorEstimado").DefaultCellStyle.Format = "C2"
            DgvOportunidades.Columns("FechaCreacion").HeaderText = "Creada"
            DgvOportunidades.Columns("FechaCreacion").DefaultCellStyle.Format = "dd/MM/yyyy"
            DgvOportunidades.Columns("FechaCierre").HeaderText = "Cierre previsto"
            DgvOportunidades.Columns("MotivoPerdida").HeaderText = "Motivo de pérdida"
            ' El motivo solo tiene sentido cuando se ven las perdidas
            DgvOportunidades.Columns("MotivoPerdida").Visible = (CboEstado.SelectedIndex = 2)

        Catch ex As HttpRequestException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        Catch ex As TaskCanceledException
            MessageBox.Show(Api.SinConexion, "Sin conexión", MessageBoxButtons.OK, MessageBoxIcon.Error)
        End Try
    End Function

    ' Al cambiar cualquiera de los dos filtros, se vuelve a consultar
    Private Async Sub Filtros_Changed(sender As Object, e As EventArgs) _
        Handles CboFase.SelectedIndexChanged, CboEstado.SelectedIndexChanged
        If Not listo Then Return
        Await CargarOportunidades()
    End Sub

    ' Nuevo: ficha vacía. Si se guarda, se vuelve a consultar al simulador.
    Private Async Sub BtnNuevo_Click(sender As Object, e As EventArgs) Handles BtnNuevo.Click
        Using ficha As New FrmOportunidad()
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarOportunidades()
        End Using
    End Sub

    ' Doble clic en una fila: abre la ficha de esa oportunidad
    Private Async Sub DgvOportunidades_CellDoubleClick(sender As Object, e As DataGridViewCellEventArgs) _
        Handles DgvOportunidades.CellDoubleClick
        If e.RowIndex < 0 Then Return
        Dim o = CType(DgvOportunidades.Rows(e.RowIndex).DataBoundItem, Oportunidad)
        Using ficha As New FrmOportunidad(o.Id)
            If ficha.ShowDialog(Me) = DialogResult.OK Then Await CargarOportunidades()
        End Using
    End Sub

End Class