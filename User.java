package musicengine;

import java.util.ArrayList;

public abstract class User {
    private String username;
    private String email;
    private ArrayList<Playlist> playlists;

    public User(String username, String email) {
        this.username = username;
        this.email = email;
        this.playlists = new ArrayList<Playlist>();
    }

    public User(String username) {
        this(username, "no-email@example.com");
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public ArrayList<Playlist> getPlaylists() {
        return playlists;
    }

    public void addPlaylist(Playlist playlist) {
        playlists.add(playlist);
    }

    // Abstract methods forced onto every subclass (Abstraction)
    public abstract void playTrack(Track track);
    public abstract int getMaxPlaylists();
    public abstract String getAccountType();
}