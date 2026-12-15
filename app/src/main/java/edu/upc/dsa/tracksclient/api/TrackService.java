package edu.upc.dsa.tracksclient.api;

import java.util.List;

import edu.upc.dsa.tracksclient.models.Track;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/**
 * Rutas del servicio Tracks (ver http://localhost:8080/swagger/).
 * PUT y DELETE no devuelven cuerpo, por eso son Call<Void>.
 */
public interface TrackService {

    @GET("tracks")
    Call<List<Track>> getTracks();

    @POST("tracks")
    Call<Track> addTrack(@Body Track track);

    @PUT("tracks")
    Call<Void> updateTrack(@Body Track track);

    @DELETE("tracks/{id}")
    Call<Void> deleteTrack(@Path("id") String id);
}
