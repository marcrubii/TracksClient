package edu.upc.dsa.tracksclient;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import edu.upc.dsa.tracksclient.api.ApiClient;
import edu.upc.dsa.tracksclient.models.Track;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Detalle de una canción.
 * - Sin canción en el Intent: crear una nueva (POST /tracks).
 * - Con canción: editar sus campos (PUT /tracks) o eliminarla (DELETE /tracks/{id}).
 */
public class TrackActivity extends AppCompatActivity {

    public static final String EXTRA_TRACK = "track";
    private static final String TAG = "TrackActivity";

    private Track track; // null = canción nueva
    private EditText editTitle;
    private EditText editSinger;
    private Button btnSave;
    private Button btnDelete;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track);

        TextView txtId = findViewById(R.id.txtId);
        editTitle = findViewById(R.id.editTitle);
        editSinger = findViewById(R.id.editSinger);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        progress = findViewById(R.id.progress);

        track = (Track) getIntent().getSerializableExtra(EXTRA_TRACK);

        if (track == null) {
            setTitle(R.string.new_track);
            btnDelete.setVisibility(View.GONE);
        } else {
            setTitle(R.string.edit_track);
            txtId.setText("ID: " + track.getId());
            editTitle.setText(track.getTitle());
            editSinger.setText(track.getSinger());
        }

        btnSave.setOnClickListener(v -> save());
        btnDelete.setOnClickListener(v -> delete());
    }

    private void save() {
        String title = editTitle.getText().toString().trim();
        String singer = editSinger.getText().toString().trim();
        if (title.isEmpty() || singer.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        if (track == null) {
            // Crear
            ApiClient.getTrackService().addTrack(new Track(title, singer)).enqueue(new Callback<Track>() {
                @Override
                public void onResponse(@NonNull Call<Track> call, @NonNull Response<Track> response) {
                    handleResponse(response, R.string.track_saved);
                }

                @Override
                public void onFailure(@NonNull Call<Track> call, @NonNull Throwable t) {
                    handleFailure(t);
                }
            });
        } else {
            // Editar
            track.setTitle(title);
            track.setSinger(singer);
            ApiClient.getTrackService().updateTrack(track).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                    handleResponse(response, R.string.track_saved);
                }

                @Override
                public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                    handleFailure(t);
                }
            });
        }
    }

    private void delete() {
        setLoading(true);
        ApiClient.getTrackService().deleteTrack(track.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                handleResponse(response, R.string.track_deleted);
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                handleFailure(t);
            }
        });
    }

    /** Si ha ido bien, avisa y vuelve a la lista (que se recarga en onResume). */
    private void handleResponse(Response<?> response, int okMessage) {
        setLoading(false);
        if (response.isSuccessful()) {
            Log.i(TAG, "Operación correcta: " + response.code());
            Toast.makeText(this, okMessage, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Log.e(TAG, "Error del servidor: " + response.code());
            Toast.makeText(this, getString(R.string.error_server, response.code()), Toast.LENGTH_LONG).show();
        }
    }

    private void handleFailure(Throwable t) {
        setLoading(false);
        Log.e(TAG, "Fallo de conexión", t);
        Toast.makeText(this, R.string.error_connection, Toast.LENGTH_LONG).show();
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
        btnDelete.setEnabled(!loading);
    }
}
