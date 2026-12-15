package edu.upc.dsa.tracksclient.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Crea una única instancia de Retrofit (Singleton).
 * 10.0.2.2 es la IP con la que el emulador ve el localhost del ordenador.
 */
public class ApiClient {

    public static final String BASE_URL = "http://10.0.2.2:8080/dsaApp/";

    private static TrackService service;

    private ApiClient() {
    }

    public static TrackService getTrackService() {
        if (service == null) {
            // Interceptor de OkHttp: muestra en el Logcat cada petición y respuesta
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            service = retrofit.create(TrackService.class);
        }
        return service;
    }
}
