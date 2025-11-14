package com.example.attendance_control_app.view.student.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance_control_app.R
import com.example.attendance_control_app.model.services.AsistenciaService
import com.example.attendance_control_app.util.EstadoAsistenciaUtil
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale


/**
 * Adaptador para mostrar el historial de asistencias en RecyclerView
 */
class HistorialAdapter(
    private var asistencias: List<AsistenciaService.DetalleAsistenciaCompleto> = emptyList(),
    private val onItemClick: (AsistenciaService.DetalleAsistenciaCompleto) -> Unit = {}
) : RecyclerView.Adapter<HistorialAdapter.HistorialViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistorialViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_historial_asistencia, parent, false)
        return HistorialViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistorialViewHolder, position: Int) {
        holder.bind(asistencias[position])
    }

    override fun getItemCount(): Int = asistencias.size

    /**
     * Actualiza la lista de asistencias
     */
    fun actualizarAsistencias(nuevasAsistencias: List<AsistenciaService.DetalleAsistenciaCompleto>) {
        asistencias = nuevasAsistencias
        notifyDataSetChanged()
    }

    inner class HistorialViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgEstado: ImageView = itemView.findViewById(R.id.imgEstado)
        private val txtFecha: TextView = itemView.findViewById(R.id.txtFecha)
        private val txtHora: TextView = itemView.findViewById(R.id.txtHora)
        private val txtMateria: TextView = itemView.findViewById(R.id.txtMateria)
        private val txtGrupo: TextView = itemView.findViewById(R.id.txtGrupo)
        private val txtUbicacion: TextView = itemView.findViewById(R.id.txtUbicacion)
        private val indicadorPresente: View = itemView.findViewById(R.id.indicadorPresente)

        fun bind(item: AsistenciaService.DetalleAsistenciaCompleto) {
            val detalle = item.detalle
            val lista = item.lista
            val grupo = item.grupo
            val materia = item.materia

            // CAMBIO: Configurar estado de asistencia usando el nuevo sistema de estados
            val colorHex = EstadoAsistenciaUtil.obtenerColor(detalle.estadoAsistencia)
            val color = Color.parseColor(colorHex)

            when (detalle.estadoAsistencia) {
                EstadoAsistenciaUtil.PRESENTE -> {
                    imgEstado.setImageResource(R.drawable.ic_check_circle_24)
                    imgEstado.setColorFilter(color)
                    indicadorPresente.setBackgroundColor(color)
                }
                EstadoAsistenciaUtil.TARDE -> {
                    imgEstado.setImageResource(R.drawable.ic_check_circle_24)
                    imgEstado.setColorFilter(color)
                    indicadorPresente.setBackgroundColor(color)
                }
                EstadoAsistenciaUtil.JUSTIFICADO -> {
                    imgEstado.setImageResource(R.drawable.ic_check_circle_24)
                    imgEstado.setColorFilter(color)
                    indicadorPresente.setBackgroundColor(color)
                }
                EstadoAsistenciaUtil.AUSENTE -> {
                    imgEstado.setImageResource(R.drawable.ic_assignment_24)
                    imgEstado.setColorFilter(color)
                    indicadorPresente.setBackgroundColor(color)
                }
                else -> {
                    imgEstado.setImageResource(R.drawable.ic_assignment_24)
                    imgEstado.setColorFilter(color)
                    indicadorPresente.setBackgroundColor(color)
                }
            }

            // Configurar fecha y hora
            try {
                val fechaHora = LocalDateTime.parse(detalle.horaEscaneada)
                val formatoFecha = DateTimeFormatter.ofPattern("dd 'de' MMMM, yyyy", Locale("es", "ES"))
                val formatoHora = DateTimeFormatter.ofPattern("HH:mm")
                
                txtFecha.text = fechaHora.format(formatoFecha)
                txtHora.text = fechaHora.format(formatoHora)
            } catch (e: Exception) {
                // Fallback si no se puede parsear la fecha
                txtFecha.text = lista.fecha
                txtHora.text = detalle.horaEscaneada
            }

            // Configurar materia
            txtMateria.text = materia?.nombre ?: "Materia no disponible"

            // Configurar grupo
            if (grupo != null) {
                txtGrupo.text = "Grupo ${grupo.nombre} - ${grupo.turno}"
            } else {
                txtGrupo.text = "Información de grupo no disponible"
            }

            // Configurar ubicación (mostrar coordenadas de forma legible)
            txtUbicacion.text = "Ubicación: ${formatearCoordenadas(detalle.lugar)}"

            // Configurar click
            itemView.setOnClickListener {
                onItemClick(item)
            }
        }

        /**
         * Formatea las coordenadas para mostrar de forma más legible
         */
        private fun formatearCoordenadas(lugar: String): String {
            return try {
                val coordenadas = lugar.split(", ")
                if (coordenadas.size == 2) {
                    val lat = coordenadas[0].toDouble()
                    val lng = coordenadas[1].toDouble()
                    "${String.format("%.4f", lat)}, ${String.format("%.4f", lng)}"
                } else {
                    lugar
                }
            } catch (e: Exception) {
                lugar
            }
        }
    }
}
