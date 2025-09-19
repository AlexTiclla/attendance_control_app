# Diagramas de Clases de Implementación

Este documento contiene los diagramas de clases de implementación para cada caso de uso del sistema de control de asistencia. Estos diagramas muestran la estructura estática del sistema, incluyendo las clases que implementarán cada caso de uso siguiendo el patrón MVC.

> **Nota**: La aplicación utiliza Supabase con PostgreSQL como base de datos en la nube, en lugar de SQLite local.

## CU7: Inicio de Sesión

```mermaid
---
config:
  layout: dagre
  theme: default
  look: classic
---
classDiagram
    class LoginView {
        -txtUsuario: EditText
        -txtPassword: EditText
        -btnLogin: Button
        -progressBar: ProgressBar
        -chkRecordarUsuario: CheckBox
        -lblTipoUsuario: TextView
        -authController: AuthController
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        +introducirCredenciales(usuario: String, password: String): void
        -validarCampos(): boolean
        -mostrarError(mensaje: String): void
        -mostrarProgressBar(visible: boolean): void
        -redirigirSegunTipoUsuario(tipoUsuario: String): void
        -cargarUltimoUsuario(): void
        -configurarEventos(): void
    }
    class AuthController {
        -vista: LoginView
        -authServiceModel: AuthServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +AuthController(vista: LoginView)
        +validarLogin(usuario: String, password: String, recordarUsuario: Boolean): ResultadoAutenticacion
        +estaLogueado(): Boolean
        +validarSesionActual(): Boolean
        +obtenerTipoUsuarioActual(): String?
        -manejarErrorAutenticacion(error: Exception): ResultadoAutenticacion
    }
    class AuthServiceModel {
        -usuarioDAO: UsuarioDAO
        -sharedPreferencesHelper: SharedPreferencesHelper
        +AuthServiceModel()
        +inicializar(sharedPreferencesHelper: SharedPreferencesHelper): void
        +autenticar(nombreUsuario: String, password: String): ResultadoAutenticacion
        +estaLogueado(): Boolean
        +invalidarSesion(): Boolean
        +obtenerUsuarioId(): Long
        +obtenerTipoUsuario(): String?
        +obtenerIdTipoUsuario(): Long
        +obtenerNombreUsuario(): String?
        -generarSesion(usuario: Usuario): Sesion
        -encriptarPassword(password: String): String
    }
    class UsuarioDAO {
        -supabase: SupabaseClient
        +UsuarioDAO()
        +buscarUsuario(nombreUsuario: String): Usuario?
        +buscarUsuarioPorId(id: Long): Usuario?
        +buscarUsuarioPorCorreo(correo: String): Usuario?
        +actualizarUsuario(id: Long, nuevosDatos: Map<String, Any>): Int
        -buscarEstudiantePorRegistro(registro: String): Estudiante?
        -buscarDocentePorCodigo(codigo: String): Docente?
        -mapearJsonAUsuario(jsonData: JsonObject): Usuario
    }
    class SharedPreferencesHelper {
        -context: Context
        +SharedPreferencesHelper(context: Context)
        +guardarDato(clave: String, valor: String): void
        +obtenerDato(clave: String): String?
        +eliminarDato(clave: String): void
        +obtenerUsuarioId(): Long
        +obtenerTipoUsuario(): String?
        +obtenerIdTipoUsuario(): Long
        +obtenerNombreUsuario(): String?
        +cerrarSesion(): void
        +limpiarTodo(): void
    }
    class SupabaseClient {
        -API_URL: String
        -API_KEY: String
        +client: SupabaseClient
        +from(tabla: String): QueryBuilder
        +rpc(funcion: String, parametros: Map<String, Any>): Response
        +auth: GotrueClient
    }

    AuthController --> LoginView : tiene instancia
    AuthController --> AuthServiceModel : tiene instancia
    AuthController --> SharedPreferencesHelper : tiene instancia
    AuthServiceModel --> UsuarioDAO : tiene instancia
    UsuarioDAO --> SupabaseClient : usa

```

## CU6: Cierre de Sesión

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class EstudianteMainView {
        -btnCerrarSesion: Button
        -estudianteController: EstudianteController
        -geolocalizacionController: GeolocalizacionController
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cerrarSesionYRedirigir(): void
        -configurarInterfaz(): void
        -verificarPermisos(): void
        -solicitarPermisos(): void
        +onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray): void
    }
    class DocenteMainView {
        -btnCerrarSesion: Button
        -docenteController: DocenteController
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cerrarSesionYRedirigir(): void
        -configurarInterfaz(): void
    }
    class EstudianteController {
        -vista: EstudianteMainView
        -authServiceModel: AuthServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +EstudianteController(vista: EstudianteMainView)
        +cerrarSesion(): boolean
        +estaLogueado(): boolean
        +validarSesionActual(): boolean
        +obtenerTipoUsuarioActual(): String?
        +obtenerNombreUsuarioActual(): String?
    }
    class DocenteController {
        -vista: DocenteMainView
        -authServiceModel: AuthServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +DocenteController(vista: DocenteMainView)
        +cerrarSesion(): boolean
        +estaLogueado(): boolean
        +validarSesionActual(): boolean
        +obtenerTipoUsuarioActual(): String?
        +obtenerNombreUsuarioActual(): String?
    }
    class AuthServiceModel {
        -usuarioDAO: UsuarioDAO
        -sharedPreferencesHelper: SharedPreferencesHelper
        +AuthServiceModel()
        +inicializar(sharedPreferencesHelper: SharedPreferencesHelper): void
        +invalidarSesion(): boolean
        +estaLogueado(): Boolean
        +obtenerUsuarioId(): Long
        +obtenerTipoUsuario(): String?
        +obtenerIdTipoUsuario(): Long
        +obtenerNombreUsuario(): String?
        -eliminarTokens(): void
        -limpiarDatosSesion(): void
    }
    class SharedPreferencesHelper {
        -context: Context
        +SharedPreferencesHelper(context: Context)
        +guardarDato(clave: String, valor: String): void
        +obtenerDato(clave: String): String?
        +eliminarDato(clave: String): void
        +obtenerUsuarioId(): Long
        +obtenerTipoUsuario(): String?
        +obtenerIdTipoUsuario(): Long
        +obtenerNombreUsuario(): String?
        +cerrarSesion(): void
        +limpiarTodo(): void
    }

    EstudianteController --> EstudianteMainView : tiene instancia
    EstudianteController --> AuthServiceModel : tiene instancia
    EstudianteController --> SharedPreferencesHelper : tiene instancia
    DocenteController --> DocenteMainView : tiene instancia
    DocenteController --> AuthServiceModel : tiene instancia
    DocenteController --> SharedPreferencesHelper : tiene instancia
    AuthServiceModel --> SharedPreferencesHelper : tiene instancia
```

## CU1: Acceder Permisos de Geolocalización

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class EstudianteMainView {
        -PERMISSION_REQUEST_CODE: Int
        -geolocalizacionController: GeolocalizacionController
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -verificarPermisos(): void
        -solicitarPermisos(): void
        +onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray): void
        -manejarResultadoPermisos(grantResults: IntArray): void
        -configurarInterfaz(): void
    }
    class GeolocalizacionController {
        -vista: Activity
        -geolocalizacionServiceModel: GeolocalizacionServiceModel
        +GeolocalizacionController(vista: Activity)
        +verificarPermisos(): Boolean
        +solicitarPermisos(): void
        +manejarResultadoPermisos(grantResults: IntArray): Boolean
        +obtenerUbicacionActual(): Location?
        +validarUbicacionParaAsistencia(): ResultadoValidacionUbicacion
        +puedeObtenerUbicacion(): Boolean
        +detenerActualizacionesUbicacion(): void
    }
    class GeolocalizacionServiceModel {
        -context: Context
        -locationManager: LocationManager?
        -isGPSEnabled: Boolean
        -isNetworkEnabled: Boolean
        -canGetLocation: Boolean
        -location: Location?
        +GeolocalizacionServiceModel(context: Context)
        +obtenerUbicacionActual(): Location?
        +validarUbicacionEnRango(ubicacionActual: Location): Boolean
        +calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float
        +puedeObtenerUbicacion(): Boolean
        +detenerActualizacionesUbicacion(): void
        +onLocationChanged(location: Location): void
        -inicializarLocationManager(): void
    }
    class PermisosHelper {
        +verificarPermisosUbicacion(context: Context): Boolean
        +solicitarPermisosUbicacion(activity: Activity): void
        +debeExplicarRazonUbicacion(activity: Activity): Boolean
        -verificarPermiso(context: Context, permiso: String): Boolean
        -solicitarPermiso(activity: Activity, permiso: String, requestCode: Int): void
    }

    GeolocalizacionController --> EstudianteMainView : tiene instancia
    GeolocalizacionController --> GeolocalizacionServiceModel : tiene instancia
    GeolocalizacionController --> PermisosHelper : usa
```

## CU2: Registrar Asistencia con Código

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class RegistroManualView {
        -txtCodigo: TextInputEditText
        -btnRegistrar: Button
        -progressBar: ProgressBar
        -lblEstado: TextView
        -lblUbicacion: TextView
        -asistenciaController: AsistenciaController
        -geolocalizacionController: GeolocalizacionController
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -registrarAsistencia(codigo: String): void
        -validarCodigo(codigo: String): boolean
        -mostrarError(mensaje: String): void
        -mostrarExito(mensaje: String): void
        -inicializarVistas(): void
        -configurarInterfaz(): void
        -verificarUbicacion(): void
    }
    class AsistenciaController {
        -vista: Activity
        -asistenciaServiceModel: AsistenciaServiceModel
        -geolocalizacionServiceModel: GeolocalizacionServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +AsistenciaController(vista: Activity)
        +registrarAsistenciaManual(codigo: String, onResult: (ResultadoAsistencia) -> Unit): void
        +registrarAsistenciaQR(datosQR: DatosQR, onResult: (ResultadoAsistencia) -> Unit): void
        -validarCodigoFormato(codigo: String): boolean
        -obtenerIdEstudianteActual(): Long
    }
    class AsistenciaServiceModel {
        -asistenciaDAO: AsistenciaDAOFuncional
        +AsistenciaServiceModel(asistenciaDAO: AsistenciaDAOFuncional)
        +validarCodigo(codigo: String): ListaAsistencia?
        +validarUbicacion(ubicacionActual: Location, ubicacionClase: Location): boolean
        +registrarAsistencia(idEstudiante: Long, listaAsistencia: ListaAsistencia): boolean
        -calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float
        -validarHorarioLista(lista: ListaAsistencia): Boolean
    }
    class GeolocalizacionServiceModel {
        -context: Context
        +GeolocalizacionServiceModel(context: Context)
        +obtenerUbicacionActual(): Location?
        +validarUbicacionEnRango(ubicacionActual: Location): Boolean
        +calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float
    }
    class AsistenciaDAOFuncional {
        -supabase: SupabaseClient
        +AsistenciaDAOFuncional()
        +buscarListaPorCodigo(codigo: String): ListaAsistencia?
        +guardarDetalleLista(detalle: DetalleLista): Long
        +actualizarContadorAsistencia(idLista: Long): void
        +buscarListaPorId(id: Long): ListaAsistencia?
    }
    class SharedPreferencesHelper {
        -context: Context
        +SharedPreferencesHelper(context: Context)
        +obtenerUsuarioId(): Long
        +obtenerTipoUsuario(): String?
    }

    AsistenciaController --> RegistroManualView : tiene instancia
    AsistenciaController --> AsistenciaServiceModel : tiene instancia
    AsistenciaController --> GeolocalizacionServiceModel : tiene instancia
    AsistenciaController --> SharedPreferencesHelper : tiene instancia
    AsistenciaServiceModel --> AsistenciaDAOFuncional : tiene instancia
```

## CU3: Actualizar Información de Perfil

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class PerfilView {
        -txtNombre: EditText
        -txtApellido: EditText
        -txtTelefono: EditText
        -txtCorreo: EditText
        -btnGuardar: Button
        -progressBar: ProgressBar
        -btnVolver: Button
        -perfilController: PerfilController
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cargarDatosUsuario(): void
        -actualizarPerfil(): void
        -validarCampos(): boolean
        +mostrarError(mensaje: String): void
        +mostrarExito(mensaje: String): void
        -mostrarProgressBar(visible: boolean): void
        -inicializarVistas(): void
        -configurarEventos(): void
    }
    class PerfilController {
        -vista: PerfilView
        -perfilServiceModel: PerfilServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +PerfilController(vista: PerfilView)
        +obtenerPerfilUsuario(): Usuario?
        +actualizarPerfil(nuevosDatos: Map<String, Any>): ResultadoActualizacion
        -manejarErrorActualizacion(error: Exception): ResultadoActualizacion
    }
    class PerfilServiceModel {
        -usuarioDAO: UsuarioDAO
        -sharedPreferencesHelper: SharedPreferencesHelper
        +PerfilServiceModel()
        +inicializar(sharedPreferencesHelper: SharedPreferencesHelper): void
        +obtenerUsuario(idUsuario: Long): Usuario?
        +validarDatos(nuevosDatos: Map<String, Any>): boolean
        +actualizarUsuario(idUsuario: Long, nuevosDatos: Map<String, Any>): boolean
        +obtenerNombreCompleto(idUsuario: Long): String?
    }
    class UsuarioDAO {
        -supabase: SupabaseClient
        +UsuarioDAO()
        +buscarUsuarioPorId(id: Long): Usuario?
        +actualizarUsuario(id: Long, nuevosDatos: Map<String, Any>): Int
        +buscarUsuario(nombreUsuario: String): Usuario?
        +buscarUsuarioPorCorreo(correo: String): Usuario?
    }
    class SharedPreferencesHelper {
        -context: Context
        +SharedPreferencesHelper(context: Context)
        +obtenerUsuarioId(): Long
        +actualizarNombreUsuario(nuevoNombre: String): void
        +obtenerTipoUsuario(): String?
        +obtenerIdTipoUsuario(): Long
        +obtenerNombreUsuario(): String?
        +guardarDato(clave: String, valor: String): void
        +obtenerDato(clave: String): String?
    }
    class ResultadoActualizacion {
        +exitoso: Boolean
        +mensaje: String?
    }

    PerfilController --> PerfilView : tiene instancia
    PerfilController --> PerfilServiceModel : tiene instancia
    PerfilServiceModel --> UsuarioDAO : tiene instancia
    PerfilServiceModel --> SharedPreferencesHelper : tiene instancia
    PerfilController --> ResultadoActualizacion : crea
```

## CU4: Escanear Código QR

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class ScanQRView {
        -surfaceView: SurfaceView
        -barcodeDetector: BarcodeDetector
        -cameraSource: CameraSource
        -qrController: QRController
        +onCreate(savedInstanceState: Bundle)
        +onResume()
        +onPause()
        -iniciarCamara(): void
        -procesarCodigoQR(codigoQR: String): void
        -mostrarError(mensaje: String): void
        -mostrarExito(mensaje: String): void
        -configurarInterfaz(): void
        -inicializarVistas(): void
    }
    class QRController {
        -vista: Activity
        -qrServiceModel: QRServiceModel
        -asistenciaController: AsistenciaController
        +QRController(vista: Activity)
        +procesarQR(codigoQR: String): DatosQR?
        +registrarAsistenciaQR(datosQR: DatosQR, onResult: (ResultadoAsistencia) -> Unit): void
        +validarFormatoQR(codigoQR: String): Boolean
        +generarQR(url: String, callback: (Bitmap?) -> Unit): void
        +descargarQR(url: String, nombreArchivo: String, callback: (Boolean) -> Unit): void
    }
    class QRServiceModel {
        +QRServiceModel()
        +decodificarQR(codigoQR: String): DatosQR?
        +validarExpiracion(datosQR: DatosQR): Boolean
        +generarQR(url: String, callback: (Bitmap?) -> Unit): void
        +descargarQR(url: String, nombreArchivo: String, callback: (Boolean) -> Unit): void
        -validarFormatoQR(datos: String): boolean
        -desencriptarDatos(datosEncriptados: String): String
    }
    class AsistenciaController {
        -vista: Activity
        -asistenciaServiceModel: AsistenciaServiceModel
        -geolocalizacionServiceModel: GeolocalizacionServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +AsistenciaController(vista: Activity)
        +registrarAsistenciaQR(datosQR: DatosQR, onResult: (ResultadoAsistencia) -> Unit): void
        +registrarAsistenciaManual(codigo: String, onResult: (ResultadoAsistencia) -> Unit): void
        -obtenerIdEstudianteActual(): Long
    }
    class AsistenciaServiceModel {
        -asistenciaDAO: AsistenciaDAOFuncional
        +AsistenciaServiceModel(asistenciaDAO: AsistenciaDAOFuncional)
        +validarCodigo(codigo: String): ListaAsistencia?
        +validarUbicacion(ubicacionActual: Location, ubicacionClase: Location): boolean
        +registrarAsistencia(idEstudiante: Long, listaAsistencia: ListaAsistencia): boolean
        -calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float
    }

    QRController --> ScanQRView : tiene instancia
    QRController --> QRServiceModel : tiene instancia
    QRController --> AsistenciaController : tiene instancia
    AsistenciaController --> AsistenciaServiceModel : tiene instancia
```

## CU5: Visualizar Historial de Asistencia Propio

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class HistorialEstudianteView {
        -recyclerHistorial: RecyclerView
        -historialAdapter: HistorialAdapter
        -swipeRefresh: SwipeRefreshLayout
        -layoutVacio: View
        -progressBar: ProgressBar
        -historialController: HistorialController
        -historialCompleto: List<DetalleAsistenciaCompleto>
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cargarHistorial(): void
        -aplicarFiltros(filtros: Map<String, Any>): void
        -mostrarError(mensaje: String): void
        -inicializarVistas(): void
        -configurarInterfaz(): void
        -mostrarHistorial(historial: List<DetalleAsistenciaCompleto>): void
    }
    class HistorialController {
        -vista: HistorialEstudianteView
        -asistenciaServiceModel: AsistenciaServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +HistorialController(vista: HistorialEstudianteView)
        +obtenerHistorialEstudiante(onResult: (List<DetalleAsistenciaCompleto>) -> Unit, onError: (String) -> Unit): void
        +filtrarPorFecha(historial: List<DetalleAsistenciaCompleto>, fechaInicio: String?, fechaFin: String?): List<DetalleAsistenciaCompleto>
        +filtrarPorMateria(historial: List<DetalleAsistenciaCompleto>, materia: String?): List<DetalleAsistenciaCompleto>
    }
    class AsistenciaServiceModel {
        -asistenciaDAO: AsistenciaDAOFuncional
        +AsistenciaServiceModel(asistenciaDAO: AsistenciaDAOFuncional)
        +buscarAsistenciasPorEstudiante(idEstudiante: Long): List<DetalleAsistenciaCompleto>
        +buscarEstudiantePorUsuarioId(usuarioId: Long): Estudiante?
        +obtenerInformacionCompleta(detalles: List<DetalleAsistencia>): List<DetalleAsistenciaCompleto>
        +filtrarPorFecha(historial: List<DetalleAsistenciaCompleto>, fechaInicio: String?, fechaFin: String?): List<DetalleAsistenciaCompleto>
        +filtrarPorMateria(historial: List<DetalleAsistenciaCompleto>, materia: String?): List<DetalleAsistenciaCompleto>
    }
    class AsistenciaDAOFuncional {
        -supabase: SupabaseClient
        +AsistenciaDAOFuncional()
        +obtenerDetallesPorEstudiante(idEstudiante: Long): List<DetalleLista>
        +obtenerListasAsistencia(idsListas: List<Long>): List<ListaAsistencia>
        +obtenerGrupos(idsGrupos: List<Long>): List<Grupo>
        +obtenerMaterias(idsMaterias: List<Long>): List<Materia>
        +buscarEstudiantePorUsuarioId(usuarioId: Long): Estudiante?
    }
    class SharedPreferencesHelper {
        -context: Context
        +SharedPreferencesHelper(context: Context)
        +obtenerUsuarioId(): Long
        +obtenerTipoUsuario(): String?
    }

    HistorialController --> HistorialEstudianteView : tiene instancia
    HistorialController --> AsistenciaServiceModel : tiene instancia
    HistorialController --> SharedPreferencesHelper : tiene instancia
    AsistenciaServiceModel --> AsistenciaDAOFuncional : tiene instancia
```

## CU8: Generar QR

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class QRAsistenciaView {
        -lblEstado: TextView
        -lblInfoGrupo: TextView
        -lblInfoMateria: TextView
        -lblInfoFecha: TextView
        -lblInfoHorario: TextView
        -lblCodigo: TextView
        -imgQR: ImageView
        -lblContadorAsistencias: TextView
        -btnVerAsistencia: Button
        -btnDescargarQR: Button
        -btnFinalizarLista: Button
        -btnVolver: Button
        -qrController: QRController
        -listaAsistenciaController: ListaAsistenciaController
        -listaId: Long
        -codigoAsistencia: String
        -urlQr: String
        +onCreate(savedInstanceState: Bundle)
        -generarQR(): void
        -cargarDatosLista(): void
        -configurarInterfaz(): void
        -inicializarComponentes(): void
        -configurarListeners(): void
        -iniciarActualizacionAutomatica(): void
    }
    class QRController {
        -vista: Activity
        -qrServiceModel: QRServiceModel
        -asistenciaController: AsistenciaController
        +QRController(vista: Activity)
        +generarQR(url: String, callback: (Bitmap?) -> Unit): void
        +descargarQR(url: String, nombreArchivo: String, callback: (Boolean) -> Unit): void
        +procesarQR(codigoQR: String): DatosQR?
        +validarFormatoQR(codigoQR: String): Boolean
    }
    class ListaAsistenciaController {
        -vista: Any
        -authServiceModel: AuthServiceModel
        -listaAsistenciaServiceModel: ListaAsistenciaServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +ListaAsistenciaController(vista: QRAsistenciaView)
        +validarSesionDocente(): Boolean
        +obtenerGruposPorDocente(idDocente: Long): List<Grupo>
        +crearListaAsistencia(datosLista: DatosListaAsistencia, idDocente: Long): ListaAsistencia?
        +obtenerDatosLista(idLista: Long): ListaAsistencia?
    }
    class QRServiceModel {
        +QRServiceModel()
        +generarQR(url: String, callback: (Bitmap?) -> Unit): void
        +descargarQR(url: String, nombreArchivo: String, callback: (Boolean) -> Unit): void
        +generarContenidoQR(listaId: Long, fecha: String, grupoId: Long): String
        +decodificarQR(codigoQR: String): DatosQR?
        +validarExpiracion(datosQR: DatosQR): Boolean
    }
    class ListaAsistenciaServiceModel {
        -sharedPreferencesHelper: SharedPreferencesHelper
        -supabase: SupabaseClient
        +ListaAsistenciaServiceModel()
        +inicializar(preferencesHelper: SharedPreferencesHelper): void
        +obtenerGruposPorDocente(docenteId: Long, callback: (List<Grupo>?) -> Unit): void
        +crearListaAsistencia(datosLista: DatosListaAsistencia, callback: (Long?) -> Unit): void
        +obtenerDatosLista(idLista: Long, callback: (ListaAsistencia?) -> Unit): void
    }

    QRController --> QRAsistenciaView : tiene instancia
    QRController --> QRServiceModel : tiene instancia
    ListaAsistenciaController --> QRAsistenciaView : tiene instancia
    ListaAsistenciaController --> ListaAsistenciaServiceModel : tiene instancia
    ListaAsistenciaController --> AuthServiceModel : tiene instancia
```

## CU9: Descargar QR

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class QRAsistenciaView {
        -imgQR: ImageView
        -btnDescargarQR: Button
        -qrController: QRController
        -urlQr: String
        +onCreate(savedInstanceState: Bundle)
        -descargarQR(): void
        -mostrarError(mensaje: String): void
        -mostrarExito(rutaArchivo: String): void
        -configurarListeners(): void
        -generarQR(): void
    }
    class QRController {
        -vista: Activity
        -qrServiceModel: QRServiceModel
        -asistenciaController: AsistenciaController
        +QRController(vista: Activity)
        +descargarQR(url: String, nombreArchivo: String, callback: (Boolean) -> Unit): void
        +generarQR(url: String, callback: (Bitmap?) -> Unit): void
        +procesarQR(codigoQR: String): DatosQR?
        +validarFormatoQR(codigoQR: String): Boolean
    }
    class QRServiceModel {
        +QRServiceModel()
        +descargarQR(url: String, nombreArchivo: String, callback: (Boolean) -> Unit): void
        +generarQR(url: String, callback: (Bitmap?) -> Unit): void
        +generarContenidoQR(listaId: Long, fecha: String, grupoId: Long): String
        +decodificarQR(codigoQR: String): DatosQR?
        +validarExpiracion(datosQR: DatosQR): Boolean
    }

    QRController --> QRAsistenciaView : tiene instancia
    QRController --> QRServiceModel : tiene instancia
```

## CU10: Visualizar Asistencia en Tiempo Real

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class DetalleListaView {
        -recyclerEstudiantes: RecyclerView
        -estudiantesAdapter: EstudiantesAsistenciaAdapter
        -lblInfoLista: TextView
        -lblContadorAsistencias: TextView
        -lblPorcentajeAsistencia: TextView
        -layoutTiempoReal: LinearLayout
        -handler: Handler
        -listaId: Long
        -modoTiempoReal: Boolean
        -listaAsistenciaController: ListaAsistenciaController
        -actualizacionRunnable: Runnable?
        +onCreate(savedInstanceState: Bundle)
        +onResume()
        +onPause()
        +onDestroy()
        -cargarEstudiantes(): void
        -iniciarActualizacionTiempoReal(): void
        -detenerActualizacionTiempoReal(): void
        -actualizarEstadisticas(total: Int, presentes: Int): void
        -inicializarComponentes(): void
        -configurarInterfaz(): void
        -cargarDatos(): void
    }
    class ListaAsistenciaController {
        -vista: Any
        -authServiceModel: AuthServiceModel
        -listaAsistenciaServiceModel: ListaAsistenciaServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +ListaAsistenciaController(vista: DetalleListaView)
        +validarSesionDocente(): Boolean
        +obtenerListaPorId(idLista: Long, callback: (ListaAsistencia?) -> Unit): void
        +obtenerEstudiantesPorLista(idLista: Long, callback: (List<EstudianteAsistencia>?) -> Unit): void
        +obtenerGruposPorDocente(idDocente: Long): List<Grupo>
        +crearListaAsistencia(datosLista: DatosListaAsistencia, idDocente: Long): ListaAsistencia?
    }
    class ListaAsistenciaServiceModel {
        -sharedPreferencesHelper: SharedPreferencesHelper
        -supabase: SupabaseClient
        +ListaAsistenciaServiceModel()
        +inicializar(preferencesHelper: SharedPreferencesHelper): void
        +obtenerListaPorId(idLista: Long, callback: (ListaAsistencia?) -> Unit): void
        +obtenerEstudiantesPorLista(idLista: Long, callback: (List<EstudianteAsistencia>?) -> Unit): void
        +obtenerGruposPorDocente(docenteId: Long, callback: (List<Grupo>?) -> Unit): void
        +calcularEstadisticasAsistencia(estudiantes: List<EstudianteAsistencia>): EstadisticasAsistencia
    }
    class AsistenciaDAOFuncional {
        -supabase: SupabaseClient
        +AsistenciaDAOFuncional()
        +obtenerDetallesPorLista(idLista: Long): List<DetalleLista>
        +obtenerEstudiantesPorGrupo(idGrupo: Long): List<Estudiante>
        +obtenerListaAsistencia(idLista: Long): ListaAsistencia?
        +buscarDetallesPorLista(idLista: Long): List<DetalleLista>
    }

    ListaAsistenciaController --> DetalleListaView : tiene instancia
    ListaAsistenciaController --> ListaAsistenciaServiceModel : tiene instancia
    ListaAsistenciaController --> AuthServiceModel : tiene instancia
    ListaAsistenciaServiceModel --> AsistenciaDAOFuncional : tiene instancia
```

## CU11: Visualizar Historial de Asistencia

```mermaid
---
config:
  layout: elk
  theme: default
  look: classic
---
classDiagram
    class HistorialAsistenciaView {
        -recyclerHistorial: RecyclerView
        -historialAdapter: HistorialListasAdapter
        -spinnerGrupo: Spinner
        -spinnerMateria: Spinner
        -btnFiltrar: Button
        -listaAsistenciaController: ListaAsistenciaController
        -historialCompleto: List<ListaAsistenciaItem>
        +onCreate(savedInstanceState: Bundle)
        -cargarHistorial(): void
        -aplicarFiltros(filtros: Map<String, Any>): void
        -mostrarDetallesLista(idLista: Long): void
        -inicializarVistas(): void
        -configurarInterfaz(): void
        -mostrarError(mensaje: String): void
    }
    class ListaAsistenciaController {
        -vista: Any
        -authServiceModel: AuthServiceModel
        -listaAsistenciaServiceModel: ListaAsistenciaServiceModel
        -sharedPreferencesHelper: SharedPreferencesHelper
        +ListaAsistenciaController(vista: HistorialAsistenciaView)
        +validarSesionDocente(): Boolean
        +obtenerHistorialDocente(idDocente: Long, filtros: Map<String, Any>, callback: (List<ListaAsistenciaItem>?) -> Unit): void
        +obtenerDetallesLista(idLista: Long, callback: (List<DetalleAsistenciaItem>?) -> Unit): void
        +obtenerGruposDocente(idDocente: Long): List<Grupo>
        +obtenerMateriasPorDocente(idDocente: Long): List<Materia>
    }
    class ListaAsistenciaServiceModel {
        -sharedPreferencesHelper: SharedPreferencesHelper
        -supabase: SupabaseClient
        +ListaAsistenciaServiceModel()
        +inicializar(preferencesHelper: SharedPreferencesHelper): void
        +buscarListasPorDocente(idDocente: Long, filtros: Map<String, Any>, callback: (List<ListaAsistenciaCompleta>?) -> Unit): void
        +obtenerDetallesCompletosLista(idLista: Long, callback: (List<DetalleAsistenciaCompleto>?) -> Unit): void
        +obtenerGruposPorDocente(docenteId: Long, callback: (List<Grupo>?) -> Unit): void
        +obtenerMateriasPorDocente(docenteId: Long, callback: (List<Materia>?) -> Unit): void
    }
    class AsistenciaDAOFuncional {
        -supabase: SupabaseClient
        +AsistenciaDAOFuncional()
        +obtenerGruposPorDocente(idDocente: Long): List<Grupo>
        +obtenerListasPorGrupos(idsGrupos: List<Long>, filtros: Map<String, Any>): List<ListaAsistencia>
        +obtenerDetallesPorLista(idLista: Long): List<DetalleLista>
        +obtenerEstudiantes(idsEstudiantes: List<Long>): List<Estudiante>
        +obtenerMateriasPorGrupos(idsGrupos: List<Long>): List<Materia>
    }

    ListaAsistenciaController --> HistorialAsistenciaView : tiene instancia
    ListaAsistenciaController --> ListaAsistenciaServiceModel : tiene instancia
    ListaAsistenciaController --> AuthServiceModel : tiene instancia
    ListaAsistenciaServiceModel --> AsistenciaDAOFuncional : tiene instancia
```
