package com.example.reportedanos.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.reportedanos.model.Reporte;

import java.util.List;

/**
 * 🗄️ DAO (Data Access Object) para la tabla de Reportes
 * Define todas las operaciones de base de datos para los reportes
 */
@Dao
public interface ReporteDao {

    /**
     * ➕ Insertar un nuevo reporte
     * @param reporte El reporte a insertar
     * @return El ID del reporte insertado
     */
    @Insert
    long insert(Reporte reporte);

    /**
     * ✏️ Actualizar un reporte existente
     * @param reporte El reporte con los datos actualizados
     */
    @Update
    void update(Reporte reporte);

    /**
     * 🗑️ Eliminar un reporte
     * @param reporte El reporte a eliminar
     */
    @Delete
    void delete(Reporte reporte);

    /**
     * 🗑️ Eliminar todos los reportes
     */
    @Query("DELETE FROM reportes")
    void deleteAll();

    /**
     * 📋 Obtener todos los reportes ordenados por fecha de creación (más reciente primero)
     * @return LiveData con la lista de todos los reportes
     */
    @Query("SELECT * FROM reportes ORDER BY fechaCreacion DESC")
    LiveData<List<Reporte>> getAllReportes();

    /**
     * 🔍 Obtener un reporte por su ID
     * @param id El ID del reporte
     * @return LiveData con el reporte encontrado
     */
    @Query("SELECT * FROM reportes WHERE id = :id")
    LiveData<Reporte> getReporteById(int id);

    /**
     * ⏳ Obtener todos los reportes pendientes de sincronización
     * @return Lista de reportes no sincronizados
     */
    @Query("SELECT * FROM reportes WHERE sincronizado = 0 ORDER BY fechaCreacion DESC")
    List<Reporte> getReportesPendientes();

    /**
     * ✅ Obtener todos los reportes ya sincronizados
     * @return LiveData con la lista de reportes sincronizados
     */
    @Query("SELECT * FROM reportes WHERE sincronizado = 1 ORDER BY fechaCreacion DESC")
    LiveData<List<Reporte>> getReportesSincronizados();

    /**
     * 🔢 Obtener el número total de reportes
     * @return Cantidad de reportes en la base de datos
     */
    @Query("SELECT COUNT(*) FROM reportes")
    LiveData<Integer> getConteoReportes();

    /**
     * 🔢 Obtener el número de reportes pendientes de sincronización
     * @return Cantidad de reportes no sincronizados
     */
    @Query("SELECT COUNT(*) FROM reportes WHERE sincronizado = 0")
    LiveData<Integer> getConteoPendientes();

    /**
     * ✅ Marcar un reporte como sincronizado
     * @param id El ID del reporte
     */
    @Query("UPDATE reportes SET sincronizado = 1 WHERE id = :id")
    void marcarComoSincronizado(int id);

    /**
     * 🔍 Buscar reportes por título
     * @param query El texto a buscar en el título
     * @return LiveData con la lista de reportes que coinciden
     */
    @Query("SELECT * FROM reportes WHERE titulo LIKE '%' || :query || '%' ORDER BY fechaCreacion DESC")
    LiveData<List<Reporte>> buscarPorTitulo(String query);
}