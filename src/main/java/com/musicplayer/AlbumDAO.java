package com.musicplayer;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class AlbumDAO {

    // Save a new album
    public void saveAlbum(Album album) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(album);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Update an existing album
    public void updateAlbum(Album album) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.merge(album);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }

    // Get album by ID
    public Album getAlbumById(int id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Album.class, id);
        }
    }

    // Get all albums
//    @SuppressWarnings("unchecked")
    @SuppressWarnings("unchecked")
    public List<Album> getAllAlbums() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Album> albums = session.createQuery("from Album").list();
            for (Album album : albums) {
                album.getSongs().size();  // Initialize songs collection
            }
            return albums;
        }
    }


    // Delete album by ID
    public void deleteAlbumById(int id) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Album album = session.find(Album.class, id);
            if(album != null) {
                session.remove(album);
            }
            transaction.commit();
        } catch (Exception e) {
            if(transaction != null) transaction.rollback();
            e.printStackTrace();
        }
    }
}
