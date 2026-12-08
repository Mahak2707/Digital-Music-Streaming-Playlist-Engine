package musicengine;

public class FreeUser extends User {
    private static final int MAX_PLAYLISTS = 3;

    public FreeUser(String username, String email) {
        super(username, email);
    }

    public FreeUser(String username) {
        super(username);
    }

    @Override
    public void playTrack(Track track) {
        System.out.println("[AD] Upgrade to Premium for ad-free listening!");
        System.out.println("FreeUser " + getUsername() + " is streaming (standard quality): " + track.toString());
    }

    @Override
    public int getMaxPlaylists() {
        return MAX_PLAYLISTS;
    }

    @Override
    public String getAccountType(){
        return "Free";
    }

    @Override
    public void addPlaylist(Playlist playlist) {
        if (getPlaylists().size() >= MAX_PLAYLISTS) {
            System.out.println("Limit reached! Free users can only create up to " + MAX_PLAYLISTS + " playlists.");
        } else {
            super.addPlaylist(playlist);
            System.out.println("Playlist '" + playlist.getPlaylistName() + "' added to " + getUsername() + "'s Free account.");
        }
    }
}