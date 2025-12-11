package com.example.reportedanos.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * 📝 Modelo de datos para el registro de eventos (Logs)
 * Almacena todos los eventos importantes del sistema con fecha y hora
 */
@Entity(tableName = "logs_eventos")
public class LogEvento {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String tipoEvento; // CREACION, MODIFICACION, SINCRONIZACION, ERROR
    private String descripcion;
    private String fechaHora;
    private int reporteId; // ID del reporte relacionado (0 si no aplica)

    // Tipos de eventos
    public static final String TIPO_CREACION = "CREACION";
    public static final String TIPO_MODIFICACION = "MODIFICACION";
    public static final String TIPO_ELIMINACION = "ELIMINACION";
    public static final String TIPO_SINCRONIZACION = "SINCRONIZACION";
    public static final String TIPO_ERROR = "ERROR";
    public static final String TIPO_FOTO = "FOTO";
    public static final String TIPO_GPS = "GPS";

    // Constructor vacío
    public LogEvento() {
    }

    // Constructor completo
    @Ignore
    public LogEvento(String tipoEvento, String descripcion, String fechaHora, int reporteId) {
        this.tipoEvento = tipoEvento;
        this.descripcion = descripcion;
        this.fechaHora = fechaHora;
        this.reporteId = reporteId;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public int getReporteId() {
        return reporteId;
    }

    public void setReporteId(int reporteId) {
        this.reporteId = reporteId;
    }

    // Método helper para obtener emoji según el tipo
    public String getEmoji() {
        switch (tipoEvento) {
            case TIPO_CREACION:
                return "➕";
            case TIPO_MODIFICACION:
                return "✏️";
            case TIPO_ELIMINACION:
                return "🗑️";
            case TIPO_SINCRONIZACION:
                return "🔄";
            case TIPO_ERROR:
                return "❌";
            case TIPO_FOTO:
                return "📷";
            case TIPO_GPS:
                return "📍";
            default:
                return "📝";
        }
    }

    @Override
    public String toString() {
        return getEmoji() + " " + tipoEvento + ": " + descripcion + " (" + fechaHora + ")";
    }
}