package musicengine;

import java.util.Scanner;

public class MusicApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("=== EECS 1510 Music Engine ===");

        // 1. Ask for user details
        System.out.print("Enter your username: ");
        String username = input.nextLine();

        System.out.print("Choose account tier (free / premium): ");
        String tier = input.nextLine();

        User currentUser;
        if (tier.equalsIgnoreCase("premium")) {
            currentUser = new PremiumUser(username);
        } else {
            currentUser = new FreeUser(username);
        }

        // 2. Ask for playlist name
        System.out.print("Enter a name for your playlist: ");
        String playlistName = input.nextLine();
        Playlist myPlaylist = new Playlist(playlistName);
        currentUser.addPlaylist(myPlaylist);

        // 3. Ask user to add a song (Title and Artist only)
        System.out.print("Enter song title: ");
        String title = input.nextLine();

        System.out.print("Enter artist name: ");
        String artist = input.nextLine();

        Track customTrack = new Track(title, artist, 180);
        myPlaylist.addTrack(customTrack);
        myPlaylist.displayPlaylist();
        currentUser.playTrack(customTrack);

        input.close();
    }
}