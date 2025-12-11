package com.example.reportedanos.view;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.reportedanos.R;
import com.example.reportedanos.model.Reporte;
import com.example.reportedanos.repository.ReporteRepository;

import org.osmdroid.bonuspack.clustering.RadiusMarkerClusterer;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.List;

public class MapaReportesActivity extends AppCompatActivity {

    private MapView mapView;
    private ReporteRepository reporteRepository;
    private RadiusMarkerClusterer markerClusterer; // El agrupador de marcadores

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa_reportes);

        // --- 1. Inicializar OSMDroid ---
        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid", MODE_PRIVATE));

        // --- 2. Referenciar y configurar el MapView ---
        mapView = findViewById(R.id.map_view);
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.getController().setZoom(14.0);
        mapView.setMultiTouchControls(true);

        // --- 3. Configurar el Agrupador (Clusterer) ---
        setupClusterer();

        // --- 4. Obtener y pintar los reportes ---
        reporteRepository = new ReporteRepository(getApplication());
        reporteRepository.getAllReportes().observe(this, this::pintarReportesEnMapa);

        // Centrar el mapa en una ubicación inicial
        reporteRepository.getAllReportes().observe(this, reportes -> {
            if (reportes != null && !reportes.isEmpty()) {
                Reporte primerReporte = reportes.get(0);
                GeoPoint centro = new GeoPoint(primerReporte.getLatitud(), primerReporte.getLongitud());
                mapView.getController().setCenter(centro);
            }
        });
    }

    /**
     * Inicializa y configura el RadiusMarkerClusterer.
     */
    private void setupClusterer() {
        markerClusterer = new RadiusMarkerClusterer(this);
        mapView.getOverlays().add(markerClusterer);

        // --- Configuración visual del cluster ---
        Drawable clusterIconD = ContextCompat.getDrawable(this, R.drawable.ic_cluster);
        Bitmap clusterIcon = drawableToBitmap(clusterIconD); // CONVERSIÓN SEGURA

        markerClusterer.setIcon(clusterIcon);
        markerClusterer.setRadius(100); // Radio en píxeles para agrupar
        markerClusterer.getTextPaint().setColor(Color.WHITE);
        markerClusterer.getTextPaint().setTextSize(30f); // Tamaño del texto (número de pines)
    }

    /**
     * Añade los reportes al agrupador para que se muestren en el mapa.
     * @param reportes Lista de reportes obtenidos de la base de datos.
     */
    private void pintarReportesEnMapa(List<Reporte> reportes) {
        if (markerClusterer == null || reportes == null) return;

        // Limpiar marcadores antiguos para evitar duplicados
        markerClusterer.getItems().clear();

        for (Reporte reporte : reportes) {
            if (reporte.getLatitud() != 0 && reporte.getLongitud() != 0) {
                GeoPoint punto = new GeoPoint(reporte.getLatitud(), reporte.getLongitud());
                Marker marcador = new Marker(mapView);
                marcador.setPosition(punto);
                marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

                marcador.setTitle(reporte.getTitulo());
                marcador.setSnippet("Categoría: " + reporte.getCategoria());

                Drawable icon = getIconoPorCategoria(reporte.getCategoria());
                marcador.setIcon(icon);

                // Añadir el marcador al AGRUPADOR, no directamente al mapa
                markerClusterer.add(marcador);
            }
        }
        // Actualizar el agrupador
        markerClusterer.invalidate();
        mapView.invalidate(); // Y también el mapa
    }

    /**
     * Devuelve un icono diferente según la categoría del reporte.
     * @param categoria La categoría del reporte.
     * @return Un Drawable para usar como icono del marcador.
     */
    private Drawable getIconoPorCategoria(String categoria) {
        int iconId = R.drawable.ic_pin_otros; // Icono por defecto
        if (categoria != null) {
            switch (categoria.toLowerCase()) {
                case "baches":
                    iconId = R.drawable.ic_pin_bache;
                    break;
                case "semáforos":
                    iconId = R.drawable.ic_pin_semaforo;
                    break;
                case "alumbrado":
                    iconId = R.drawable.ic_pin_alumbrado;
                    break;
                case "basura":
                    iconId = R.drawable.ic_pin_basura;
                    break;
                case "alcantarillas":
                    iconId = R.drawable.ic_pin_alcantarilla;
                    break;
            }
        }
        return ContextCompat.getDrawable(this, iconId);
    }
    
    /**
     * Convierte un Drawable a Bitmap. Esto es útil cuando el drawable no es un BitmapDrawable,
     * como los drawables definidos por XML (ShapeDrawable, GradientDrawable, etc.).
     * @param drawable El drawable a convertir.
     * @return Un objeto Bitmap.
     */
    private Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        int width = drawable.getIntrinsicWidth();
        width = width > 0 ? width : 96; // Usar un tamaño por defecto si no tiene intrínseco
        int height = drawable.getIntrinsicHeight();
        height = height > 0 ? height : 96;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);

        return bitmap;
    }

    // --- Ciclo de vida de la actividad para el mapa ---
    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
}
