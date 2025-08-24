package com.musicplayer;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class SongDAO {

    // Save a new song
    public void saveSong(Song song) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(song);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Update an existing song
    public void updateSong(Song song) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(song);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Get song by ID
    public Song getSongById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Song.class, id);
        }
    }

    // Get all songs
    @SuppressWarnings("unchecked")
    public List<Song> getAllSongs() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Song> query = session.createQuery("from Song");
            return query.list();
        }
    }

    // Get all songs of a specific album by album ID
    @SuppressWarnings("unchecked")
    public List<Song> getSongsByAlbumId(int albumId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Song> query = session.createQuery("FROM Song s WHERE s.album.id = :albumId");
            query.setParameter("albumId", albumId);
            return query.list();
        }
    }

    // Delete song by ID
    public void deleteSongById(int id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Song song = session.find(Song.class, id);
            if(song != null) {
                session.remove(song);
            }
            transaction.commit();
        } catch (Exception e) {
            if(transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
}
