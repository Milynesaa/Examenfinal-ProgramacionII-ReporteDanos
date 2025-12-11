package com.example.reportedanos.view.adapter;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reportedanos.R;
import com.example.reportedanos.model.Reporte;
import com.example.reportedanos.utils.ImageHelper;
import com.example.reportedanos.utils.LocationHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 🔄 Adapter para el RecyclerView de reportes
 * Muestra la lista de reportes en tarjetas (cards)
 */
public class ReporteAdapter extends RecyclerView.Adapter<ReporteAdapter.ReporteViewHolder> {

    private List<Reporte> reportes = new ArrayList<>();
    private OnReporteClickListener listener;

    /**
     * Interface para manejar clicks en los reportes
     */
    public interface OnReporteClickListener {
        void onReporteClick(Reporte reporte);
    }

    /**
     * Constructor
     * @param listener Listener para clicks
     */
    public ReporteAdapter(OnReporteClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReporteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reporte, parent, false);
        return new ReporteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReporteViewHolder holder, int position) {
        Reporte reporte = reportes.get(position);
        holder.bind(reporte);
    }

    @Override
    public int getItemCount() {
        return reportes.size();
    }

    /**
     * 🔄 Actualizar la lista de reportes
     * @param nuevosReportes Nueva lista de reportes
     */
    public void setReportes(List<Reporte> nuevosReportes) {
        this.reportes = nuevosReportes != null ? nuevosReportes : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * ViewHolder para cada item de reporte
     */
    class ReporteViewHolder extends RecyclerView.ViewHolder {

        CardView cardView;
        ImageView ivFoto;
        TextView tvNoFoto;
        TextView tvCategoria;
        TextView tvTitulo;
        TextView tvDescripcion;
        TextView tvUbicacion;
        TextView tvFecha;
        ImageView ivEstadoSincronizacion;

        ReporteViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardViewReporte);
            ivFoto = itemView.findViewById(R.id.ivFotoReporte);
            tvNoFoto = itemView.findViewById(R.id.tvNoFoto);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaReporte);
            tvTitulo = itemView.findViewById(R.id.tvTituloReporte);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionReporte);
            tvUbicacion = itemView.findViewById(R.id.tvUbicacionReporte);
            tvFecha = itemView.findViewById(R.id.tvFechaReporte);
            ivEstadoSincronizacion = itemView.findViewById(R.id.ivEstadoSincronizacion);
        }

        void bind(Reporte reporte) {
            // Categoria
            tvCategoria.setText(reporte.getCategoria());

            // Título
            tvTitulo.setText(reporte.getTitulo());

            // Descripción
            tvDescripcion.setText(reporte.getDescripcion());

            // Ubicación GPS
            String ubicacion = "📍 " + LocationHelper.formatearCoordenadas(
                    reporte.getLatitud(), reporte.getLongitud());
            tvUbicacion.setText(ubicacion);

            // Fecha
            tvFecha.setText("📅 " + reporte.getFechaCreacion());

            // Foto
            if (reporte.getFotoPath() != null && !reporte.getFotoPath().isEmpty()
                    && ImageHelper.photoExists(reporte.getFotoPath())) {
                ivFoto.setVisibility(View.VISIBLE);
                tvNoFoto.setVisibility(View.GONE);

                // Cargar imagen optimizada
                Bitmap bitmap = ImageHelper.loadBitmapFromPath(
                        reporte.getFotoPath(), 200, 200);
                if (bitmap != null) {
                    ivFoto.setImageBitmap(bitmap);
                }
            } else {
                ivFoto.setVisibility(View.GONE);
                tvNoFoto.setVisibility(View.VISIBLE);
            }

            // Estado de sincronización
            if (reporte.isSincronizado()) {
                ivEstadoSincronizacion.setImageResource(android.R.drawable.presence_online);
                ivEstadoSincronizacion.setColorFilter(
                        itemView.getContext().getColor(R.color.success_green));
            } else {
                ivEstadoSincronizacion.setImageResource(android.R.drawable.presence_away);
                ivEstadoSincronizacion.setColorFilter(
                        itemView.getContext().getColor(R.color.warning_yellow));
            }

            // Click listener
            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReporteClick(reporte);
                }
            });
        }
    }
}