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
    class LoginActivity {
        -txtUsuario: EditText
        -txtPassword: EditText
        -btnLogin: Button
        -progressBar: ProgressBar
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        +introducirCredenciales(usuario: String, password: String): void
        -validarCampos(): boolean
        -mostrarError(mensaje: String): void
        -mostrarProgressBar(visible: boolean): void
        -redirigirSegunTipoUsuario(tipoUsuario: String): void
    }
    class AuthController {

        +AuthController(vista: LoginActivity)
        +validarLogin(usuario: String, password: String): ResultadoAutenticacion
        -manejarErrorAutenticacion(error: Exception): ResultadoAutenticacion
    }
    class AuthService {
        -supabase: SupabaseClient
        +AuthService(usuarioDAO: UsuarioDAO)
        +autenticar(usuario: String, password: String): ResultadoAutenticacion
        -manejarRespuestaSupabase(response: Response): ResultadoAutenticacion
        -generarSesion(usuario: Usuario): Sesion
    }
    class UsuarioDAO {
        -supabase: SupabaseClient
        +buscarUsuario(nombreUsuario: String): Usuario?
        +buscarUsuarioPorId(id: Long): Usuario?
        +buscarUsuarioPorCorreo(correo: String): Usuario?
        -mapearJsonAUsuario(jsonData: JsonObject): Usuario
    }
    class SupabaseClient {
        -API_URL: String
        -API_KEY: String
        +from(tabla: String): QueryBuilder
        +rpc(funcion: String, parametros: Map<String, Any>): Response
        +auth: GotrueClient
    }

    AuthController --> LoginActivity : tiene instancia
    AuthController --> AuthService : tiene instancia
    AuthService --> UsuarioDAO : tiene instancia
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
    class EstudianteMainActivity {
        -btnCerrarSesion: Button
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cerrarSesionYRedirigir(): void
    }
    class DocenteMainActivity {
        -btnCerrarSesion: Button
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cerrarSesionYRedirigir(): void
    }
    class EstudianteController {

        +EstudianteController(vista: EstudianteMainActivity)
        +cerrarSesion(): boolean
        +estaLogueado(): boolean
        +validarSesionActual(): boolean
    }
    class DocenteController {

        +DocenteController(vista: DocenteMainActivity)
        +cerrarSesion(): boolean
        +estaLogueado(): boolean
        +validarSesionActual(): boolean
    }
    class AuthService {

        +AuthService()
        +invalidarSesion(): boolean
        +inicializar(sharedPreferencesHelper: SharedPreferencesHelper): void
        -eliminarTokens(): void
        -limpiarDatosSesion(): void
    }
    class SharedPreferencesHelper {
        +guardarDato(clave: String, valor: String): void
        +obtenerDato(clave: String): String?
        +eliminarDato(clave: String): void
        +cerrarSesion(): void
        +limpiarTodo(): void
    }

    EstudianteController --> EstudianteMainActivity : tiene instancia
    EstudianteController --> AuthService : tiene instancia
    DocenteController --> DocenteMainActivity : tiene instancia
    DocenteController --> AuthService : tiene instancia
    AuthService --> SharedPreferencesHelper : tiene instancia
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
    class EstudianteMainActivity {
        -PERMISSION_REQUEST_CODE: Int
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -verificarPermisos(): void
        -solicitarPermisos(): void
        +onRequestPermissionsResult(requestCode: Int, permissions: Array~String~, grantResults: IntArray): void
        -manejarResultadoPermisos(grantResults: IntArray): void
    }
    class GeolocalizacionController {

        +GeolocalizacionController(vista: EstudianteMainActivity)
        +verificarPermisos(): Boolean
        +solicitarPermisos(): void
        +manejarResultadoPermisos(grantResults: IntArray): void
    }
    class GeolocalizacionService {
        -locationManager: LocationManager
        +verificarPermisos(): Boolean
        +obtenerUbicacionActual(): Location?
        -iniciarActualizacionesUbicacion(): void
        -detenerActualizacionesUbicacion(): void
        +onLocationChanged(location: Location): void
    }
    class PermisosHelper {
        +verificarPermiso(context: Context, permiso: String): Boolean
        +solicitarPermiso(activity: Activity, permiso: String, requestCode: Int): void
        +debeExplicarRazon(activity: Activity, permiso: String): Boolean
    }

    GeolocalizacionController --> EstudianteMainActivity : tiene instancia
    GeolocalizacionController --> GeolocalizacionService : tiene instancia
    GeolocalizacionController --> PermisosHelper : tiene instancia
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
    class RegistroManualActivity {
        -txtCodigo: EditText
        -btnRegistrar: Button
        -progressBar: ProgressBar
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -registrarAsistencia(codigo: String): void
        -validarCodigo(codigo: String): boolean
        -mostrarError(mensaje: String): void
        -mostrarExito(mensaje: String): void
    }
    class AsistenciaController {
        -vista: RegistroManualActivity
        -asistenciaService: AsistenciaService
        -geolocalizacionService: GeolocalizacionService
        +AsistenciaController(vista: RegistroManualActivity)
        +registrarAsistenciaManual(codigo: String, idEstudiante: Long): ResultadoAsistencia
        -validarCodigoFormato(codigo: String): boolean
    }
    class AsistenciaService {
        -asistenciaDAO: AsistenciaDAO
        +AsistenciaService(asistenciaDAO: AsistenciaDAO)
        +validarCodigo(codigo: String): ListaAsistencia?
        +validarUbicacion(ubicacionActual: Location, ubicacionClase: Location): boolean
        +registrarAsistencia(idEstudiante: Long, listaAsistencia: ListaAsistencia): boolean
        -calcularDistancia(ubicacion1: Location, ubicacion2: Location): Float
    }
    class GeolocalizacionService {
        +obtenerUbicacionActual(): Location?
        +validarUbicacionEnRango(ubicacionActual: Location, ubicacionClase: Location, radioPermitido: Float): boolean
    }
    class AsistenciaDAO {
        -supabase: SupabaseClient
        +buscarListaPorCodigo(codigo: String): ListaAsistencia?
        +guardarDetalleLista(detalle: DetalleLista): Long
        +actualizarContadorAsistencia(idLista: Long): void
    }
    RegistroManualActivity --> AsistenciaController
    AsistenciaController --> RegistroManualActivity : tiene instancia
    AsistenciaController --> AsistenciaService : tiene instancia
    AsistenciaController --> GeolocalizacionService : tiene instancia
    AsistenciaService --> AsistenciaDAO : tiene instancia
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
    class PerfilActivity {
        -txtNombre: EditText
        -txtApellido: EditText
        -txtTelefono: EditText
        -txtCorreo: EditText
        -btnGuardar: Button
        -progressBar: ProgressBar
        -btnVolver: Button
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cargarDatosUsuario(): void
        -actualizarPerfil(): void
        -validarCampos(): boolean
        +mostrarError(mensaje: String): void
        +mostrarExito(mensaje: String): void
        -mostrarProgressBar(visible: boolean): void
    }
    class PerfilController {

        +PerfilController(vista: PerfilActivity)
        +obtenerPerfilUsuario(): Usuario?
        +actualizarPerfil(nuevosDatos: Map~String, Any~): ResultadoActualizacion
        -manejarErrorActualizacion(error: Exception): ResultadoActualizacion
    }
    class PerfilService {

        +PerfilService()
        +inicializar(sharedPreferencesHelper: SharedPreferencesHelper): void
        +obtenerUsuario(idUsuario: Long): Usuario?
        +validarDatos(nuevosDatos: Map~String, Any~): boolean
        +actualizarUsuario(idUsuario: Long, nuevosDatos: Map~String, Any~): boolean
        +obtenerNombreCompleto(idUsuario: Long): String?
    }
    class UsuarioDAO {
        -supabase: SupabaseClient
        +buscarUsuarioPorId(id: Long): Usuario?
        +actualizarUsuario(id: Long, nuevosDatos: Map<String, Any>): Int
    }
    class SharedPreferencesHelper {
        +obtenerUsuarioId(): Long
        +actualizarNombreUsuario(nuevoNombre: String): void
        +obtenerTipoUsuario(): String?
    }
    class ResultadoActualizacion {
        +exitoso: Boolean
        +mensaje: String?
    }

    PerfilController --> PerfilActivity : tiene instancia
    PerfilController --> PerfilService : tiene instancia
    PerfilService --> UsuarioDAO : tiene instancia
    PerfilService --> SharedPreferencesHelper : tiene instancia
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
    class ScanQRActivity {
        -surfaceView: SurfaceView
        -barcodeDetector: BarcodeDetector
        -cameraSource: CameraSource
        +onCreate(savedInstanceState: Bundle)
        +onResume()
        +onPause()
        -iniciarCamara(): void
        -procesarCodigoQR(codigoQR: String): void
        -mostrarError(mensaje: String): void
        -mostrarExito(mensaje: String): void
    }
    class QRController {
        -vista: ScanQRActivity
        -qrService: QRService
        -asistenciaController: AsistenciaController
        +QRController(vista: ScanQRActivity)
        +iniciarCamara(): boolean
        +procesarQR(codigoQR: String): DatosQR?
        +registrarAsistenciaQR(datosQR: DatosQR, idEstudiante: Long): ResultadoAsistencia
    }
    class QRService {
        +decodificarQR(codigoQR: String): DatosQR?
        -validarFormatoQR(datos: String): boolean
        -desencriptarDatos(datosEncriptados: String): String
    }
    class AsistenciaController {
        -asistenciaService: AsistenciaService
        +AsistenciaController(asistenciaService: AsistenciaService)
        +registrarAsistenciaQR(datosQR: DatosQR, idEstudiante: Long): ResultadoAsistencia
    }
    class AsistenciaService {
        +validarAsistencia(datosQR: DatosQR, ubicacionActual: Location): boolean
        +registrarAsistencia(idEstudiante: Long, listaAsistencia: ListaAsistencia): boolean
    }
    ScanQRActivity --> QRController
    QRController --> ScanQRActivity : tiene instancia
    QRController --> QRService : tiene instancia
    QRController --> AsistenciaController : tiene instancia
    AsistenciaController --> AsistenciaService : tiene instancia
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
    class HistorialEstudianteActivity {
        -recyclerView: RecyclerView
        -adapter: HistorialAdapter
        -spinnerFiltro: Spinner
        -btnFiltrar: Button
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cargarHistorial(): void
        -aplicarFiltros(filtros: Map~String, Any~): void
        -mostrarError(mensaje: String): void
    }
    class HistorialController {
        -vista: HistorialEstudianteActivity
        -asistenciaService: AsistenciaService
        +HistorialController(vista: HistorialEstudianteActivity)
        +obtenerHistorialEstudiante(idEstudiante: Long): List~HistorialItem~
        +filtrarHistorial(historial: List~HistorialItem~, filtros: Map~String, Any~): List~HistorialItem~
    }
    class AsistenciaService {
        -asistenciaDAO: AsistenciaDAO
        +AsistenciaService(asistenciaDAO: AsistenciaDAO)
        +buscarAsistenciasPorEstudiante(idEstudiante: Long): List~DetalleAsistencia~
        +obtenerInformacionCompleta(detalles: List~DetalleAsistencia~): List~HistorialItem~
        +filtrarPorFecha(historial: List~HistorialItem~, fechaInicio: Date, fechaFin: Date): List~HistorialItem~
        +filtrarPorMateria(historial: List~HistorialItem~, idMateria: Long): List~HistorialItem~
    }
    class AsistenciaDAO {
        -supabase: SupabaseClient
        +obtenerDetallesPorEstudiante(idEstudiante: Long): List~DetalleLista~
        +obtenerListasAsistencia(idsListas: List~Long~): List~ListaAsistencia~
        +obtenerGrupos(idsGrupos: List~Long~): List~Grupo~
        +obtenerMaterias(idsMaterias: List~Long~): List~Materia~
    }
    HistorialEstudianteActivity --> HistorialController
    HistorialController --> HistorialEstudianteActivity : tiene instancia
    HistorialController --> AsistenciaService : tiene instancia
    AsistenciaService --> AsistenciaDAO : tiene instancia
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
    class GenerarQRActivity {
        -spinnerGrupo: Spinner
        -txtFecha: EditText
        -txtHoraInicio: EditText
        -txtHoraFin: EditText
        -btnGenerar: Button
        -imgQR: ImageView
        +onCreate(savedInstanceState: Bundle)
        -cargarGrupos(): void
        -generarQR(): void
        -validarCampos(): boolean
        -mostrarError(mensaje: String): void
        -mostrarQR(imagenQR: Bitmap): void
    }
    class AsistenciaController {

        +AsistenciaController(vista: GenerarQRActivity)
        +obtenerGruposDocente(idDocente: Long): List~Grupo~
        +crearListaAsistencia(datosLista: DatosListaAsistencia, idDocente: Long): ListaAsistencia?
    }
    class QRController {

        +QRController(vista: GenerarQRActivity)
        +generarQR(idLista: Long, datosLista: DatosListaAsistencia): Bitmap?
    }
    class AsistenciaService {

        +AsistenciaService(asistenciaDAO: AsistenciaDAO)
        +obtenerGruposPorDocente(idDocente: Long): List~Grupo~
        +validarDatosLista(datosLista: DatosListaAsistencia): boolean
        +guardarListaAsistencia(datosLista: DatosListaAsistencia): Long
    }
    class QRService {
        +crearDatosQR(idLista: Long, datosLista: DatosListaAsistencia): String
        +generarImagenQR(datosQR: String): Bitmap
        -encriptarDatos(datos: String): String
    }
    class AsistenciaDAO {
        -supabase: SupabaseClient
        +obtenerGruposPorDocente(idDocente: Long): List~Grupo~
        +insertarListaAsistencia(nuevaLista: ListaAsistencia): Long
    }

    AsistenciaController --> GenerarQRActivity : tiene instancia
    AsistenciaController --> AsistenciaService : tiene instancia
    QRController --> GenerarQRActivity : tiene instancia
    QRController --> QRService : tiene instancia
    AsistenciaService --> AsistenciaDAO : tiene instancia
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
    class GenerarQRActivity {
        -imgQR: ImageView
        -btnDescargar: Button
        +onCreate(savedInstanceState: Bundle)
        -descargarQR(): void
        -mostrarError(mensaje: String): void
        -mostrarExito(rutaArchivo: String): void
    }
    class QRController {
 
        +QRController(vista: GenerarQRActivity)
        +descargarQR(imagenQR: Bitmap): String?
    }
    class QRService {

        +QRService(fileHelper: FileHelper)
        +guardarImagenLocal(imagenQR: Bitmap): String?
        -generarNombreArchivo(): String
        -obtenerDirectorioAlmacenamiento(): File?
    }
    class FileHelper {
        +guardarBitmap(bitmap: Bitmap, nombreArchivo: String, directorio: File): String?
        +compartirImagen(context: Context, archivo: File): void
    }

    QRController --> GenerarQRActivity : tiene instancia
    QRController --> QRService : tiene instancia
    QRService --> FileHelper : tiene instancia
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
    class MonitoreoAsistenciaActivity {
        -recyclerView: RecyclerView
        -adapter: AsistenciaAdapter
        -txtTotal: TextView
        -txtPorcentaje: TextView
        -handler: Handler
        -idLista: Long
        +onCreate(savedInstanceState: Bundle)
        +onResume()
        +onPause()
        -cargarAsistenciaActual(): void
        -iniciarActualizacionPeriodica(): void
        -detenerActualizacionPeriodica(): void
        -actualizarEstadisticas(total: Int, porcentaje: Float): void
    }
    class AsistenciaController {

        +AsistenciaController(vista: MonitoreoAsistenciaActivity)
        +obtenerAsistenciaActual(idLista: Long): ResultadoMonitoreo
        +calcularEstadisticas(detalles: List~DetalleLista~, totalEstudiantes: Int): EstadisticasAsistencia
    }
    class AsistenciaService {

        +AsistenciaService(asistenciaDAO: AsistenciaDAO)
        +obtenerDetallesLista(idLista: Long): List~DetalleAsistenciaCompleto~
        +obtenerTotalEstudiantes(idGrupo: Long): Int
        +calcularPorcentajeAsistencia(presentes: Int, total: Int): Float
    }
    class AsistenciaDAO {
        -supabase: SupabaseClient
        +buscarDetallesPorLista(idLista: Long): List~DetalleLista~
        +obtenerEstudiantesPorGrupo(idGrupo: Long): List~Estudiante~
        +obtenerListaAsistencia(idLista: Long): ListaAsistencia?
    }
 
    AsistenciaController --> MonitoreoAsistenciaActivity : tiene instancia
    AsistenciaController --> AsistenciaService : tiene instancia
    AsistenciaService --> AsistenciaDAO : tiene instancia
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
    class HistorialDocenteActivity {
        -recyclerView: RecyclerView
        -adapter: HistorialListasAdapter
        -spinnerGrupo: Spinner
        -spinnerMateria: Spinner
        -btnFiltrar: Button
        +onCreate(savedInstanceState: Bundle)
        -cargarHistorial(): void
        -aplicarFiltros(filtros: Map~String, Any~): void
        -mostrarDetallesLista(idLista: Long): void
    }
    class HistorialController {

        +HistorialController(vista: HistorialDocenteActivity)
        +obtenerHistorialDocente(idDocente: Long, filtros: Map~String, Any~): List~ListaAsistenciaItem~
        +obtenerDetallesLista(idLista: Long): List~DetalleAsistenciaItem~
        +obtenerGruposDocente(idDocente: Long): List~Grupo~
        +obtenerMateriasPorDocente(idDocente: Long): List~Materia~
    }
    class AsistenciaService {

        +AsistenciaService(asistenciaDAO: AsistenciaDAO)
        +buscarListasPorDocente(idDocente: Long, filtros: Map~String, Any~): List~ListaAsistenciaCompleta~
        +obtenerDetallesCompletosLista(idLista: Long): List~DetalleAsistenciaCompleto~
        +obtenerGruposPorDocente(idDocente: Long): List~Grupo~
        +obtenerMateriasPorDocente(idDocente: Long): List~Materia~
    }
    class AsistenciaDAO {
        -supabase: SupabaseClient
        +obtenerGruposPorDocente(idDocente: Long): List~Grupo~
        +obtenerListasPorGrupos(idsGrupos: List~Long~, filtros: Map~String, Any~): List~ListaAsistencia~
        +obtenerDetallesPorLista(idLista: Long): List~DetalleLista~
        +obtenerEstudiantes(idsEstudiantes: List~Long~): List~Estudiante~
        +obtenerMateriasPorGrupos(idsGrupos: List~Long~): List~Materia~
    }

    HistorialController --> HistorialDocenteActivity : tiene instancia
    HistorialController --> AsistenciaService : tiene instancia
    AsistenciaService --> AsistenciaDAO : tiene instancia
```