package com.example.reportedanos.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.example.reportedanos.model.LogEvento;
import com.example.reportedanos.model.Reporte;

/**
 * 🗄️ Clase principal de la Base de Datos Room
 * Configuración central de la base de datos local
 */
@Database(entities = {Reporte.class, LogEvento.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    // Instancia única de la base de datos (Singleton)
    private static AppDatabase instance;

    // Nombre de la base de datos
    private static final String DATABASE_NAME = "reportes_database";

    // Migración de la versión 1 a la 2 para añadir la columna 'categoria'
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE reportes ADD COLUMN categoria TEXT DEFAULT 'General' NOT NULL");
        }
    };

    /**
     * 📋 Obtener el DAO de Reportes
     * @return Instancia del ReporteDao
     */
    public abstract ReporteDao reporteDao();

    /**
     * 📝 Obtener el DAO de Logs
     * @return Instancia del LogEventoDao
     */
    public abstract LogEventoDao logEventoDao();

    /**
     * 🔨 Obtener la instancia única de la base de datos (Singleton Pattern)
     * @param context Contexto de la aplicación
     * @return Instancia de AppDatabase
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .addMigrations(MIGRATION_1_2) // Añadir la migración para no perder datos
                    .build();
        }
        return instance;
    }

    /**
     * 🗑️ Destruir la instancia de la base de datos
     * Útil para pruebas o cuando se necesita reiniciar la BD
     */
    public static void destroyInstance() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }
}