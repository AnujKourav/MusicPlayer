package com.musicplayer;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.Hibernate;

import java.util.*;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static AlbumDAO albumDAO = new AlbumDAO();
    private static SongDAO songDAO = new SongDAO();
    private static PlaylistDAO playlistDAO = new PlaylistDAO();

    public static void main(String[] args) {

        boolean quit = false;

        printMenu();

        while (!quit) {
            System.out.print("\nEnter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 0:
                    quit = true;
                    System.out.println("Exiting Music Player.");
                    break;

                case 1:
                    addAlbum();
                    break;

                case 2:
                    addSongToAlbum();
                    break;

                case 3:
                    createPlaylist();
                    break;

                case 4:
                    addSongToPlaylist();
                    break;

                case 5:
                    playPlaylist();
                    break;

                case 6:
                    listAlbums();
                    break;

                case 7:
                    listPlaylists();
                    break;

                case 8:
                    printMenu();
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }

        HibernateUtil.shutdown();
    }

    private static void printMenu() {
        System.out.println("Menu Options:");
        System.out.println("0 - Quit");
        System.out.println("1 - Add Album");
        System.out.println("2 - Add Song to Album");
        System.out.println("3 - Create Playlist");
        System.out.println("4 - Add Song to Playlist");
        System.out.println("5 - Play Playlist");
        System.out.println("6 - List Albums and Songs");
        System.out.println("7 - List Playlists");
        System.out.println("8 - Show Menu");
    }

    private static void addAlbum() {
        System.out.print("Enter album name: ");
        String name = scanner.nextLine();
        System.out.print("Enter artist name: ");
        String artist = scanner.nextLine();

        Album album = new Album();
        album.setName(name);
        album.setArtist(artist);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(album);
            tx.commit();
            System.out.println("Album added successfully.");
        }
    }

    private static void addSongToAlbum() {
        System.out.print("Enter album id to add song: ");
        int albumId = Integer.parseInt(scanner.nextLine());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Album album = session.find(Album.class, albumId);
            if (album == null) {
                System.out.println("Album not found!");
                return;
            }
            System.out.print("Enter song title: ");
            String title = scanner.nextLine();
            System.out.print("Enter song duration (minutes, e.g., 3.5): ");
            double duration = Double.parseDouble(scanner.nextLine());

            Song song = new Song();
            song.setTitle(title);
            song.setDuration(duration);
            song.setAlbum(album);

            Transaction tx = session.beginTransaction();

            // Initialize songs list if null
            Hibernate.initialize(album.getSongs());
            List<Song> songs = album.getSongs();
            if (songs == null) songs = new ArrayList<>();
            songs.add(song);
            album.setSongs(songs);

            session.merge(album);  // Save updates
            tx.commit();

            System.out.println("Song added to album successfully.");
        }
    }

    private static void createPlaylist() {
        System.out.print("Enter playlist name: ");
        String playlistName = scanner.nextLine();

        Playlist playlist = new Playlist();
        playlist.setName(playlistName);

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(playlist);
            tx.commit();
            System.out.println("Playlist created with name: " + playlistName);
        }
    }

    private static void addSongToPlaylist() {
        System.out.print("Enter playlist id to add song: ");
        int playlistId = Integer.parseInt(scanner.nextLine());
        System.out.print("Enter album id to pick song from: ");
        int albumId = Integer.parseInt(scanner.nextLine());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            Playlist playlist = session.find(Playlist.class, playlistId);
            Album album = session.find(Album.class, albumId);
            if (playlist == null) {
                System.out.println("Playlist not found!");
                return;
            }
            if (album == null) {
                System.out.println("Album not found!");
                return;
            }
            Hibernate.initialize(album.getSongs());
            List<Song> songs = album.getSongs();
            if (songs.isEmpty()) {
                System.out.println("No songs available in this album.");
                return;
            }
            System.out.println("Songs in album:");
            for (int i = 0; i < songs.size(); i++) {
                System.out.println((i + 1) + ". " + songs.get(i).getTitle());
            }
            System.out.print("Select song number to add to playlist: ");
            int songNum = Integer.parseInt(scanner.nextLine());
            if (songNum < 1 || songNum > songs.size()) {
                System.out.println("Invalid song number.");
                return;
            }
            Song songToAdd = songs.get(songNum - 1);

            Hibernate.initialize(playlist.getSongs());
            playlist.getSongs().add(songToAdd);

            session.merge(playlist);
            tx.commit();

            System.out.println("Song added to playlist.");
        }
    }

    private static void playPlaylist() {
        System.out.print("Enter playlist id to play: ");
        int playlistId = Integer.parseInt(scanner.nextLine());

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Playlist playlist = session.find(Playlist.class, playlistId);
            if (playlist == null) {
                System.out.println("Playlist not found!");
                return;
            }
            Hibernate.initialize(playlist.getSongs());
            LinkedList<Song> playList = new LinkedList<>(playlist.getSongs());
            if (playList.isEmpty()) {
                System.out.println("Playlist is empty.");
                return;
            }
            play(playList);
        }
    }

    private static void listAlbums() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Album> albums = session.createQuery("from Album", Album.class).getResultList();
            if (albums.isEmpty()) {
                System.out.println("No albums found.");
                return;
            }
            for (Album album : albums) {
                Hibernate.initialize(album.getSongs());
                System.out.println("Album ID: " + album.getId() + ", Name: " + album.getName() + ", Artist: " + album.getArtist());
                if (album.getSongs().isEmpty()) {
                    System.out.println("  No songs in this album.");
                } else {
                    for (Song song : album.getSongs()) {
                        System.out.println("  Song: " + song.getTitle() + " (" + song.getDuration() + " mins)");
                    }
                }
            }
        }
    }

    private static void listPlaylists() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<Playlist> playlists = session.createQuery("from Playlist", Playlist.class).getResultList();
            if (playlists.isEmpty()) {
                System.out.println("No playlists found.");
                return;
            }
            for (Playlist playlist : playlists) {
                Hibernate.initialize(playlist.getSongs());
                System.out.println("Playlist ID: " + playlist.getId() + ", Name: " + playlist.getName());
                if (playlist.getSongs().isEmpty()) {
                    System.out.println("  No songs in this playlist.");
                } else {
                    for (Song song : playlist.getSongs()) {
                        System.out.println("  Song: " + song.getTitle() + " (" + song.getDuration() + " mins)");
                    }
                }
            }
        }
    }

    private static void play(LinkedList<Song> playList) {
        Scanner sc = new Scanner(System.in);
        boolean quit = false;
        boolean forward = true;
        ListIterator<Song> listIterator = playList.listIterator();

        System.out.println("Now playing: " + listIterator.next());

        printPlayMenu();

        while (!quit) {
            System.out.print("Enter action: ");
            int action = sc.nextInt();
            sc.nextLine();

            switch (action) {
                case 0:
                    System.out.println("Playlist complete");
                    quit = true;
                    break;
                case 1:
                    if (!forward) {
                        if (listIterator.hasNext()) listIterator.next();
                        forward = true;
                    }
                    if (listIterator.hasNext()) {
                        System.out.println("Now playing " + listIterator.next());
                    } else {
                        System.out.println("End of playlist");
                        forward = false;
                    }
                    break;
                case 2:
                    if (forward) {
                        if (listIterator.hasPrevious()) listIterator.previous();
                        forward = false;
                    }
                    if (listIterator.hasPrevious()) {
                        System.out.println("Now playing " + listIterator.previous());
                    } else {
                        System.out.println("Start of playlist");
                        forward = true;
                    }
                    break;
                case 3:
                    if (forward) {
                        if (listIterator.hasPrevious()) {
                            System.out.println("Replaying: " + listIterator.previous());
                            forward = false;
                        }
                    } else {
                        if (listIterator.hasNext()) {
                            System.out.println("Replaying: " + listIterator.next());
                            forward = true;
                        }
                    }
                    break;
                case 4:
                    printList(playList);
                    break;
                case 5:
                    printPlayMenu();
                    break;
                case 6:
                    if (playList.size() > 0) {
                        listIterator.remove();
                        if (listIterator.hasNext()) {
                            System.out.println("Now playing " + listIterator.next());
                        } else if (listIterator.hasPrevious()) {
                            System.out.println("Now playing " + listIterator.previous());
                        }
                    }
                    break;
                default:
                    System.out.println("Invalid action");
            }
        }
    }

    private static void printPlayMenu() {
        System.out.println("Available actions:\n" +
                "0 - quit\n" +
                "1 - play next\n" +
                "2 - play previous\n" +
                "3 - replay current\n" +
                "4 - list songs\n" +
                "5 - print menu\n" +
                "6 - remove current song");
    }

    private static void printList(LinkedList<Song> playList) {
        System.out.println("Playlist songs:");
        for (Song song : playList) {
            System.out.println(song);
        }
    }
}
