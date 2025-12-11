package com.example.reportedanos.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.reportedanos.model.LogEvento;

import java.util.List;

/**
 * 📝 DAO (Data Access Object) para la tabla de Logs de Eventos
 * Permite registrar y consultar todos los eventos del sistema
 */
@Dao
public interface LogEventoDao {

    /**
     * ➕ Insertar un nuevo evento en el log
     * @param logEvento El evento a registrar
     * @return El ID del log insertado
     */
    @Insert
    long insert(LogEvento logEvento);

    /**
     * 📋 Obtener todos los logs ordenados por fecha (más reciente primero)
     * @return LiveData con la lista de todos los logs
     */
    @Query("SELECT * FROM logs_eventos ORDER BY fechaHora DESC")
    LiveData<List<LogEvento>> getAllLogs();

    /**
     * 🔍 Obtener logs de un reporte específico
     * @param reporteId El ID del reporte
     * @return LiveData con la lista de logs relacionados
     */
    @Query("SELECT * FROM logs_eventos WHERE reporteId = :reporteId ORDER BY fechaHora DESC")
    LiveData<List<LogEvento>> getLogsByReporte(int reporteId);

    /**
     * 🔍 Obtener logs por tipo de evento
     * @param tipoEvento El tipo de evento (CREACION, MODIFICACION, etc.)
     * @return LiveData con la lista de logs del tipo especificado
     */
    @Query("SELECT * FROM logs_eventos WHERE tipoEvento = :tipoEvento ORDER BY fechaHora DESC")
    LiveData<List<LogEvento>> getLogsByTipo(String tipoEvento);

    /**
     * 🔢 Obtener el número total de logs
     * @return Cantidad de logs registrados
     */
    @Query("SELECT COUNT(*) FROM logs_eventos")
    LiveData<Integer> getConteoLogs();

    /**
     * 🗑️ Eliminar todos los logs
     */
    @Query("DELETE FROM logs_eventos")
    void deleteAll();

    /**
     * 🗑️ Eliminar logs antiguos (más de 30 días)
     * Útil para mantener la base de datos limpia
     */
    @Query("DELETE FROM logs_eventos WHERE fechaHora < datetime('now', '-30 days')")
    void deleteLogsAntiguos();

    /**
     * 📋 Obtener los últimos N logs
     * @param limit Número de logs a obtener
     * @return Lista con los logs más recientes
     */
    @Query("SELECT * FROM logs_eventos ORDER BY fechaHora DESC LIMIT :limit")
    List<LogEvento> getUltimosLogs(int limit);
}