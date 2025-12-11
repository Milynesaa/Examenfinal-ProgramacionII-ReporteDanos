package com.example.reportedanos.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

/**
 * 📍 Helper class para obtener la ubicación GPS del dispositivo
 * Maneja permisos y obtención de coordenadas
 */
public class LocationHelper {

    private static final String TAG = "LocationHelper";
    public static final int LOCATION_PERMISSION_REQUEST_CODE = 100;

    private Context context;
    private FusedLocationProviderClient fusedLocationClient;

    /**
     * Constructor
     * @param context Contexto de la aplicación
     */
    public LocationHelper(Context context) {
        this.context = context;
        this.fusedLocationClient = LocationServices.getFusedLocationProviderClient(context);
    }

    /**
     * ✅ Verificar si los permisos de ubicación están otorgados
     * @return true si los permisos están otorgados
     */
    public boolean hasLocationPermission() {
        return ActivityCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * 📝 Solicitar permisos de ubicación
     * @param activity Activity desde donde se solicita
     */
    public void requestLocationPermission(Activity activity) {
        ActivityCompat.requestPermissions(activity,
                new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                },
                LOCATION_PERMISSION_REQUEST_CODE);
    }

    /**
     * ✅ Verificar si el GPS está activado
     * @return true si el GPS está activado
     */
    public boolean isGpsEnabled() {
        LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return locationManager != null && locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    /**
     * 📍 Obtener la ubicación actual del dispositivo
     * @param listener Callback con el resultado
     */
    public void getCurrentLocation(OnLocationResultListener listener) {
        if (!hasLocationPermission()) {
            listener.onError("⚠️ No se tienen permisos de ubicación");
            Log.e(TAG, "Permisos de ubicación no otorgados");
            return;
        }

        if (!isGpsEnabled()) {
            listener.onError("⚠️ GPS desactivado. Por favor actívelo");
            Log.e(TAG, "GPS desactivado");
            return;
        }

        try {
            // Obtener la última ubicación conocida (más rápido)
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            listener.onLocationReceived(location);
                            Log.d(TAG, "Ubicación obtenida: " + location.getLatitude() +
                                    ", " + location.getLongitude());
                        } else {
                            // Si no hay última ubicación, obtener ubicación actual
                            getCurrentLocationFresh(listener);
                        }
                    })
                    .addOnFailureListener(e -> {
                        listener.onError("❌ Error al obtener ubicación: " + e.getMessage());
                        Log.e(TAG, "Error al obtener ubicación", e);
                    });

        } catch (SecurityException e) {
            listener.onError("❌ Error de permisos: " + e.getMessage());
            Log.e(TAG, "Error de seguridad", e);
        }
    }

    /**
     * 📍 Obtener ubicación actual fresca (nueva solicitud)
     * @param listener Callback con el resultado
     */
    private void getCurrentLocationFresh(OnLocationResultListener listener) {
        try {
            CancellationTokenSource cancellationTokenSource = new CancellationTokenSource();

            fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.getToken()
            ).addOnSuccessListener(location -> {
                if (location != null) {
                    listener.onLocationReceived(location);
                    Log.d(TAG, "Ubicación fresca obtenida: " + location.getLatitude() +
                            ", " + location.getLongitude());
                } else {
                    listener.onError("❌ No se pudo obtener la ubicación");
                    Log.e(TAG, "Ubicación nula recibida");
                }
            }).addOnFailureListener(e -> {
                listener.onError("❌ Error al obtener ubicación: " + e.getMessage());
                Log.e(TAG, "Error al obtener ubicación fresca", e);
            });

        } catch (SecurityException e) {
            listener.onError("❌ Error de permisos: " + e.getMessage());
            Log.e(TAG, "Error de seguridad en ubicación fresca", e);
        }
    }

    /**
     * 📏 Calcular distancia entre dos puntos GPS (en metros)
     * @param lat1 Latitud del punto 1
     * @param lon1 Longitud del punto 1
     * @param lat2 Latitud del punto 2
     * @param lon2 Longitud del punto 2
     * @return Distancia en metros
     */
    public static float calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        Location loc1 = new Location("");
        loc1.setLatitude(lat1);
        loc1.setLongitude(lon1);

        Location loc2 = new Location("");
        loc2.setLatitude(lat2);
        loc2.setLongitude(lon2);

        return loc1.distanceTo(loc2);
    }

    /**
     * 🗺️ Formatear coordenadas para mostrar
     * @param latitud Latitud
     * @param longitud Longitud
     * @return String formateado
     */
    public static String formatearCoordenadas(double latitud, double longitud) {
        return String.format("%.6f, %.6f", latitud, longitud);
    }

    /**
     * 🌐 Obtener URL de Google Maps con las coordenadas
     * @param latitud Latitud
     * @param longitud Longitud
     * @return URL de Google Maps
     */
    public static String getGoogleMapsUrl(double latitud, double longitud) {
        return "https://www.google.com/maps?q=" + latitud + "," + longitud;
    }

    /**
     * Interface para callbacks de ubicación
     */
    public interface OnLocationResultListener {
        void onLocationReceived(Location location);
        void onError(String error);
    }
}