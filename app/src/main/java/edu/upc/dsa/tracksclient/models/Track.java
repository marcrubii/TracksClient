package edu.upc.dsa.tracksclient.models;

import java.io.Serializable;

/**
 * Canción del servicio Tracks. Los nombres de los atributos coinciden con el JSON
 * del backend (id, title, singer) para que Gson los convierta solo.
 * Serializable para poder pasarla a TrackActivity dentro de un Intent.
 */
public class Track implements Serializable {

    private String id;
    private String title;
    private String singer;

    public Track() {
    }

    public Track(String title, String singer) {
        this.title = title;
        this.singer = singer;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSinger() {
        return singer;
    }

    public void setSinger(String singer) {
        this.singer = singer;
    }

    @Override
    public String toString() {
        return "Track [id=" + id + ", title=" + title + ", singer=" + singer + "]";
    }
}
