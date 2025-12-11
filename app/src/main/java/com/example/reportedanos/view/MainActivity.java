package com.example.reportedanos.view;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reportedanos.R;
import com.example.reportedanos.model.Reporte;
import com.example.reportedanos.view.adapter.ReporteAdapter;
import com.example.reportedanos.viewmodel.ReporteViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * 🏠 Activity principal - Lista de reportes
 * Muestra todos los reportes en un RecyclerView
 */
public class MainActivity extends AppCompatActivity implements ReporteAdapter.OnReporteClickListener {

    private ReporteViewModel viewModel;
    private ReporteAdapter adapter;

    // UI Components
    private RecyclerView recyclerView;
    private LinearLayout layoutNoReportes;
    private ProgressBar progressBar;
    private MaterialButton btnNuevoReporte;
    private MaterialButton btnSincronizar;
    private FloatingActionButton fabLogs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Inicializar ViewModel
        viewModel = new ViewModelProvider(this).get(ReporteViewModel.class);

        // Inicializar vistas
        initViews();

        // Configurar RecyclerView
        setupRecyclerView();

        // Observar datos
        observeData();

        // Configurar listeners
        setupListeners();
    }

    /**
     * 🎨 Inicializar vistas
     */
    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewReportes);
        layoutNoReportes = findViewById(R.id.layoutNoReportes);
        progressBar = findViewById(R.id.progressBar);
        btnNuevoReporte = findViewById(R.id.btnNuevoReporte);
        btnSincronizar = findViewById(R.id.btnSincronizar);
        fabLogs = findViewById(R.id.fabLogs);
    }

    /**
     * 🔧 Configurar RecyclerView
     */
    private void setupRecyclerView() {
        adapter = new ReporteAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
         recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);
    }

    /**
     * 👀 Observar datos del ViewModel
     */
    private void observeData() {
        // Observar lista de reportes
        viewModel.getAllReportes().observe(this, reportes -> {
            adapter.setReportes(reportes);

            // Mostrar mensaje si no hay reportes
            if (reportes == null || reportes.isEmpty()) {
                layoutNoReportes.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                layoutNoReportes.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });

        // Observar estado de carga
        viewModel.getCargando().observe(this, cargando -> {
            if (cargando) {
                progressBar.setVisibility(View.VISIBLE);
            } else {
                progressBar.setVisibility(View.GONE);
            }
        });

        // Observar mensajes de éxito
        viewModel.getMensajeExito().observe(this, mensaje -> {
            if (mensaje != null) {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
                viewModel.limpiarMensajes();
            }
        });

        // Observar mensajes de error
        viewModel.getMensajeError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                viewModel.limpiarMensajes();
            }
        });
    }

    /**
     * 🎯 Configurar listeners de los botones
     */
    private void setupListeners() {
        // Botón para crear nuevo reporte
        btnNuevoReporte.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarReporteActivity.class);
            startActivity(intent);
        });

        // Botón para sincronizar reportes
        btnSincronizar.setOnClickListener(v -> {
            mostrarDialogoSincronizacion();
        });

        // FAB para ver logs
        fabLogs.setOnClickListener(v -> {
            mostrarLogs();
        });
    }

    /**
     * 📋 Click en un reporte de la lista
     */
    @Override
    public void onReporteClick(Reporte reporte) {
        Intent intent = new Intent(MainActivity.this, DetalleReporteActivity.class);
        intent.putExtra("REPORTE_ID", reporte.getId());
        startActivity(intent);
    }

    /**
     * 🔄 Mostrar diálogo de confirmación para sincronizar
     */
    private void mostrarDialogoSincronizacion() {
        new AlertDialog.Builder(this)
                .setTitle("🔄 Sincronizar Reportes")
                .setMessage("¿Desea sincronizar todos los reportes pendientes con el servidor?")
                .setPositiveButton("Sí, sincronizar", (dialog, which) -> {
                    viewModel.sincronizarTodosPendientes();
                })
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_popup_sync)
                .show();
    }

    /**
     * 📝 Mostrar logs del sistema
     */
    private void mostrarLogs() {
        viewModel.getAllLogs().observe(this, logs -> {
            if (logs == null || logs.isEmpty()) {
                Toast.makeText(this, getString(R.string.log_no_eventos),
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear mensaje con los últimos 10 logs
            StringBuilder mensaje = new StringBuilder();
            int limite = Math.min(logs.size(), 10);

            for (int i = 0; i < limite; i++) {
                mensaje.append(logs.get(i).toString()).append("\n\n");
            }

            // Mostrar diálogo con los logs
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.log_title))
                    .setMessage(mensaje.toString())
                    .setPositiveButton("Cerrar", null)
                    .setIcon(android.R.drawable.ic_menu_info_details)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Los datos se actualizan automáticamente gracias a LiveData
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);

        // Lógica para cambiar el icono del tema dinámicamente
        MenuItem switchThemeItem = menu.findItem(R.id.action_switch_theme);
        int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            switchThemeItem.setIcon(R.drawable.ic_sun);
        } else {
            switchThemeItem.setIcon(R.drawable.ic_moon);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_view_map) {
            Intent intent = new Intent(this, MapaReportesActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_switch_theme) {
            // Obtener el modo actual
            int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            // Cambiar al modo opuesto
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            // No recrear la actividad para evitar crashes.
            // El sistema aplicará el tema en la siguiente creación de la actividad.
            Toast.makeText(this, "El tema se cambiará al reiniciar la app.", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
