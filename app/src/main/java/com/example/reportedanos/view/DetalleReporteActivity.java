package com.example.reportedanos.view;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import com.example.reportedanos.R;
import com.example.reportedanos.model.Reporte;
import com.example.reportedanos.utils.ImageHelper;
import com.example.reportedanos.utils.LocationHelper;
import com.example.reportedanos.viewmodel.ReporteViewModel;
import com.google.android.material.button.MaterialButton;

/**
 * 🔍 Activity para ver los detalles de un reporte
 * Permite ver, editar, eliminar y sincronizar reportes
 */
public class DetalleReporteActivity extends AppCompatActivity {

    private ReporteViewModel viewModel;
    private Reporte reporteActual;
    private int reporteId;

    // UI Components
    private ImageView ivFoto;
    private TextView tvEstado;
    private CardView cardEstado;
    private TextView tvTitulo;
    private TextView tvDescripcion;
    private TextView tvUbicacion;
    private TextView tvFechaCreacion;
    private TextView tvFechaModificacion;
    private MaterialButton btnEnviarServidor;
    private MaterialButton btnEditar;
    private MaterialButton btnEliminar;
    private MaterialButton btnAbrirMapa;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_reporte);

        // Obtener ID del reporte
        reporteId = getIntent().getIntExtra("REPORTE_ID", -1);

        if (reporteId == -1) {
            Toast.makeText(this, "❌ Error: Reporte no encontrado",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Inicializar ViewModel
        viewModel = new ViewModelProvider(this).get(ReporteViewModel.class);

        // Inicializar vistas
        initViews();

        // Cargar datos del reporte
        cargarReporte();

        // Configurar listeners
        setupListeners();

        // Observar datos
        observeData();
    }

    /**
     * 🎨 Inicializar vistas
     */
    private void initViews() {
        ivFoto = findViewById(R.id.ivFoto);
        tvEstado = findViewById(R.id.tvEstado);
        cardEstado = findViewById(R.id.cardEstado);
        tvTitulo = findViewById(R.id.tvTitulo);
        tvDescripcion = findViewById(R.id.tvDescripcion);
        tvUbicacion = findViewById(R.id.tvUbicacion);
        tvFechaCreacion = findViewById(R.id.tvFechaCreacion);
        tvFechaModificacion = findViewById(R.id.tvFechaModificacion);
        btnEnviarServidor = findViewById(R.id.btnEnviarServidor);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnAbrirMapa = findViewById(R.id.btnAbrirMapa);
        progressBar = findViewById(R.id.progressBar);
    }

    /**
     * 📥 Cargar datos del reporte
     */
    private void cargarReporte() {
        viewModel.getReporteById(reporteId).observe(this, reporte -> {
            if (reporte != null) {
                reporteActual = reporte;
                mostrarDatosReporte(reporte);
            } else {
                Toast.makeText(this, "❌ Reporte no encontrado",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    /**
     * 📊 Mostrar datos del reporte en la UI
     */
    private void mostrarDatosReporte(Reporte reporte) {
        // Título y descripción
        tvTitulo.setText(reporte.getTitulo());
        tvDescripcion.setText(reporte.getDescripcion());

        // Ubicación
        String ubicacion = LocationHelper.formatearCoordenadas(
                reporte.getLatitud(), reporte.getLongitud());
        tvUbicacion.setText(ubicacion);

        // Fechas
        tvFechaCreacion.setText(reporte.getFechaCreacion());
        tvFechaModificacion.setText(reporte.getFechaModificacion());

        // Estado de sincronización
        if (reporte.isSincronizado()) {
            tvEstado.setText(getString(R.string.estado_sincronizado));
            tvEstado.setBackgroundColor(getColor(R.color.success_green));
            btnEnviarServidor.setEnabled(false);
            btnEnviarServidor.setText("✅ Ya sincronizado");
        } else {
            tvEstado.setText(getString(R.string.estado_pendiente));
            tvEstado.setBackgroundColor(getColor(R.color.warning_yellow));
            btnEnviarServidor.setEnabled(true);
            btnEnviarServidor.setText(getString(R.string.btn_enviar_servidor));
        }

        // Foto
        if (reporte.getFotoPath() != null && !reporte.getFotoPath().isEmpty()
                && ImageHelper.photoExists(reporte.getFotoPath())) {
            Bitmap bitmap = ImageHelper.loadBitmapFromPath(
                    reporte.getFotoPath(), 800, 800);
            if (bitmap != null) {
                ivFoto.setImageBitmap(bitmap);
            }
        } else {
            // Mostrar imagen por defecto
            ivFoto.setImageResource(android.R.drawable.ic_menu_camera);
        }
    }

    /**
     * 🎯 Configurar listeners
     */
    private void setupListeners() {
        // Enviar al servidor
        btnEnviarServidor.setOnClickListener(v -> {
            if (reporteActual != null) {
                mostrarDialogoConfirmacionEnvio();
            }
        });

        // Editar
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(DetalleReporteActivity.this,
                    AgregarReporteActivity.class);
            intent.putExtra("REPORTE_ID", reporteId);
            startActivity(intent);
        });

        // Eliminar
        btnEliminar.setOnClickListener(v -> {
            if (reporteActual != null) {
                mostrarDialogoConfirmacionEliminar();
            }
        });

        // Abrir en mapa
        btnAbrirMapa.setOnClickListener(v -> {
            if (reporteActual != null) {
                abrirEnMapa();
            }
        });
    }

    /**
     * 👀 Observar datos del ViewModel
     */
    private void observeData() {
        viewModel.getCargando().observe(this, cargando -> {
            if (cargando) {
                progressBar.setVisibility(View.VISIBLE);
                deshabilitarBotones();
            } else {
                progressBar.setVisibility(View.GONE);
                habilitarBotones();
            }
        });

        viewModel.getMensajeExito().observe(this, mensaje -> {
            if (mensaje != null) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                viewModel.limpiarMensajes();

                // Si se eliminó, volver atrás
                if (mensaje.contains("eliminado")) {
                    finish();
                }
            }
        });

        viewModel.getMensajeError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                viewModel.limpiarMensajes();
            }
        });
    }

    /**
     * 📤 Mostrar diálogo de confirmación para enviar al servidor
     */
    private void mostrarDialogoConfirmacionEnvio() {
        new AlertDialog.Builder(this)
                .setTitle("📤 Enviar al Servidor")
                .setMessage("¿Desea enviar este reporte al servidor?")
                .setPositiveButton("Enviar", (dialog, which) -> {
                    viewModel.enviarAlServidor(reporteActual);
                })
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_menu_upload)
                .show();
    }

    /**
     * 🗑️ Mostrar diálogo de confirmación para eliminar
     */
    private void mostrarDialogoConfirmacionEliminar() {
        new AlertDialog.Builder(this)
                .setTitle("🗑️ Eliminar Reporte")
                .setMessage("¿Está seguro de que desea eliminar este reporte? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    viewModel.delete(reporteActual);
                })
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_menu_delete)
                .show();
    }

    /**
     * 🗺️ Abrir ubicación en Google Maps
     */
    private void abrirEnMapa() {
        String url = LocationHelper.getGoogleMapsUrl(
                reporteActual.getLatitud(), reporteActual.getLongitud());

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            // Si Google Maps no está instalado, abrir en navegador
            intent.setPackage(null);
            startActivity(intent);
        }
    }

    /**
     * 🔒 Deshabilitar botones durante operaciones
     */
    private void deshabilitarBotones() {
        btnEnviarServidor.setEnabled(false);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    /**
     * 🔓 Habilitar botones después de operaciones
     */
    private void habilitarBotones() {
        if (reporteActual != null && !reporteActual.isSincronizado()) {
            btnEnviarServidor.setEnabled(true);
        }
        btnEditar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar datos al volver de edición
        cargarReporte();
    }
}