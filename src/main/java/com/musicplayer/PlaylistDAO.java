package com.musicplayer;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

public class PlaylistDAO {

    public void savePlaylist(Playlist playlist) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            session.persist(playlist);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public Playlist getPlaylistById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Playlist playlist = session.find(Playlist.class, id);
            // Initialize songs collection
            if (playlist != null) {
                playlist.getSongs().size();
            }
            return playlist;
        }
    }

    public List<Playlist> getAllPlaylists() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Playlist> playlists = session.createQuery("from Playlist", Playlist.class).list();
            // Initialize songs for each playlist
            playlists.forEach(p -> p.getSongs().size());
            return playlists;
        }
    }
}
