package com.example.reportedanos.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.reportedanos.model.LogEvento;
import com.example.reportedanos.model.Reporte;
import com.example.reportedanos.repository.ReporteRepository;

import java.util.List;

/**
 * 🎯 ViewModel para gestionar la lógica de negocio y datos de la UI
 * Implementa el patrón MVVM (Model-View-ViewModel)
 * Sobrevive a cambios de configuración (rotaciones de pantalla)
 */
public class ReporteViewModel extends AndroidViewModel {

    private ReporteRepository repository;
    private LiveData<List<Reporte>> todosLosReportes;
    private LiveData<List<LogEvento>> todosLosLogs;

    // LiveData para mensajes de resultado
    private MutableLiveData<String> mensajeExito = new MutableLiveData<>();
    private MutableLiveData<String> mensajeError = new MutableLiveData<>();

    // LiveData para estado de carga
    private MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);

    /**
     * Constructor del ViewModel
     * @param application Contexto de la aplicación
     */
    public ReporteViewModel(@NonNull Application application) {
        super(application);
        repository = new ReporteRepository(application);
        todosLosReportes = repository.getAllReportes();
        todosLosLogs = repository.getAllLogs();
    }

    // ==================== OPERACIONES CON REPORTES ====================

    /**
     * 📋 Obtener todos los reportes
     * @return LiveData con la lista de reportes
     */
    public LiveData<List<Reporte>> getAllReportes() {
        return todosLosReportes;
    }

    /**
     * 🔍 Obtener un reporte por ID
     * @param id ID del reporte
     * @return LiveData con el reporte
     */
    public LiveData<Reporte> getReporteById(int id) {
        return repository.getReporteById(id);
    }

    /**
     * ➕ Insertar un nuevo reporte
     * @param reporte El reporte a insertar
     */
    public void insert(Reporte reporte) {
        cargando.setValue(true);
        repository.insert(reporte, new ReporteRepository.OnResultListener() {
            @Override
            public void onSuccess(String message) {
                cargando.postValue(false);
                mensajeExito.postValue(message);
            }

            @Override
            public void onError(String error) {
                cargando.postValue(false);
                mensajeError.postValue(error);
            }
        });
    }

    /**
     * ✏️ Actualizar un reporte existente
     * @param reporte El reporte a actualizar
     */
    public void update(Reporte reporte) {
        cargando.setValue(true);
        repository.update(reporte, new ReporteRepository.OnResultListener() {
            @Override
            public void onSuccess(String message) {
                cargando.postValue(false);
                mensajeExito.postValue(message);
            }

            @Override
            public void onError(String error) {
                cargando.postValue(false);
                mensajeError.postValue(error);
            }
        });
    }

    /**
     * 🗑️ Eliminar un reporte
     * @param reporte El reporte a eliminar
     */
    public void delete(Reporte reporte) {
        cargando.setValue(true);
        repository.delete(reporte, new ReporteRepository.OnResultListener() {
            @Override
            public void onSuccess(String message) {
                cargando.postValue(false);
                mensajeExito.postValue(message);
            }

            @Override
            public void onError(String error) {
                cargando.postValue(false);
                mensajeError.postValue(error);
            }
        });
    }

    // ==================== OPERACIONES DE SINCRONIZACIÓN ====================

    /**
     * 📤 Enviar un reporte al servidor
     * @param reporte El reporte a enviar
     */
    public void enviarAlServidor(Reporte reporte) {
        cargando.setValue(true);
        repository.enviarReporteAlServidor(reporte, new ReporteRepository.OnResultListener() {
            @Override
            public void onSuccess(String message) {
                cargando.postValue(false);
                mensajeExito.postValue(message);
            }

            @Override
            public void onError(String error) {
                cargando.postValue(false);
                mensajeError.postValue(error);
            }
        });
    }

    /**
     * 🔄 Sincronizar todos los reportes pendientes
     */
    public void sincronizarTodosPendientes() {
        cargando.setValue(true);
        repository.sincronizarTodosPendientes(new ReporteRepository.OnResultListener() {
            @Override
            public void onSuccess(String message) {
                cargando.postValue(false);
                mensajeExito.postValue(message);
            }

            @Override
            public void onError(String error) {
                cargando.postValue(false);
                mensajeError.postValue(error);
            }
        });
    }

    // ==================== OPERACIONES DE LOGS ====================

    /**
     * 📋 Obtener todos los logs
     * @return LiveData con la lista de logs
     */
    public LiveData<List<LogEvento>> getAllLogs() {
        return todosLosLogs;
    }

    /**
     * 📝 Registrar un evento en el log
     * @param tipoEvento Tipo de evento
     * @param descripcion Descripción del evento
     * @param reporteId ID del reporte relacionado
     */
    public void registrarLog(String tipoEvento, String descripcion, int reporteId) {
        repository.registrarLog(tipoEvento, descripcion, reporteId);
    }

    // ==================== GETTERS PARA LIVEDATA ====================

    /**
     * ✅ Obtener LiveData de mensajes de éxito
     */
    public LiveData<String> getMensajeExito() {
        return mensajeExito;
    }

    /**
     * ❌ Obtener LiveData de mensajes de error
     */
    public LiveData<String> getMensajeError() {
        return mensajeError;
    }

    /**
     * ⏳ Obtener LiveData del estado de carga
     */
    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    /**
     * 🔄 Limpiar mensajes
     * Útil después de mostrar un mensaje al usuario
     */
    public void limpiarMensajes() {
        mensajeExito.setValue(null);
        mensajeError.setValue(null);
    }
}