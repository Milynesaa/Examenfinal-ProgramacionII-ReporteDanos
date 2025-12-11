package com.example.reportedanos.repository;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.reportedanos.data.local.AppDatabase;
import com.example.reportedanos.data.local.LogEventoDao;
import com.example.reportedanos.data.local.ReporteDao;
import com.example.reportedanos.data.remote.ApiService;
import com.example.reportedanos.data.remote.RetrofitClient;
import com.example.reportedanos.model.LogEvento;
import com.example.reportedanos.model.Reporte;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReporteRepository {

    private static final String TAG = "ReporteRepository";

    private ReporteDao reporteDao;
    private LogEventoDao logEventoDao;
    private ApiService apiService;
    private LiveData<List<Reporte>> todosLosReportes;
    private LiveData<List<LogEvento>> todosLosLogs;
    private ExecutorService executorService;

    public ReporteRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        reporteDao = database.reporteDao();
        logEventoDao = database.logEventoDao();
        apiService = RetrofitClient.getApiService();
        todosLosReportes = reporteDao.getAllReportes();
        todosLosLogs = logEventoDao.getAllLogs();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Reporte>> getAllReportes() {
        return todosLosReportes;
    }

    public LiveData<Reporte> getReporteById(int id) {
        return reporteDao.getReporteById(id);
    }

    public void insert(Reporte reporte, OnResultListener listener) {
        executorService.execute(() -> {
            try {
                long id = reporteDao.insert(reporte);
                reporte.setId((int) id);
                registrarLog(LogEvento.TIPO_CREACION, "Nuevo reporte creado: " + reporte.getTitulo(), (int) id);
                if (listener != null) listener.onSuccess("✅ Reporte guardado exitosamente");
            } catch (Exception e) {
                Log.e(TAG, "Error al insertar reporte", e);
                registrarLog(LogEvento.TIPO_ERROR, "Error al crear reporte: " + e.getMessage(), 0);
                if (listener != null) listener.onError("❌ Error al guardar reporte");
            }
        });
    }

    public void update(Reporte reporte, OnResultListener listener) {
        executorService.execute(() -> {
            try {
                reporte.setFechaModificacion(getCurrentDateTime());
                reporteDao.update(reporte);
                registrarLog(LogEvento.TIPO_MODIFICACION, "Reporte modificado: " + reporte.getTitulo(), reporte.getId());
                if (listener != null) listener.onSuccess("✅ Reporte actualizado exitosamente");
            } catch (Exception e) {
                Log.e(TAG, "Error al actualizar reporte", e);
                registrarLog(LogEvento.TIPO_ERROR, "Error al modificar reporte: " + e.getMessage(), reporte.getId());
                if (listener != null) listener.onError("❌ Error al actualizar reporte");
            }
        });
    }

    public void delete(Reporte reporte, OnResultListener listener) {
        executorService.execute(() -> {
            try {
                reporteDao.delete(reporte);
                registrarLog(LogEvento.TIPO_ELIMINACION, "Reporte eliminado: " + reporte.getTitulo(), reporte.getId());
                if (listener != null) listener.onSuccess("🗑️ Reporte eliminado");
            } catch (Exception e) {
                Log.e(TAG, "Error al eliminar reporte", e);
                registrarLog(LogEvento.TIPO_ERROR, "Error al eliminar reporte: " + e.getMessage(), reporte.getId());
                if (listener != null) listener.onError("❌ Error al eliminar reporte");
            }
        });
    }

    public void enviarReporteAlServidor(Reporte reporte, OnResultListener listener) {
        Call<Reporte> call = apiService.enviarReporte(reporte);
        call.enqueue(new Callback<Reporte>() {
            @Override
            public void onResponse(Call<Reporte> call, Response<Reporte> response) {
                if (response.isSuccessful()) {
                    executorService.execute(() -> {
                        reporteDao.marcarComoSincronizado(reporte.getId());
                        registrarLog(LogEvento.TIPO_SINCRONIZACION, "Reporte sincronizado exitosamente: " + reporte.getTitulo(), reporte.getId());
                    });
                    if (listener != null) listener.onSuccess("✅ Reporte enviado al servidor");
                    Log.d(TAG, "Reporte enviado exitosamente: " + reporte.getId());
                } else {
                    String error = "Error en la respuesta: " + response.code();
                    registrarLog(LogEvento.TIPO_ERROR, error, reporte.getId());
                    if (listener != null) listener.onError("❌ " + error);
                    Log.e(TAG, error);
                }
            }

            @Override
            public void onFailure(Call<Reporte> call, Throwable t) {
                String error = "Error de conexión: " + t.getMessage();
                registrarLog(LogEvento.TIPO_ERROR, error, reporte.getId());
                if (listener != null) listener.onError("❌ " + error);
                Log.e(TAG, error, t);
            }
        });
    }

    public void sincronizarTodosPendientes(OnResultListener listener) {
        executorService.execute(() -> {
            List<Reporte> pendientes = reporteDao.getReportesPendientes();
            if (pendientes.isEmpty()) {
                if (listener != null) listener.onSuccess("✅ No hay reportes pendientes");
                return;
            }
            int total = pendientes.size();
            int[] sincronizados = {0};
            int[] errores = {0};
            for (Reporte reporte : pendientes) {
                enviarReporteAlServidor(reporte, new OnResultListener() {
                    @Override
                    public void onSuccess(String message) {
                        sincronizados[0]++;
                        if (sincronizados[0] + errores[0] == total) {
                            notificarResultadoSincronizacion(sincronizados[0], errores[0], listener);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        errores[0]++;
                        if (sincronizados[0] + errores[0] == total) {
                            notificarResultadoSincronizacion(sincronizados[0], errores[0], listener);
                        }
                    }
                });
            }
        });
    }

    private void notificarResultadoSincronizacion(int exitosos, int fallidos, OnResultListener listener) {
        String mensaje = String.format("✅ %d sincronizados, ❌ %d fallidos", exitosos, fallidos);
        registrarLog(LogEvento.TIPO_SINCRONIZACION, mensaje, 0);
        if (listener != null) listener.onSuccess(mensaje);
    }

    public void registrarLog(String tipoEvento, String descripcion, int reporteId) {
        executorService.execute(() -> {
            try {
                LogEvento log = new LogEvento(tipoEvento, descripcion, getCurrentDateTime(), reporteId);
                logEventoDao.insert(log);
                Log.d(TAG, "Log registrado: " + log.toString());
            } catch (Exception e) {
                Log.e(TAG, "Error al registrar log", e);
            }
        });
    }

    public LiveData<List<LogEvento>> getAllLogs() {
        return todosLosLogs;
    }

    private String getCurrentDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    public interface OnResultListener {
        void onSuccess(String message);
        void onError(String error);
    }
}
