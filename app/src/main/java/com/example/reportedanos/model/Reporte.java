package com.example.reportedanos.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

/**
 * 🚧 Modelo de datos para un Reporte de Daño en Vía Pública
 * Esta clase representa tanto la entidad de Room como el objeto para Retrofit
 */
@Entity(tableName = "reportes")
public class Reporte {

    @PrimaryKey(autoGenerate = true)
    @SerializedName("id")
    private int id;

    @SerializedName("titulo")
    private String titulo;

    @SerializedName("descripcion")
    private String descripcion;
    
    @SerializedName("categoria")
    private String categoria; // Baches, Semáforos, Alumbrado, etc.

    @SerializedName("latitud")
    private double latitud;

    @SerializedName("longitud")
    private double longitud;

    @SerializedName("foto_path")
    private String fotoPath; // Ruta local de la foto

    @SerializedName("fecha_creacion")
    private String fechaCreacion;

    @SerializedName("fecha_modificacion")
    private String fechaModificacion;

    @SerializedName("sincronizado")
    private boolean sincronizado; // true si ya se envió al servidor

    // Constructor vacío
    public Reporte() {
        this.sincronizado = false;
        this.categoria = "General"; // Valor por defecto
    }

    // Constructor completo
    @Ignore
    public Reporte(String titulo, String descripcion, String categoria, double latitud, double longitud,
                   String fotoPath, String fechaCreacion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fotoPath = fotoPath;
        this.fechaCreacion = fechaCreacion;
        this.fechaModificacion = fechaCreacion;
        this.sincronizado = false;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    
    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(String fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    public boolean isSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(boolean sincronizado) {
        this.sincronizado = sincronizado;
    }

    @Override
    public String toString() {
        return "Reporte{" +
                "id=" + id +
                ", titulo='" + titulo + "'" +
                ", categoria='" + categoria + "'" +
                ", latitud=" + latitud +
                ", longitud=" + longitud +
                ", sincronizado=" + sincronizado +
                '}';
    }
}
