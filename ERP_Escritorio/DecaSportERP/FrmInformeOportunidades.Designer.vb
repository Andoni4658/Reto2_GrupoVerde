<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()> _
Partial Class FrmInformeOportunidades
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
        PnlFiltros = New Panel()
        BtnLimpiar = New Button()
        BtnGenerar = New Button()
        CboSituacion = New ComboBox()
        DtpHasta = New DateTimePicker()
        DtpDesde = New DateTimePicker()
        CboFecha = New ComboBox()
        LblSituacion = New Label()
        LblHasta = New Label()
        LblDesde = New Label()
        LblFecha = New Label()
        BtnExportar = New Button()
        LblError = New Label()
        LblTitulo = New Label()
        PnlFiltros.SuspendLayout()
        SuspendLayout()
        ' 
        ' PnlFiltros
        ' 
        PnlFiltros.BackColor = Color.WhiteSmoke
        PnlFiltros.Controls.Add(BtnLimpiar)
        PnlFiltros.Controls.Add(BtnGenerar)
        PnlFiltros.Controls.Add(CboSituacion)
        PnlFiltros.Controls.Add(DtpHasta)
        PnlFiltros.Controls.Add(DtpDesde)
        PnlFiltros.Controls.Add(CboFecha)
        PnlFiltros.Controls.Add(LblSituacion)
        PnlFiltros.Controls.Add(LblHasta)
        PnlFiltros.Controls.Add(LblDesde)
        PnlFiltros.Controls.Add(LblFecha)
        PnlFiltros.Controls.Add(BtnExportar)
        PnlFiltros.Controls.Add(LblError)
        PnlFiltros.Controls.Add(LblTitulo)
        PnlFiltros.Dock = DockStyle.Top
        PnlFiltros.Location = New Point(0, 0)
        PnlFiltros.Name = "PnlFiltros"
        PnlFiltros.Size = New Size(982, 120)
        PnlFiltros.TabIndex = 0
        ' 
        ' BtnLimpiar
        ' 
        BtnLimpiar.BackColor = Color.White
        BtnLimpiar.Cursor = Cursors.Hand
        BtnLimpiar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnLimpiar.FlatStyle = FlatStyle.Flat
        BtnLimpiar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnLimpiar.Location = New Point(800, 73)
        BtnLimpiar.Name = "BtnLimpiar"
        BtnLimpiar.Size = New Size(100, 36)
        BtnLimpiar.TabIndex = 5
        BtnLimpiar.Text = "Limpiar"
        BtnLimpiar.UseVisualStyleBackColor = False
        ' 
        ' BtnGenerar
        ' 
        BtnGenerar.BackColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnGenerar.Cursor = Cursors.Hand
        BtnGenerar.FlatAppearance.BorderSize = 0
        BtnGenerar.FlatStyle = FlatStyle.Flat
        BtnGenerar.ForeColor = Color.White
        BtnGenerar.Location = New Point(690, 73)
        BtnGenerar.Name = "BtnGenerar"
        BtnGenerar.Size = New Size(100, 36)
        BtnGenerar.TabIndex = 4
        BtnGenerar.Text = "Generar"
        BtnGenerar.UseVisualStyleBackColor = False
        ' 
        ' CboSituacion
        ' 
        CboSituacion.AccessibleName = "Situación"
        CboSituacion.DropDownStyle = ComboBoxStyle.DropDownList
        CboSituacion.FormattingEnabled = True
        CboSituacion.Location = New Point(545, 77)
        CboSituacion.Name = "CboSituacion"
        CboSituacion.Size = New Size(130, 28)
        CboSituacion.TabIndex = 3
        ' 
        ' DtpHasta
        ' 
        DtpHasta.AccessibleName = "Hasta"
        DtpHasta.Format = DateTimePickerFormat.Short
        DtpHasta.Location = New Point(395, 77)
        DtpHasta.Name = "DtpHasta"
        DtpHasta.Size = New Size(135, 27)
        DtpHasta.TabIndex = 2
        ' 
        ' DtpDesde
        ' 
        DtpDesde.AccessibleName = "Desde"
        DtpDesde.Format = DateTimePickerFormat.Short
        DtpDesde.Location = New Point(245, 77)
        DtpDesde.Name = "DtpDesde"
        DtpDesde.Size = New Size(135, 27)
        DtpDesde.TabIndex = 1
        ' 
        ' CboFecha
        ' 
        CboFecha.AccessibleName = "Fecha usada para filtrar"
        CboFecha.DropDownStyle = ComboBoxStyle.DropDownList
        CboFecha.FormattingEnabled = True
        CboFecha.Location = New Point(15, 77)
        CboFecha.Name = "CboFecha"
        CboFecha.Size = New Size(215, 28)
        CboFecha.TabIndex = 0
        ' 
        ' LblSituacion
        ' 
        LblSituacion.AutoSize = True
        LblSituacion.Location = New Point(545, 55)
        LblSituacion.Name = "LblSituacion"
        LblSituacion.Size = New Size(70, 20)
        LblSituacion.TabIndex = 10
        LblSituacion.Text = "Situación"
        ' 
        ' LblHasta
        ' 
        LblHasta.AutoSize = True
        LblHasta.Location = New Point(395, 55)
        LblHasta.Name = "LblHasta"
        LblHasta.Size = New Size(47, 20)
        LblHasta.TabIndex = 9
        LblHasta.Text = "Hasta"
        ' 
        ' LblDesde
        ' 
        LblDesde.AutoSize = True
        LblDesde.Location = New Point(245, 55)
        LblDesde.Name = "LblDesde"
        LblDesde.Size = New Size(51, 20)
        LblDesde.TabIndex = 8
        LblDesde.Text = "Desde"
        ' 
        ' LblFecha
        ' 
        LblFecha.AutoSize = True
        LblFecha.Location = New Point(15, 55)
        LblFecha.Name = "LblFecha"
        LblFecha.Size = New Size(74, 20)
        LblFecha.TabIndex = 7
        LblFecha.Text = "Filtrar por"
        ' 
        ' BtnExportar
        ' 
        BtnExportar.BackColor = Color.White
        BtnExportar.Cursor = Cursors.Hand
        BtnExportar.FlatAppearance.BorderColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnExportar.FlatStyle = FlatStyle.Flat
        BtnExportar.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        BtnExportar.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        BtnExportar.Location = New Point(770, 10)
        BtnExportar.Name = "BtnExportar"
        BtnExportar.AccessibleName = "Exportar informe a HTML"
        BtnExportar.Size = New Size(160, 36)
        BtnExportar.TabIndex = 6
        BtnExportar.Text = "Exportar HTML"
        BtnExportar.UseVisualStyleBackColor = False
        ' 
        ' LblError
        ' 
        LblError.ForeColor = Color.FromArgb(CByte(192), CByte(0), CByte(0))
        LblError.Location = New Point(330, 20)
        LblError.Name = "LblError"
        LblError.Size = New Size(400, 20)
        LblError.TabIndex = 1
        ' 
        ' LblTitulo
        ' 
        LblTitulo.AutoSize = True
        LblTitulo.Font = New Font("Segoe UI", 14F, FontStyle.Bold)
        LblTitulo.ForeColor = Color.FromArgb(CByte(113), CByte(75), CByte(103))
        LblTitulo.Location = New Point(15, 12)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Size = New Size(317, 32)
        LblTitulo.TabIndex = 0
        LblTitulo.Text = "Informe de oportunidades" & vbTab
        ' 
        ' FrmInformeOportunidades
        ' 
        AutoScaleDimensions = New SizeF(8F, 20F)
        AutoScaleMode = AutoScaleMode.Font
        BackColor = Color.White
        ClientSize = New Size(982, 513)
        Controls.Add(PnlFiltros)
        Name = "FrmInformeOportunidades"
        Text = "Informe de oportunidades"
        PnlFiltros.ResumeLayout(False)
        PnlFiltros.PerformLayout()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlFiltros As Panel
    Friend WithEvents BtnExportar As Button
    Friend WithEvents LblError As Label
    Friend WithEvents LblTitulo As Label
    Friend WithEvents DtpHasta As DateTimePicker
    Friend WithEvents DtpDesde As DateTimePicker
    Friend WithEvents CboFecha As ComboBox
    Friend WithEvents LblSituacion As Label
    Friend WithEvents LblHasta As Label
    Friend WithEvents LblDesde As Label
    Friend WithEvents LblFecha As Label
    Friend WithEvents BtnLimpiar As Button
    Friend WithEvents BtnGenerar As Button
    Friend WithEvents CboSituacion As ComboBox
End Class
