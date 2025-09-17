package com.example.attendance_control_app.view.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.attendance_control_app.R
import com.example.attendance_control_app.model.entities.EstadoLista
import com.example.attendance_control_app.model.entities.ListaAsistencia

/** Adapter para mostrar el historial de listas de asistencia */
class HistorialAsistenciaAdapter(private val onItemClick: (ListaAsistencia) -> Unit) :
        RecyclerView.Adapter<HistorialAsistenciaAdapter.HistorialViewHolder>() {

    private var listas: List<ListaAsistencia> = emptyList()

    /** Actualiza la lista de asistencias */
    fun actualizarListas(nuevasListas: List<ListaAsistencia>) {
        listas = nuevasListas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistorialViewHolder {
        val view =
                LayoutInflater.from(parent.context)
                        .inflate(R.layout.item_historial_asistencia, parent, false)
        return HistorialViewHolder(view, onItemClick)
    }

    override fun onBindViewHolder(holder: HistorialViewHolder, position: Int) {
        holder.bind(listas[position])
    }

    override fun getItemCount(): Int = listas.size

    /** ViewHolder para cada elemento del historial */
    class HistorialViewHolder(itemView: View, private val onItemClick: (ListaAsistencia) -> Unit) :
            RecyclerView.ViewHolder(itemView) {

        // Referencias a los elementos del layout
        private val lblFecha: TextView = itemView.findViewById(R.id.txtFecha)
        private val lblHorario: TextView = itemView.findViewById(R.id.txtHora)
        private val lblGrupoMateria: TextView = itemView.findViewById(R.id.txtMateria)
        private val lblGrupo: TextView = itemView.findViewById(R.id.txtGrupo)
        private val lblCantidadAsistencia: TextView = itemView.findViewById(R.id.txtUbicacion)
        private val indicadorPresente: View = itemView.findViewById(R.id.indicadorPresente)
        fun bind(lista: ListaAsistencia) {
            // Información básica
            lblFecha.text = formatearFecha(lista.fecha)
            lblHorario.text = "${lista.horaInicio} - ${lista.horaFin}"

            // Estado - usar el indicador visual
            indicadorPresente.setBackgroundColor(
                    itemView.context.getColor(
                            when (lista.estado) {
                                EstadoLista.PROGRESO -> android.R.color.holo_green_dark
                                EstadoLista.FINALIZADO -> android.R.color.holo_red_dark
                            }
                    )
            )

            // Cantidad de asistencias
            lblCantidadAsistencia.text = "${lista.cantidadAsistencia} estudiantes"

            // La información del grupo y materia se carga de forma asíncrona
            lblGrupoMateria.text = "Cargando..."
            lblGrupo.text = "Cargando grupo..."

            // Configurar click listener
            itemView.setOnClickListener { onItemClick(lista) }
        }

        /** Formatea la fecha para mostrar de forma más legible */
        private fun formatearFecha(fecha: String): String {
            return try {
                // La fecha viene en formato YYYY-MM-DD
                val partes = fecha.split("-")
                if (partes.size == 3) {
                    val dia = partes[2]
                    val mes =
                            when (partes[1]) {
                                "01" -> "Ene"
                                "02" -> "Feb"
                                "03" -> "Mar"
                                "04" -> "Abr"
                                "05" -> "May"
                                "06" -> "Jun"
                                "07" -> "Jul"
                                "08" -> "Ago"
                                "09" -> "Sep"
                                "10" -> "Oct"
                                "11" -> "Nov"
                                "12" -> "Dic"
                                else -> partes[1]
                            }
                    val año = partes[0]
                    "$dia $mes $año"
                } else {
                    fecha
                }
            } catch (e: Exception) {
                fecha
            }
        }
    }
}
