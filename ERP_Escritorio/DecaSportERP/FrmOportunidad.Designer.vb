<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmOportunidad
    Inherits System.Windows.Forms.Form

    'Form reemplaza a Dispose para limpiar la lista de componentes.
    <System.Diagnostics.DebuggerNonUserCode()> _
    Protected Overrides Sub Dispose(ByVal disposing As Boolean)
        Try
            If disposing AndAlso components IsNot Nothing Then
                components.Dispose()
            End If
        Finally
            MyBase.Dispose(disposing)
        End Try
    End Sub

    'Requerido por el Diseñador de Windows Forms
    Private components As System.ComponentModel.IContainer

    'NOTA: el Diseñador de Windows Forms necesita el siguiente procedimiento
    'Se puede modificar usando el Diseñador de Windows Forms.  
    'No lo modifique con el editor de código.
    <System.Diagnostics.DebuggerStepThrough()> _
    Private Sub InitializeComponent()
        PnlCabecera = New Panel()
        BtnPresupuesto = New Button()
        BtnReabrir = New Button()
        BtnPerder = New Button()
        BtnGanar = New Button()
        LblEstado = New Label()
        Label1 = New Label()
        Label2 = New Label()
        Label3 = New Label()
        Label4 = New Label()
        CboCliente = New ComboBox()
        TxtTitulo = New TextBox()
        CboFase = New ComboBox()
        NumValor = New NumericUpDown()
        LblError = New Label()
        BtnGuardar = New Button()
        BtnCancelar = New Button()
        PnlActuaciones = New Panel()
        BtnAnadirActuacion = New Button()
        TxtDescripcion = New TextBox()
        Label8 = New Label()
        DtpFecha = New DateTimePicker()
        Label7 = New Label()
        CboTipoActuacion = New ComboBox()
        Label6 = New Label()
        DgvActuaciones = New DataGridView()
        Label5 = New Label()
        LblCierre = New Label()
        DtpCierre = New DateTimePicker()
        PnlCabecera.SuspendLayout()
        CType(NumValor, ComponentModel.ISupportInitialize).BeginInit()
        PnlActuaciones.SuspendLayout()
        CType(DgvActuaciones, ComponentModel.ISupportInitialize).BeginInit()
        SuspendLayout()
        ' 
        ' PnlCabecera
        ' 
        PnlCabecera.BackColor = Color.WhiteSmoke
        PnlCabecera.Controls.Add(BtnPresupuesto)
        PnlCabecera.Controls.Add(BtnReabrir)
        PnlCabecera.Controls.Add(BtnPerder)
        PnlCabecera.Controls.Add(BtnGanar)
        PnlCabecera.Controls.Add(LblEstado)
        PnlCabecera.Dock = DockStyle.Top
        PnlCabecera.Location = New Point(0, 0)
        PnlCabecera.Name = "PnlCabecera"
        PnlCabecera.Size = New Size(742, 50)
        PnlCabecera.TabIndex = 0
        ' 
        ' BtnPresupuesto
        '
        BtnPresupuesto.BackColor = Color.White
        BtnPresupuesto.Cursor = Cursors.Hand
        BtnPresupuesto.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnPresupuesto.FlatAppearance.BorderSize = 1
        BtnPresupuesto.FlatStyle = FlatStyle.Flat
        BtnPresupuesto.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnPresupuesto.Location = New Point(295, 9)
        BtnPresupuesto.Name = "BtnPresupuesto"
        BtnPresupuesto.Size = New Size(180, 32)
        BtnPresupuesto.TabIndex = 4
        BtnPresupuesto.Text = "Nuevo presupuesto"
        BtnPresupuesto.UseVisualStyleBackColor = False
        BtnPresupuesto.Visible = False
        '
        ' BtnReabrir
        ' 
        BtnReabrir.BackColor = Color.White
        BtnReabrir.Cursor = Cursors.Hand
        BtnReabrir.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnReabrir.FlatStyle = FlatStyle.Flat
        BtnReabrir.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnReabrir.Location = New Point(15, 9)
        BtnReabrir.Name = "BtnReabrir"
        BtnReabrir.Size = New Size(130, 32)
        BtnReabrir.TabIndex = 3
        BtnReabrir.Text = "Reabrir"
        BtnReabrir.UseVisualStyleBackColor = False
        ' 
        ' BtnPerder
        ' 
        BtnPerder.BackColor = Color.White
        BtnPerder.Cursor = Cursors.Hand
        BtnPerder.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnPerder.FlatStyle = FlatStyle.Flat
        BtnPerder.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnPerder.Location = New Point(155, 9)
        BtnPerder.Name = "BtnPerder"
        BtnPerder.Size = New Size(130, 32)
        BtnPerder.TabIndex = 2
        BtnPerder.Text = "Marcar perdida"
        BtnPerder.UseVisualStyleBackColor = False
        ' 
        ' BtnGanar
        ' 
        BtnGanar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGanar.Cursor = Cursors.Hand
        BtnGanar.FlatAppearance.BorderSize = 0
        BtnGanar.FlatStyle = FlatStyle.Flat
        BtnGanar.ForeColor = Color.White
        BtnGanar.Location = New Point(15, 9)
        BtnGanar.Name = "BtnGanar"
        BtnGanar.Size = New Size(130, 32)
        BtnGanar.TabIndex = 1
        BtnGanar.Text = "Marcar ganada"
        BtnGanar.UseVisualStyleBackColor = False
        ' 
        ' LblEstado
        ' 
        LblEstado.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        LblEstado.Font = New Font("Segoe UI", 10F, FontStyle.Bold)
        LblEstado.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblEstado.Location = New Point(485, 14)
        LblEstado.Name = "LblEstado"
        LblEstado.Size = New Size(240, 25)
        LblEstado.TabIndex = 0
        LblEstado.Text = "Abierta"
        LblEstado.TextAlign = ContentAlignment.MiddleRight
        ' 
        ' Label1
        ' 
        Label1.AutoSize = True
        Label1.Location = New Point(20, 70)
        Label1.Name = "Label1"
        Label1.Size = New Size(65, 20)
        Label1.TabIndex = 1
        Label1.Text = "Cliente *"
        ' 
        ' Label2
        ' 
        Label2.AutoSize = True
        Label2.Location = New Point(20, 130)
        Label2.Name = "Label2"
        Label2.Size = New Size(57, 20)
        Label2.TabIndex = 2
        Label2.Text = "Título *"
        ' 
        ' Label3
        ' 
        Label3.AutoSize = True
        Label3.Location = New Point(20, 190)
        Label3.Name = "Label3"
        Label3.Size = New Size(37, 20)
        Label3.TabIndex = 3
        Label3.Text = "Fase"
        ' 
        ' Label4
        ' 
        Label4.AutoSize = True
        Label4.Location = New Point(20, 250)
        Label4.Name = "Label4"
        Label4.Size = New Size(131, 20)
        Label4.TabIndex = 4
        Label4.Text = "Valor estimado (€)"
        ' 
        ' CboCliente
        ' 
        CboCliente.DropDownStyle = ComboBoxStyle.DropDownList
        CboCliente.FormattingEnabled = True
        CboCliente.Location = New Point(20, 92)
        CboCliente.Name = "CboCliente"
        CboCliente.AccessibleName = "Cliente"
        CboCliente.Size = New Size(300, 28)
        CboCliente.TabIndex = 5
        ' 
        ' TxtTitulo
        ' 
        TxtTitulo.Location = New Point(20, 152)
        TxtTitulo.Name = "TxtTitulo"
        TxtTitulo.AccessibleName = "Título"
        TxtTitulo.Size = New Size(300, 27)
        TxtTitulo.TabIndex = 6
        ' 
        ' CboFase
        ' 
        CboFase.DropDownStyle = ComboBoxStyle.DropDownList
        CboFase.FormattingEnabled = True
        CboFase.Location = New Point(20, 212)
        CboFase.Name = "CboFase"
        CboFase.AccessibleName = "Fase"
        CboFase.Size = New Size(300, 28)
        CboFase.TabIndex = 7
        ' 
        ' NumValor
        ' 
        NumValor.DecimalPlaces = 2
        NumValor.Location = New Point(20, 272)
        NumValor.Maximum = New Decimal(New Integer() {10000000, 0, 0, 0})
        NumValor.Name = "NumValor"
        NumValor.AccessibleName = "Ingreso previsto"
        NumValor.Size = New Size(300, 27)
        NumValor.TabIndex = 8
        NumValor.ThousandsSeparator = True
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.Red
        LblError.Location = New Point(20, 370)
        LblError.Name = "LblError"
        LblError.Size = New Size(300, 40)
        LblError.TabIndex = 13
        ' 
        ' BtnGuardar
        ' 
        BtnGuardar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGuardar.Cursor = Cursors.Hand
        BtnGuardar.FlatAppearance.BorderSize = 0
        BtnGuardar.FlatStyle = FlatStyle.Flat
        BtnGuardar.ForeColor = Color.White
        BtnGuardar.Location = New Point(20, 420)
        BtnGuardar.Name = "BtnGuardar"
        BtnGuardar.Size = New Size(145, 35)
        BtnGuardar.TabIndex = 10
        BtnGuardar.Text = "Guardar"
        BtnGuardar.UseVisualStyleBackColor = False
        ' 
        ' BtnCancelar
        ' 
        BtnCancelar.Cursor = Cursors.Hand
        BtnCancelar.DialogResult = DialogResult.Cancel
        BtnCancelar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelar.FlatStyle = FlatStyle.Flat
        BtnCancelar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnCancelar.Location = New Point(175, 420)
        BtnCancelar.Name = "BtnCancelar"
        BtnCancelar.Size = New Size(145, 35)
        BtnCancelar.TabIndex = 11
        BtnCancelar.Text = "Cancelar"
        BtnCancelar.UseVisualStyleBackColor = True
        ' 
        ' PnlActuaciones
        ' 
        PnlActuaciones.Controls.Add(BtnAnadirActuacion)
        PnlActuaciones.Controls.Add(TxtDescripcion)
        PnlActuaciones.Controls.Add(Label8)
        PnlActuaciones.Controls.Add(DtpFecha)
        PnlActuaciones.Controls.Add(Label7)
        PnlActuaciones.Controls.Add(CboTipoActuacion)
        PnlActuaciones.Controls.Add(Label6)
        PnlActuaciones.Controls.Add(DgvActuaciones)
        PnlActuaciones.Controls.Add(Label5)
        PnlActuaciones.Location = New Point(350, 60)
        PnlActuaciones.Name = "PnlActuaciones"
        PnlActuaciones.Size = New Size(390, 400)
        PnlActuaciones.TabIndex = 12
        ' 
        ' BtnAnadirActuacion
        ' 
        BtnAnadirActuacion.Cursor = Cursors.Hand
        BtnAnadirActuacion.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnAnadirActuacion.FlatStyle = FlatStyle.Flat
        BtnAnadirActuacion.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnAnadirActuacion.Location = New Point(10, 355)
        BtnAnadirActuacion.Name = "BtnAnadirActuacion"
        BtnAnadirActuacion.Size = New Size(370, 35)
        BtnAnadirActuacion.TabIndex = 8
        BtnAnadirActuacion.Text = "Añadir actuación"
        BtnAnadirActuacion.UseVisualStyleBackColor = True
        ' 
        ' TxtDescripcion
        ' 
        TxtDescripcion.Location = New Point(10, 312)
        TxtDescripcion.Name = "TxtDescripcion"
        TxtDescripcion.AccessibleName = "Descripción de la actuación"
        TxtDescripcion.Size = New Size(370, 27)
        TxtDescripcion.TabIndex = 7
        ' 
        ' Label8
        ' 
        Label8.AutoSize = True
        Label8.Location = New Point(10, 290)
        Label8.Name = "Label8"
        Label8.Size = New Size(97, 20)
        Label8.TabIndex = 6
        Label8.Text = "Descripción *"
        ' 
        ' DtpFecha
        ' 
        DtpFecha.CustomFormat = "dd/MM/yyyy HH:mm"
        DtpFecha.Format = DateTimePickerFormat.Custom
        DtpFecha.Location = New Point(140, 252)
        DtpFecha.Name = "DtpFecha"
        DtpFecha.AccessibleName = "Fecha de la actuación"
        DtpFecha.Size = New Size(240, 27)
        DtpFecha.TabIndex = 5
        ' 
        ' Label7
        ' 
        Label7.AutoSize = True
        Label7.Location = New Point(140, 230)
        Label7.Name = "Label7"
        Label7.Size = New Size(47, 20)
        Label7.TabIndex = 4
        Label7.Text = "Fecha"
        ' 
        ' CboTipoActuacion
        ' 
        CboTipoActuacion.DropDownStyle = ComboBoxStyle.DropDownList
        CboTipoActuacion.FormattingEnabled = True
        CboTipoActuacion.Location = New Point(10, 252)
        CboTipoActuacion.Name = "CboTipoActuacion"
        CboTipoActuacion.AccessibleName = "Tipo de actuación"
        CboTipoActuacion.Size = New Size(120, 28)
        CboTipoActuacion.TabIndex = 3
        ' 
        ' Label6
        ' 
        Label6.AutoSize = True
        Label6.Location = New Point(10, 230)
        Label6.Name = "Label6"
        Label6.Size = New Size(39, 20)
        Label6.TabIndex = 2
        Label6.Text = "Tipo"
        ' 
        ' DgvActuaciones
        ' 
        DgvActuaciones.AllowUserToAddRows = False
        DgvActuaciones.BackgroundColor = Color.White
        DgvActuaciones.ColumnHeadersHeightSizeMode = DataGridViewColumnHeadersHeightSizeMode.AutoSize
        DgvActuaciones.Location = New Point(10, 40)
        DgvActuaciones.Name = "DgvActuaciones"
        DgvActuaciones.AccessibleName = "Seguimiento de la oportunidad"
        DgvActuaciones.ReadOnly = True
        DgvActuaciones.RowHeadersVisible = False
        DgvActuaciones.RowHeadersWidth = 51
        DgvActuaciones.SelectionMode = DataGridViewSelectionMode.FullRowSelect
        DgvActuaciones.Size = New Size(370, 180)
        DgvActuaciones.TabIndex = 1
        ' 
        ' Label5
        ' 
        Label5.AutoSize = True
        Label5.Font = New Font("Segoe UI", 11F, FontStyle.Bold)
        Label5.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        Label5.Location = New Point(10, 10)
        Label5.Name = "Label5"
        Label5.Size = New Size(125, 25)
        Label5.TabIndex = 0
        Label5.Text = "Seguimiento"
        ' 
        ' LblCierre
        ' 
        LblCierre.AutoSize = True
        LblCierre.Location = New Point(20, 310)
        LblCierre.Name = "LblCierre"
        LblCierre.Size = New Size(165, 20)
        LblCierre.TabIndex = 13
        LblCierre.Text = "Fecha prevista de cierre"
        ' 
        ' DtpCierre
        ' 
        DtpCierre.AccessibleName = "Fecha prevista de cierre"
        DtpCierre.Format = DateTimePickerFormat.Short
        DtpCierre.Location = New Point(20, 332)
        DtpCierre.Name = "DtpCierre"
        DtpCierre.ShowCheckBox = True
        DtpCierre.Size = New Size(300, 27)
        DtpCierre.TabIndex = 9
        ' 
        ' FrmOportunidad
        ' 
        AcceptButton = BtnGuardar
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        CancelButton = BtnCancelar
        ClientSize = New Size(742, 473)
        Controls.Add(DtpCierre)
        Controls.Add(LblCierre)
        Controls.Add(PnlActuaciones)
        Controls.Add(BtnCancelar)
        Controls.Add(BtnGuardar)
        Controls.Add(LblError)
        Controls.Add(NumValor)
        Controls.Add(CboFase)
        Controls.Add(TxtTitulo)
        Controls.Add(CboCliente)
        Controls.Add(Label4)
        Controls.Add(Label3)
        Controls.Add(Label2)
        Controls.Add(Label1)
        Controls.Add(PnlCabecera)
        FormBorderStyle = FormBorderStyle.FixedDialog
        MaximizeBox = False
        MinimizeBox = False
        Name = "FrmOportunidad"
        StartPosition = FormStartPosition.CenterParent
        Text = "Oportunidad"
        PnlCabecera.ResumeLayout(False)
        CType(NumValor, ComponentModel.ISupportInitialize).EndInit()
        PnlActuaciones.ResumeLayout(False)
        PnlActuaciones.PerformLayout()
        CType(DgvActuaciones, ComponentModel.ISupportInitialize).EndInit()
        ResumeLayout(False)
        PerformLayout()
    End Sub

    Friend WithEvents PnlCabecera As Panel
    Friend WithEvents LblEstado As Label
    Friend WithEvents Label1 As Label
    Friend WithEvents Label2 As Label
    Friend WithEvents Label3 As Label
    Friend WithEvents Label4 As Label
    Friend WithEvents CboCliente As ComboBox
    Friend WithEvents TxtTitulo As TextBox
    Friend WithEvents CboFase As ComboBox
    Friend WithEvents NumValor As NumericUpDown
    Friend WithEvents LblError As Label
    Friend WithEvents BtnGuardar As Button
    Friend WithEvents BtnCancelar As Button
    Friend WithEvents BtnGanar As Button
    Friend WithEvents BtnPresupuesto As Button
    Friend WithEvents BtnReabrir As Button
    Friend WithEvents BtnPerder As Button
    Friend WithEvents PnlActuaciones As Panel
    Friend WithEvents DgvActuaciones As DataGridView
    Friend WithEvents Label5 As Label
    Friend WithEvents BtnAnadirActuacion As Button
    Friend WithEvents TxtDescripcion As TextBox
    Friend WithEvents Label8 As Label
    Friend WithEvents DtpFecha As DateTimePicker
    Friend WithEvents Label7 As Label
    Friend WithEvents CboTipoActuacion As ComboBox
    Friend WithEvents Label6 As Label
    Friend WithEvents LblCierre As Label
    Friend WithEvents DtpCierre As DateTimePicker
End Class
