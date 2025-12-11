package com.example.reportedanos.view;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.reportedanos.R;
import com.example.reportedanos.model.Reporte;
import com.example.reportedanos.utils.ImageHelper;
import com.example.reportedanos.utils.LocationHelper;
import com.example.reportedanos.viewmodel.ReporteViewModel;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ➕ Activity para agregar o editar un reporte
 * Captura foto, ubicación GPS y datos del daño
 */
public class AgregarReporteActivity extends AppCompatActivity {

    private ReporteViewModel viewModel;
    private ImageHelper imageHelper;
    private LocationHelper locationHelper;

    // UI Components
    private EditText etTitulo;
    private EditText etDescripcion;
    private Spinner spinnerCategoria;
    private ImageView ivFotoPreview;
    private TextView tvNoFoto;
    private TextView tvUbicacion;
    private TextView tvFechaHora;
    private MaterialButton btnTomarFoto;
    private MaterialButton btnObtenerUbicacion;
    private MaterialButton btnGuardar;
    private ProgressBar progressBar;

    // Datos del reporte
    private String fotoPath = null;
    private double latitud = 0.0;
    private double longitud = 0.0;
    private boolean ubicacionObtenida = false;

    // Para edición
    private int reporteId = -1;
    private boolean modoEdicion = false;
    private Reporte reporteParaEditar = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_reporte);

        // Inicializar helpers
        imageHelper = new ImageHelper(this);
        locationHelper = new LocationHelper(this);

        // Inicializar ViewModel
        viewModel = new ViewModelProvider(this).get(ReporteViewModel.class);

        // Inicializar vistas
        initViews();

        // Verificar si es modo edición
        verificarModoEdicion();

        // Configurar listeners
        setupListeners();

        // Observar datos
        observeData();

        // Actualizar fecha y hora
        actualizarFechaHora();
    }

    /**
     * ✏️ Verificar si es modo edición o creación
     */
    private void verificarModoEdicion() {
        reporteId = getIntent().getIntExtra("REPORTE_ID", -1);
        modoEdicion = reporteId != -1;

        if (modoEdicion) {
            setTitle(getString(R.string.editar_title));
            // Cargar datos del reporte
            viewModel.getReporteById(reporteId).observe(this, reporte -> {
                if (reporte != null) {
                    this.reporteParaEditar = reporte;
                    cargarDatosReporte(reporte);
                }
            });
        } else {
            setTitle(getString(R.string.agregar_title));
        }
    }

    /**
     * 📥 Cargar datos de un reporte existente para editar
     */
    private void cargarDatosReporte(Reporte reporte) {
        etTitulo.setText(reporte.getTitulo());
        etDescripcion.setText(reporte.getDescripcion());

        // Cargar categoría
        setSpinnerSelection(reporte.getCategoria());

        // Ubicación
        latitud = reporte.getLatitud();
        longitud = reporte.getLongitud();
        ubicacionObtenida = true;
        tvUbicacion.setText(String.format(getString(R.string.ubicacion_obtenida),
                latitud, longitud));

        // Foto
        if (reporte.getFotoPath() != null && !reporte.getFotoPath().isEmpty()) {
            fotoPath = reporte.getFotoPath();
            mostrarFotoPreview();
        }
    }

    /**
     * 🎨 Inicializar vistas
     */
    private void initViews() {
        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        ivFotoPreview = findViewById(R.id.ivFotoPreview);
        tvNoFoto = findViewById(R.id.tvNoFoto);
        tvUbicacion = findViewById(R.id.tvUbicacion);
        tvFechaHora = findViewById(R.id.tvFechaHora);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnObtenerUbicacion = findViewById(R.id.btnObtenerUbicacion);
        btnGuardar = findViewById(R.id.btnGuardar);
        progressBar = findViewById(R.id.progressBar);
    }

    /**
     * 🎯 Configurar listeners
     */
    private void setupListeners() {
        btnTomarFoto.setOnClickListener(v -> abrirCamara());
        btnObtenerUbicacion.setOnClickListener(v -> obtenerUbicacion());
        btnGuardar.setOnClickListener(v -> guardarReporte());
    }

    /**
     * 👀 Observar datos del ViewModel
     */
    private void observeData() {
        viewModel.getCargando().observe(this, cargando -> {
            if (cargando) {
                progressBar.setVisibility(View.VISIBLE);
                btnGuardar.setEnabled(false);
            } else {
                progressBar.setVisibility(View.GONE);
                btnGuardar.setEnabled(true);
            }
        });

        viewModel.getMensajeExito().observe(this, mensaje -> {
            if (mensaje != null) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                viewModel.limpiarMensajes();
                finish(); // Volver a la pantalla anterior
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
     * 📷 Abrir cámara para tomar foto
     */
    private void abrirCamara() {
        if (!imageHelper.hasCameraPermission()) {
            imageHelper.requestCameraPermission(this);
            return;
        }

        Intent intent = imageHelper.openCamera(this);
        if (intent != null) {
            startActivityForResult(intent, ImageHelper.CAMERA_REQUEST_CODE);
        } else {
            Toast.makeText(this, getString(R.string.error_camara), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 📍 Obtener ubicación GPS
     */
    private void obtenerUbicacion() {
        if (!locationHelper.hasLocationPermission()) {
            locationHelper.requestLocationPermission(this);
            return;
        }

        Toast.makeText(this, getString(R.string.obteniendo_ubicacion),
                Toast.LENGTH_SHORT).show();

        locationHelper.getCurrentLocation(new LocationHelper.OnLocationResultListener() {
            @Override
            public void onLocationReceived(Location location) {
                latitud = location.getLatitude();
                longitud = location.getLongitude();
                ubicacionObtenida = true;

                tvUbicacion.setText(String.format(getString(R.string.ubicacion_obtenida),
                        latitud, longitud));

                Toast.makeText(AgregarReporteActivity.this,
                        "✅ Ubicación obtenida", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(AgregarReporteActivity.this, error,
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * 💾 Guardar el reporte
     */
    private void guardarReporte() {
        // Validaciones
        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String categoria = spinnerCategoria.getSelectedItem().toString();

        if (titulo.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_titulo_vacio),
                    Toast.LENGTH_SHORT).show();
            etTitulo.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_descripcion_vacia),
                    Toast.LENGTH_SHORT).show();
            etDescripcion.requestFocus();
            return;
        }

        if (!ubicacionObtenida) {
            Toast.makeText(this, getString(R.string.error_ubicacion),
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear o actualizar reporte
        String fechaActual = getCurrentDateTime();

        if (modoEdicion) {
            if (reporteParaEditar != null) {
                reporteParaEditar.setTitulo(titulo);
                reporteParaEditar.setDescripcion(descripcion);
                reporteParaEditar.setCategoria(categoria);
                reporteParaEditar.setLatitud(latitud);
                reporteParaEditar.setLongitud(longitud);
                reporteParaEditar.setFotoPath(fotoPath);
                reporteParaEditar.setFechaModificacion(fechaActual);

                viewModel.update(reporteParaEditar);
            }
        } else {
            // Crear nuevo reporte
            Reporte nuevoReporte = new Reporte(titulo, descripcion, categoria, latitud,
                    longitud, fotoPath, fechaActual);
            viewModel.insert(nuevoReporte);
        }
    }

    /**
     * 🖼️ Mostrar preview de la foto tomada
     */
    private void mostrarFotoPreview() {
        if (fotoPath != null && ImageHelper.photoExists(fotoPath)) {
            Bitmap bitmap = ImageHelper.loadBitmapFromPath(fotoPath, 800, 800);
            if (bitmap != null) {
                ivFotoPreview.setImageBitmap(bitmap);
                ivFotoPreview.setVisibility(View.VISIBLE);
                tvNoFoto.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 📅 Actualizar fecha y hora actual
     */
    private void actualizarFechaHora() {
        tvFechaHora.setText(getCurrentDateTime());
    }

    /**
     * 📅 Obtener fecha y hora actual formateada
     */
    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                Locale.getDefault());
        return sdf.format(new Date());
    }

    /**
     * Helper para seleccionar el item del spinner
     */
    private void setSpinnerSelection(String categoria) {
        ArrayAdapter<CharSequence> adapter = (ArrayAdapter<CharSequence>) spinnerCategoria.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(categoria);
            if (position >= 0) {
                spinnerCategoria.setSelection(position);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ImageHelper.CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            fotoPath = imageHelper.getCurrentPhotoPath();
            mostrarFotoPreview();
            Toast.makeText(this, "📷 Foto capturada", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == ImageHelper.CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirCamara();
            } else {
                Toast.makeText(this, getString(R.string.permiso_camara_requerido),
                        Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == LocationHelper.LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerUbicacion();
            } else {
                Toast.makeText(this, getString(R.string.permiso_ubicacion_requerido),
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}
