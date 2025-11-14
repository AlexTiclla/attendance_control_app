package com.example.attendance_control_app.view.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance_control_app.R
import com.example.attendance_control_app.model.entities.DetalleLista
import com.example.attendance_control_app.model.entities.Estudiante
import com.example.attendance_control_app.util.EstadoAsistenciaUtil
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter para mostrar la lista de estudiantes con su asistencia
 */
class EstudiantesAsistenciaAdapter(
    private val onJustificacionClick: ((EstudianteAsistencia) -> Unit)? = null
) : RecyclerView.Adapter<EstudiantesAsistenciaAdapter.EstudianteViewHolder>() {
    
    // Datos que combina información del estudiante y su detalle de asistencia
    data class EstudianteAsistencia(
        val estudiante: Estudiante,
        val detalle: DetalleLista
    )
    
    private var estudiantesAsistencia: List<EstudianteAsistencia> = emptyList()
    
    /**
     * Actualiza la lista de estudiantes
     */
    fun actualizarEstudiantes(nuevosEstudiantes: List<EstudianteAsistencia>) {
        estudiantesAsistencia = nuevosEstudiantes.sortedBy { it.detalle.horaEscaneada }
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EstudianteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_estudiante_asistencia, parent, false)
        return EstudianteViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: EstudianteViewHolder, position: Int) {
        val estudianteAsistencia = estudiantesAsistencia[position]
        holder.bind(estudianteAsistencia)
        
        // Configurar click solo si está justificado
        if (estudianteAsistencia.detalle.estadoAsistencia == "justificado") {
            holder.itemView.setOnClickListener {
                onJustificacionClick?.invoke(estudianteAsistencia)
            }
            // Indicar visualmente que es clickeable
            holder.itemView.isClickable = true
            holder.itemView.isFocusable = true
        } else {
            holder.itemView.setOnClickListener(null)
            holder.itemView.isClickable = false
            holder.itemView.isFocusable = false
        }
    }
    
    override fun getItemCount(): Int = estudiantesAsistencia.size
    
    /**
     * ViewHolder para cada elemento de estudiante
     */
    class EstudianteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        
        private val lblNombreEstudiante: TextView = itemView.findViewById(R.id.lblNombreEstudiante)
        private val lblCodigoEstudiante: TextView = itemView.findViewById(R.id.lblCodigoEstudiante)
        private val lblHoraAsistencia: TextView = itemView.findViewById(R.id.lblHoraAsistencia)
        private val lblLugarAsistencia: TextView = itemView.findViewById(R.id.lblLugarAsistencia)
        private val lblEstadoAsistencia: TextView = itemView.findViewById(R.id.lblEstadoAsistencia)
        
        fun bind(estudianteAsistencia: EstudianteAsistencia) {
            val estudiante = estudianteAsistencia.estudiante
            val detalle = estudianteAsistencia.detalle
            
            // Información del estudiante
            lblNombreEstudiante.text = "Estudiante ${estudiante.id}"
            lblCodigoEstudiante.text = "Registro: ${estudiante.registro}"
            
            // Información de la asistencia
            lblHoraAsistencia.text = formatearHora(detalle.horaEscaneada)
            lblLugarAsistencia.text = "Lugar: ${detalle.lugar}"

            // CAMBIO: Estado de asistencia con nuevo sistema de estados
            lblEstadoAsistencia.text = EstadoAsistenciaUtil.obtenerTexto(detalle.estadoAsistencia).uppercase()
            val colorHex = EstadoAsistenciaUtil.obtenerColor(detalle.estadoAsistencia)
            lblEstadoAsistencia.setTextColor(Color.parseColor(colorHex))
        }
        
        /**
         * Formatea la hora de escaneo para mostrar solo hora y minutos
         */
        private fun formatearHora(horaEscaneada: String): String {
            // Si no hay hora (estudiante ausente sin registro), mostrar mensaje apropiado
            if (horaEscaneada.isEmpty() || horaEscaneada.isBlank()) {
                return "Hora: --:--"
            }
            
            return try {
                val formatoEntrada = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val formatoSalida = SimpleDateFormat("HH:mm", Locale.getDefault())
                val fecha = formatoEntrada.parse(horaEscaneada)
                "Hora: ${formatoSalida.format(fecha!!)}"
            } catch (e: Exception) {
                "Hora: --:--"
            }
        }
    }
}
