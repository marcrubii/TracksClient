package edu.upc.dsa.tracksclient;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.upc.dsa.tracksclient.models.Track;

/**
 * Adapter del RecyclerView: crea una fila (item_track.xml) por cada canción.
 */
public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.ViewHolder> {

    /** Qué hacer cuando se toca una canción (lo decide MainActivity). */
    public interface OnTrackClickListener {
        void onTrackClick(Track track);
    }

    private final List<Track> tracks = new ArrayList<>();
    private final OnTrackClickListener listener;

    public TrackAdapter(OnTrackClickListener listener) {
        this.listener = listener;
    }

    public void setTracks(List<Track> newTracks) {
        tracks.clear();
        tracks.addAll(newTracks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_track, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Track track = tracks.get(position);
        holder.txtTitle.setText(track.getTitle());
        holder.txtSinger.setText(track.getSinger());
        holder.itemView.setOnClickListener(v -> listener.onTrackClick(track));
    }

    @Override
    public int getItemCount() {
        return tracks.size();
    }

    /** Guarda las vistas de una fila para no buscarlas cada vez. */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView txtTitle;
        final TextView txtSinger;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtSinger = itemView.findViewById(R.id.txtSinger);
        }
    }
}
