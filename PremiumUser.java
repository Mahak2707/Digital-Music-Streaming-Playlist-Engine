package musicengine;

public class PremiumUser extends User {

    public PremiumUser(String username, String email) {
        super(username, email);
    }

    public PremiumUser(String username) {
        super(username);
    }

    @Override
    public void playTrack(Track track) {
        System.out.println("PremiumUser " + getUsername() + " is streaming (Lossless Hi-Fi, Ad-Free): " + track.toString());
    }

    @Override
    public int getMaxPlaylists() {
        return Integer.MAX_VALUE; // Unlimited playlists
    }

    @Override
    public String getAccountType(){
        return "Premiums";
    }

    @Override
    public void addPlaylist(Playlist playlist) {
        super.addPlaylist(playlist);
        System.out.println("Playlist '" + playlist.getPlaylistName() + "' added to " + getUsername() + "'s Premium account (Unlimited).");
    }

    // Exclusive feature for PremiumUser
    public void downloadTrack(Track track) {
        System.out.println("Downloaded '" + track.getTitle() + "' for offline listening.");
    }
}