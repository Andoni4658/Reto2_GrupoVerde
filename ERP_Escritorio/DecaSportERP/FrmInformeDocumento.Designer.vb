<Global.Microsoft.VisualBasic.CompilerServices.DesignerGenerated()>
Partial Class FrmInformeDocumento
    Inherits System.Windows.Forms.Form

    Private components As System.ComponentModel.IContainer

    <System.Diagnostics.DebuggerNonUserCode()>
    Protected Overrides Sub Dispose(disposing As Boolean)
        Try
            If disposing AndAlso components IsNot Nothing Then components.Dispose()
        Finally
            MyBase.Dispose(disposing)
        End Try
    End Sub

    <System.Diagnostics.DebuggerStepThrough()>
    Private Sub InitializeComponent()
        PnlBarra = New Panel()
        LblTitulo = New Label()
        LblError = New Label()
        BtnExportar = New Button()
        BtnPdf = New Button()
        PnlBarra.SuspendLayout()
        SuspendLayout()

        PnlBarra.BackColor = Color.WhiteSmoke
        PnlBarra.Controls.Add(LblTitulo)
        PnlBarra.Controls.Add(LblError)
        PnlBarra.Controls.Add(BtnExportar)
        PnlBarra.Controls.Add(BtnPdf)
        PnlBarra.Dock = DockStyle.Top
        PnlBarra.Location = New Point(0, 0)
        PnlBarra.Name = "PnlBarra"
        PnlBarra.Size = New Size(904, 60)
        PnlBarra.TabIndex = 0

        LblTitulo.AutoSize = True
        LblTitulo.Font = New Font("Segoe UI", 14.0F, FontStyle.Bold)
        LblTitulo.ForeColor = Color.FromArgb(113, 75, 103)
        LblTitulo.Location = New Point(15, 15)
        LblTitulo.Name = "LblTitulo"
        LblTitulo.Text = "Documento"

        LblError.Anchor = AnchorStyles.Top Or AnchorStyles.Left Or AnchorStyles.Right
        LblError.AutoSize = False
        LblError.ForeColor = Color.FromArgb(192, 0, 0)
        LblError.Location = New Point(250, 12)
        LblError.Name = "LblError"
        LblError.Size = New Size(300, 36)
        LblError.TextAlign = ContentAlignment.MiddleLeft

        BtnExportar.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        BtnExportar.BackColor = Color.White
        BtnExportar.Cursor = Cursors.Hand
        BtnExportar.Enabled = False
        BtnExportar.FlatAppearance.BorderColor = Color.FromArgb(113, 75, 103)
        BtnExportar.FlatAppearance.BorderSize = 1
        BtnExportar.FlatStyle = FlatStyle.Flat
        BtnExportar.ForeColor = Color.FromArgb(113, 75, 103)
        BtnExportar.Location = New Point(560, 12)
        BtnExportar.Name = "BtnExportar"
        BtnExportar.Size = New Size(150, 36)
        BtnExportar.TabIndex = 0
        BtnExportar.Text = "Exportar HTML"
        BtnExportar.UseVisualStyleBackColor = False

        BtnPdf.Anchor = AnchorStyles.Top Or AnchorStyles.Right
        BtnPdf.BackColor = Color.FromArgb(113, 75, 103)
        BtnPdf.Cursor = Cursors.Hand
        BtnPdf.Enabled = False
        BtnPdf.FlatAppearance.BorderSize = 0
        BtnPdf.FlatStyle = FlatStyle.Flat
        BtnPdf.ForeColor = Color.White
        BtnPdf.Location = New Point(720, 12)
        BtnPdf.Name = "BtnPdf"
        BtnPdf.Size = New Size(160, 36)
        BtnPdf.TabIndex = 1
        BtnPdf.Text = "Abrir para PDF"
        BtnPdf.UseVisualStyleBackColor = False

        AutoScaleDimensions = New SizeF(96.0F, 96.0F)
        AutoScaleMode = AutoScaleMode.Dpi
        BackColor = Color.White
        ClientSize = New Size(904, 661)
        Controls.Add(PnlBarra)
        MinimizeBox = False
        MinimumSize = New Size(850, 500)
        Name = "FrmInformeDocumento"
        ShowInTaskbar = False
        StartPosition = FormStartPosition.CenterParent
        Text = "Documento"
        PnlBarra.ResumeLayout(False)
        PnlBarra.PerformLayout()
        ResumeLayout(False)
    End Sub

    Friend WithEvents PnlBarra As Panel
    Friend WithEvents LblTitulo As Label
    Friend WithEvents LblError As Label
    Friend WithEvents BtnExportar As Button
    Friend WithEvents BtnPdf As Button
End Class
