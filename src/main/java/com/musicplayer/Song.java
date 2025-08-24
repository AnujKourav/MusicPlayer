package com.musicplayer;

import jakarta.persistence.*;

@Entity
@Table(name = "songs")
public class Song {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;
    private double duration;

    @ManyToOne
    @JoinColumn(name = "album_id")
    private Album album;

    public Song() {}  // Default constructor required by Hibernate

    public Song(String title, double duration) {
        this.title = title;
        this.duration = duration;
    }

    // getters & setters for all fields

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }
    public Album getAlbum() { return album; }
    public void setAlbum(Album album) { this.album = album; }
    @Override
    public String toString() {
        return title + " (" + duration + " mins)";
    }

}
