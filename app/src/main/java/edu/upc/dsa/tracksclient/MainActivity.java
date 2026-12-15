package edu.upc.dsa.tracksclient;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.upc.dsa.tracksclient.api.ApiClient;
import edu.upc.dsa.tracksclient.models.Track;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla principal: lista de canciones del servicio (RecyclerView).
 * - Botón "Añadir canción" -> TrackActivity vacía (crear).
 * - Tocar una canción -> TrackActivity con sus datos (editar / eliminar).
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private RecyclerView recyclerTracks;
    private LinearLayout layoutLoading;
    private LinearLayout layoutError;
    private TextView txtError;
    private TextView txtEmpty;
    private TrackAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerTracks = findViewById(R.id.recyclerTracks);
        layoutLoading = findViewById(R.id.layoutLoading);
        layoutError = findViewById(R.id.layoutError);
        txtError = findViewById(R.id.txtError);
        txtEmpty = findViewById(R.id.txtEmpty);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnRetry = findViewById(R.id.btnRetry);

        adapter = new TrackAdapter(this::openTrack);
        recyclerTracks.setLayoutManager(new LinearLayoutManager(this));
        recyclerTracks.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        recyclerTracks.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> openTrack(null));
        btnRetry.setOnClickListener(v -> loadTracks());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Se recarga al volver de TrackActivity para ver los cambios
        loadTracks();
    }

    /** Abre la pantalla de detalle: track == null significa "nueva canción". */
    private void openTrack(Track track) {
        Intent intent = new Intent(this, TrackActivity.class);
        if (track != null) {
            intent.putExtra(TrackActivity.EXTRA_TRACK, track);
        }
        startActivity(intent);
    }

    private void loadTracks() {
        showLoading();
        ApiClient.getTrackService().getTracks().enqueue(new Callback<List<Track>>() {
            @Override
            public void onResponse(@NonNull Call<List<Track>> call, @NonNull Response<List<Track>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "Canciones recibidas: " + response.body().size());
                    showTracks(response.body());
                } else {
                    Log.e(TAG, "Error del servidor: " + response.code());
                    showError(getString(R.string.error_server, response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Track>> call, @NonNull Throwable t) {
                Log.e(TAG, "Fallo de conexión", t);
                showError(getString(R.string.error_connection));
            }
        });
    }

    private void showLoading() {
        layoutLoading.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        txtEmpty.setVisibility(View.GONE);
        recyclerTracks.setVisibility(View.GONE);
    }

    private void showTracks(List<Track> tracks) {
        layoutLoading.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        adapter.setTracks(tracks);
        recyclerTracks.setVisibility(View.VISIBLE);
        txtEmpty.setVisibility(tracks.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showError(String message) {
        layoutLoading.setVisibility(View.GONE);
        recyclerTracks.setVisibility(View.GONE);
        txtEmpty.setVisibility(View.GONE);
        txtError.setText(message);
        layoutError.setVisibility(View.VISIBLE);
    }
}
