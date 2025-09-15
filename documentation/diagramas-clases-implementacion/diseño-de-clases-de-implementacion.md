# Diagramas de Clases de Implementación

Este documento contiene los diagramas de clases de implementación para cada caso de uso del sistema de control de asistencia. Estos diagramas muestran la estructura estática del sistema, incluyendo las clases que implementarán cada caso de uso siguiendo el patrón MVC.

> **Nota**: La aplicación utiliza Supabase con PostgreSQL como base de datos en la nube, en lugar de SQLite local.

## CU7: Inicio de Sesión

```mermaid
---
config:
  layout: elk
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
        +validarLogin(usuario: String, password: String): ResultadoAutenticacion
        -manejarErrorAutenticacion(error: Exception): ResultadoAutenticacion
    }
    class AuthService {
        -supabase: SupabaseClient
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
    LoginActivity --> AuthController
    AuthController --> AuthService : usa
    AuthService --> UsuarioDAO : usa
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
    class MainActivity {
        -btnCerrarSesion: Button
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        +cerrarSesion(): void
    }
    class AuthController {
        +cerrarSesion(): boolean
    }
    class AuthService {
        +invalidarSesion(): boolean
        -eliminarTokens(): void
        -limpiarDatosSesion(): void
    }
    class SharedPreferencesHelper {
        +guardarDato(clave: String, valor: String): void
        +obtenerDato(clave: String): String?
        +eliminarDato(clave: String): void
        +limpiarTodo(): void
    }
    MainActivity --> AuthController
    AuthController --> AuthService : usa
    AuthService --> SharedPreferencesHelper : usa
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
    EstudianteMainActivity --> GeolocalizacionService : usa
    EstudianteMainActivity --> PermisosHelper : usa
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
        +registrarAsistenciaManual(codigo: String, idEstudiante: Long): ResultadoAsistencia
        -validarCodigoFormato(codigo: String): boolean
    }
    class AsistenciaService {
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
    AsistenciaController --> AsistenciaService : usa
    AsistenciaController --> GeolocalizacionService : usa
    AsistenciaService --> AsistenciaDAO : usa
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
        +onCreate(savedInstanceState: Bundle)
        +onStart()
        -cargarDatosUsuario(): void
        -actualizarPerfil(): void
        -validarCampos(): boolean
        -mostrarError(mensaje: String): void
        -mostrarExito(): void
    }
    class PerfilController {
        +obtenerPerfilUsuario(idUsuario: Long): Usuario?
        +actualizarPerfil(idUsuario: Long, nuevosDatos: Map~String, Any~): ResultadoActualizacion
    }
    class PerfilService {
        +obtenerUsuario(idUsuario: Long): Usuario?
        +validarDatos(nuevosDatos: Map~String, Any~): boolean
        +actualizarUsuario(idUsuario: Long, nuevosDatos: Map~String, Any~): boolean
    }
    class UsuarioDAO {
        -supabase: SupabaseClient
        +buscarUsuarioPorId(id: Long): Usuario?
        +actualizarUsuario(id: Long, nuevosDatos: Map<String, Any>): Int
    }
    PerfilActivity --> PerfilController
    PerfilController --> PerfilService : usa
    PerfilService --> UsuarioDAO : usa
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
        +registrarAsistenciaQR(datosQR: DatosQR, idEstudiante: Long): ResultadoAsistencia
    }
    class AsistenciaService {
        +validarAsistencia(datosQR: DatosQR, ubicacionActual: Location): boolean
        +registrarAsistencia(idEstudiante: Long, listaAsistencia: ListaAsistencia): boolean
    }
    ScanQRActivity --> QRController
    QRController --> QRService : usa
    QRController --> AsistenciaController : usa
    AsistenciaController --> AsistenciaService : usa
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
        +obtenerHistorialEstudiante(idEstudiante: Long): List~HistorialItem~
        +filtrarHistorial(historial: List~HistorialItem~, filtros: Map~String, Any~): List~HistorialItem~
    }
    class AsistenciaService {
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
    HistorialController --> AsistenciaService : usa
    AsistenciaService --> AsistenciaDAO : usa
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
        +obtenerGruposDocente(idDocente: Long): List~Grupo~
        +crearListaAsistencia(datosLista: DatosListaAsistencia, idDocente: Long): ListaAsistencia?
    }
    class QRController {
        +generarQR(idLista: Long, datosLista: DatosListaAsistencia): Bitmap?
    }
    class AsistenciaService {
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
    GenerarQRActivity --> AsistenciaController
    GenerarQRActivity --> QRController
    AsistenciaController --> AsistenciaService : usa
    QRController --> QRService : usa
    AsistenciaService --> AsistenciaDAO : usa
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
        +descargarQR(imagenQR: Bitmap): String?
    }
    class QRService {
        +guardarImagenLocal(imagenQR: Bitmap): String?
        -generarNombreArchivo(): String
        -obtenerDirectorioAlmacenamiento(): File?
    }
    class FileHelper {
        +guardarBitmap(bitmap: Bitmap, nombreArchivo: String, directorio: File): String?
        +compartirImagen(context: Context, archivo: File): void
    }
    GenerarQRActivity --> QRController
    QRController --> QRService : usa
    QRService --> FileHelper : usa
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
        +obtenerAsistenciaActual(idLista: Long): ResultadoMonitoreo
        +calcularEstadisticas(detalles: List~DetalleLista~, totalEstudiantes: Int): EstadisticasAsistencia
    }
    class AsistenciaService {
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
    MonitoreoAsistenciaActivity --> AsistenciaController
    AsistenciaController --> AsistenciaService : usa
    AsistenciaService --> AsistenciaDAO : usa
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
        +obtenerHistorialDocente(idDocente: Long, filtros: Map~String, Any~): List~ListaAsistenciaItem~
        +obtenerDetallesLista(idLista: Long): List~DetalleAsistenciaItem~
        +obtenerGruposDocente(idDocente: Long): List~Grupo~
        +obtenerMateriasPorDocente(idDocente: Long): List~Materia~
    }
    class AsistenciaService {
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
    HistorialDocenteActivity --> HistorialController
    HistorialController --> AsistenciaService : usa
    AsistenciaService --> AsistenciaDAO : usa
```
