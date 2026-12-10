# Guía: crear y abrir el presupuesto desde la oportunidad (`FrmOportunidad`)

El enunciado dice literalmente:

- Presupuestos: *"Crear desde una oportunidad, recuperar el cliente…"*
- Comportamiento: *"La oportunidad conserva sus actuaciones y **permite acceder al documento comercial asociado**."*

Si esto falta, la operación **no se considera correctamente implementada** (puede suspender el producto). Es poco código.

Funciona como el botón *Presupuestos* de Odoo: en la barra gris de la ficha de la oportunidad habrá **un botón que cambia solo**:

| La oportunidad… | El botón dice | Al pulsarlo |
|---|---|---|
| No tiene presupuesto y está **abierta** | `Nuevo presupuesto` | Abre un presupuesto nuevo **con el cliente y la oportunidad ya puestos** |
| Ya tiene presupuesto | `Presupuesto S00001` | Abre ese presupuesto |
| Su presupuesto ya está confirmado | `Pedido S00001` | Abre el pedido |
| Es nueva (sin guardar), o ganada/perdida sin presupuesto | *(no se ve)* | — |

El simulador **ya está preparado**: tiene `GET /api/documentos?oportunidad_id=N` y la regla de *un presupuesto por oportunidad* (409).

Antes de entregarlo, léete el código y entiéndelo: en la defensa os pueden preguntar a cualquiera.

---

## 0. Antes de empezar

### 0.1 Tener la última versión de `interfaces`

1. Si **no** tienes el repo clonado:
   ```powershell
   cd $HOME\source\repos
   ```
   ```powershell
   git clone -b interfaces https://github.com/Andoni4658/Reto2_GrupoVerde.git
   ```
   Si **ya** lo tienes: abre la carpeta en Visual Studio, cambia a la rama **`interfaces`** (abajo a la derecha) y pulsa **Extraer** (↓). Tiene que salir el commit *"feat: datos mínimos del enunciado…"*.
2. Crea tu rama a partir de `interfaces`:
   ```powershell
   cd $HOME\source\repos\Reto2_GrupoVerde
   ```
   ```powershell
   git switch -c feature/presupuesto-desde-oportunidad
   ```
3. Abre `ERP_Escritorio\DecaSportERP\DecaSportERP.slnx`. Abajo a la derecha tiene que poner **`feature/presupuesto-desde-oportunidad`**.

### 0.2 Arrancar el simulador

En una terminal, dentro de la carpeta `Simulador`:

```powershell
npm.cmd install
```
```powershell
npm.cmd start
```

Tiene que salir `Simulador DecaSport en http://127.0.0.1:3001`. **No cierres esa terminal.**

Comprueba que tienes el simulador nuevo abriendo en el navegador **http://127.0.0.1:3001/api/documentos?oportunidad_id=1**: tiene que salir S00001 (`"id":1`). Si sale la lista entera o un error, no has hecho *Extraer*.

---

## 1. Diseño: un botón más en la barra gris

Abre **`FrmOportunidad`** (sin s) en el diseñador. En la barra gris de arriba (`PnlCabecera`) no hay sitio para un botón más, así que primero recolocamos.

> Para comprobar que tus números coinciden con los míos: haz clic en **`BtnGanar`** (*Marcar ganada*) y mira su **Location**: tiene que poner `15; 9`. Si pone otra cosa (pasa con Windows al 125 %), multiplica todos los números de esta sección por 1,25 y avisa a Ibon.

### 1.1 Mover `BtnReabrir`

Selecciona **`BtnReabrir`**:

| Propiedad | Valor |
|---|---|
| Location | `15; 9` |

Queda en el mismo sitio que *Marcar ganada*, pero **nunca se ven a la vez**: *Reabrir* solo sale en las perdidas; *Ganada/Perdida*, solo en las abiertas.

### 1.2 Estrechar `LblEstado`

Selecciona **`LblEstado`** (el texto de la derecha, *Abierta*):

| Propiedad | Valor |
|---|---|
| Location | `485; 14` |
| Size | `240; 25` |

### 1.3 Botón nuevo

Arrastra un **Button** y suéltalo **dentro de la barra gris**:

| Propiedad | Valor |
|---|---|
| (Name) | `BtnPresupuesto` |
| Text | `Nuevo presupuesto` |
| BackColor | `White` |
| ForeColor | `113; 75; 103` |
| FlatStyle | `Flat` |
| FlatAppearance → BorderSize | `1` |
| FlatAppearance → BorderColor | `113; 75; 103` |
| Cursor | `Hand` |
| Location | `295; 9` |
| Size | `180; 32` |
| TabIndex | `4` |

### 1.4 Comprobar

1. **Document Outline** (Ctrl+Alt+T): `BtnPresupuesto` tiene que estar **dentro de `PnlCabecera`**. Si está fuera, arrástralo encima de `PnlCabecera`.
2. **Ctrl+S**.

---

## 2. Código de `FrmOportunidad.vb`

Pulsa **F7**. Son 6 cambios; busca cada trozo con **Ctrl+F**.

### Cambio a: dos variables nuevas

Debajo de:
```vb
    Private cambiado As Boolean = False
```
añade:
```vb
    Private presupuestoId As Integer = 0      ' 0 = la oportunidad aún no tiene presupuesto
    Private estadoActual As String = ""       ' abierta, ganada o perdida
```

### Cambio b: ocultar el botón en una oportunidad nueva

En `FrmOportunidad_Load`, dentro de `If idOportunidad = 0 Then`, debajo de:
```vb
                BtnReabrir.Visible = False
```
añade:
```vb
                BtnPresupuesto.Visible = False    ' primero hay que guardar la oportunidad
```

### Cambio c: buscar el presupuesto al abrir la ficha

En `FrmOportunidad_Load`, busca estas dos líneas seguidas:
```vb
            MostrarEstado(o)
            Await CargarActuaciones()
```
y déjalas así (una línea nueva en medio):
```vb
            MostrarEstado(o)
            Await BuscarPresupuesto()
            Await CargarActuaciones()
```

### Cambio d: buscarlo otra vez al ganar, perder o reabrir

En `CambiarEstado`, busca:
```vb
            MostrarEstado(o)
            cambiado = True
```
y déjalo así:
```vb
            MostrarEstado(o)
            Await BuscarPresupuesto()
            cambiado = True
```

### Cambio e: recordar el estado

En `MostrarEstado`, debajo de:
```vb
        Dim abierta As Boolean = (o.Estado = "abierta")
```
añade:
```vb
        estadoActual = o.Estado
```

### Cambio f: los dos métodos nuevos

Busca el comentario `' Actuaciones (seguimiento de la oportunidad)`. **Encima** de la línea `' -----…` que tiene justo arriba, pega:

```vb
    ' ---------------------------------------------------------
    ' Presupuesto de la oportunidad (como el botón "Presupuestos" de Odoo)
    ' ---------------------------------------------------------

    ' Busca el presupuesto de esta oportunidad (como máximo uno, sin contar los cancelados)
    Private Async Function BuscarPresupuesto() As Task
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
        Catch ex As HttpRequestException
            MostrarError(Api.SinConexion, Nothing)
        Catch ex As TaskCanceledException
            MostrarError(Api.SinConexion, Nothing)
        End Try
    End Sub

```

---

## 3. Código de `FrmPresupuesto.vb`

Abre `FrmPresupuesto.vb` (sin s) con **F7**. Son 2 cambios.

### Cambio a: dos campos públicos

**Encima** de:
```vb
    Private cambiado As Boolean = False
```
añade:
```vb
    ' Si se abre desde una oportunidad, el cliente y la oportunidad vienen ya elegidos
    Public ClienteInicial As Integer = 0
    Public OportunidadInicial As Integer = 0
```

> Tienen que ser **campos** (`Public X As Integer`), **no** `Public Property`. Con una propiedad pública en un formulario, Visual Studio 2026 da el error **WFO1000** al compilar.

### Cambio b: poner el cliente y la oportunidad al abrir

En `FrmPresupuesto_Load`, dentro de `If idDocumento = 0 Then`, busca:
```vb
                BtnCancelarDocumento.Visible = False
                CargarOportunidadesDelCliente()
```
y cámbialo por:
```vb
                BtnCancelarDocumento.Visible = False
                If ClienteInicial > 0 Then CboCliente.SelectedValue = ClienteInicial
                CargarOportunidadesDelCliente()
                If OportunidadInicial > 0 Then CboOportunidad.SelectedValue = OportunidadInicial
```

Guarda todo (**Ctrl+Mayús+S**) y compila (**Ctrl+Mayús+B**): **0 errores**.

---

## 4. Pruebas

Con el simulador **recién arrancado** (Ctrl+C y `npm.cmd start`), **F5** → entra con `ane@decasport.es` / `1234` → **Oportunidades**:

| # | Qué haces | Qué tiene que pasar |
|---|---|---|
| 1 | Abre *Equipaciones temporada 2027* | En la barra gris sale **Presupuesto S00001** |
| 2 | Púlsalo | Se abre S00001. Ciérralo con Esc |
| 3 | Abre *Material para clases dirigidas* | Sale **Nuevo presupuesto** |
| 4 | Púlsalo | Ficha nueva con **Cliente = Gimnasio Anoeta** y **Oportunidad = Material para clases dirigidas** ya puestos |
| 5 | Añade una línea → **Guardar** | Al volver, el botón dice **Presupuesto S00002** |
| 6 | Púlsalo → **Confirmar** → **Sí** → cierra con Esc | El botón dice **Pedido S00002** |
| 7 | Cierra → **Nueva** oportunidad | El botón **no se ve** |
| 8 | Crea y guarda una oportunidad nueva, ábrela → **Marcar perdida** | El botón desaparece; *Reabrir* sale a la izquierda |
| 9 | Abre *Equipaciones temporada 2027* → **Marcar ganada** → abre su presupuesto | S00001 **sigue en borrador**: ganar no confirma nada |
| 10 | Para el simulador (Ctrl+C) → en una ficha ya abierta pulsa el botón del presupuesto | Mensaje *"No se puede conectar…"* y la app no se cierra |

La 4 demuestra *"crear desde una oportunidad, recuperar el cliente"*; la 1, 5 y 6, *"acceder al documento comercial asociado"*; la 9, que *ganar es distinto de confirmar*.

---

## 5. Para la defensa: qué tienes que saber explicar

- **`GET api/documentos?oportunidad_id=N`**: le pedimos al simulador solo los documentos de esta oportunidad. Si hay uno no cancelado, es *su* presupuesto (el simulador no deja crear dos: 409).
- **Un solo botón con dos funciones**: el texto y lo que hace dependen de `presupuestoId` (0 = crear, otro número = abrir). Es el patrón de *acciones según el estado del registro* que pide la rúbrica.
- **`ClienteInicial` y `OportunidadInicial`**: la oportunidad le pasa a la ficha del presupuesto los datos que ya conoce, para que el usuario no los vuelva a elegir (*recuperar el cliente*).
- **`Await BuscarPresupuesto()` después de `ShowDialog`**: al volver, se consulta otra vez al simulador. El enunciado pide que el resultado de las altas y cambios de estado se recupere *mediante una nueva consulta*.
- **Por qué `Reabrir` comparte sitio con `Marcar ganada`**: nunca se ven a la vez (uno es para perdidas y el otro para abiertas).

---

## 6. Entregar con un Pull Request

1. Visual Studio → **Ver → Cambios de Git**.
2. Pulsa **+** en los 3 archivos: `FrmOportunidad.vb`, `FrmOportunidad.Designer.vb` y `FrmPresupuesto.vb`.
3. Mensaje: `feat: crear y abrir el presupuesto desde la oportunidad`
4. **Hacer commit** → **Insertar** (↑). Como la rama es nueva, te pedirá **publicarla**: di que sí.
5. En **github.com** → repo → **Compare & pull request** (o **Pull requests → New pull request**).
6. Comprueba: **base: `interfaces`** ← **compare: `feature/presupuesto-desde-oportunidad`**. ⚠️ **No** `main`.
7. Título: `Crear y abrir el presupuesto desde la oportunidad`. En la descripción pon qué pruebas has pasado.
8. **Create pull request** y avisa a Ibon.

Si Ibon te pide cambios, hazlos en la misma rama y vuelve a **Commit → Insertar**: el Pull Request se actualiza solo.
