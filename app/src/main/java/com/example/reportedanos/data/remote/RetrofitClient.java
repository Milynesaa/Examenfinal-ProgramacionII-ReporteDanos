package com.example.reportedanos.data.remote;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * 🌐 Cliente de Retrofit para comunicación con el servidor
 * Configuración centralizada de Retrofit (Singleton Pattern)
 */
public class RetrofitClient {

    // URL base del servidor (CAMBIAR POR LA URL PROPORCIONADA POR EL DOCENTE)
    // Ejemplos de URLs de prueba:
    // - https://jsonplaceholder.typicode.com/
    // - https://reqres.in/api/
    // - https://webhook.site/unique-id (para pruebas de envío)
    private static final String BASE_URL = "https://webhook.site/";

    private static Retrofit retrofit = null;
    private static ApiService apiService = null;

    /**
     * 🔨 Obtener la instancia de Retrofit
     * @return Instancia configurada de Retrofit
     */
    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            // Configurar el interceptor de logging para debug
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            // Configurar el cliente HTTP
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            // Crear la instancia de Retrofit
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    /**
     * 🌐 Obtener la instancia del servicio API
     * @return Instancia de ApiService
     */
    public static ApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofitInstance().create(ApiService.class);
        }
        return apiService;
    }

    /**
     * 🔄 Cambiar la URL base del servidor
     * Útil para cambiar entre ambientes (desarrollo, producción, pruebas)
     * @param newBaseUrl Nueva URL base
     */
    public static void changeBaseUrl(String newBaseUrl) {
        retrofit = null;
        apiService = null;

        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        retrofit = new Retrofit.Builder()
                .baseUrl(newBaseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }
}