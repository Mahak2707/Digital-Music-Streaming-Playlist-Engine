package musicengine;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;

public class MusicAppFX {

    private User currentUser = new FreeUser("");
    private Playlist currentPlaylist = null;
    private DefaultComboBoxModel<String> playlistComboModel = new DefaultComboBoxModel<>();
    private JComboBox<String> playlistDropdown = new JComboBox<>(playlistComboModel);
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> trackListView = new JList<>(listModel);
    private JLabel statusLabel = new JLabel("Ready. Enter a username and create a playlist to begin.");

    public MusicAppFX() {
        JFrame frame = new JFrame("EECS 1510 Music Engine");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(680, 500);
        frame.setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL: USER, PLAYLIST CREATOR, & ADD SONG ---
        JPanel topPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        // Row 1: User Selection
        JPanel userBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField userField = new JTextField(10);
        JComboBox<String> accountBox = new JComboBox<>(new String[]{"Free User", "Premium User"});
        JButton setUserBtn = new JButton("Set User");

        setUserBtn.addActionListener(e -> {
            String name = userField.getText().trim();
            if (name.isEmpty()) {
                statusLabel.setText("Please enter a username first.");
                return;
            }
            if (accountBox.getSelectedItem().equals("Premium User")) {
                currentUser = new PremiumUser(name);
            } else {
                currentUser = new FreeUser(name);
            }
            if (currentPlaylist != null) {
                currentUser.addPlaylist(currentPlaylist);
            }
            statusLabel.setText("Logged in as " + currentUser.getUsername() + " (" + currentUser.getAccountType() + ")");
        });

        userBar.add(new JLabel("User:"));
        userBar.add(userField);
        userBar.add(accountBox);
        userBar.add(setUserBtn);

        // Row 2: Create & Switch Playlists
        JPanel playlistBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField newPlaylistField = new JTextField(12);
        JButton createPlaylistBtn = new JButton("Create Playlist");

        createPlaylistBtn.addActionListener(e -> {
            String plName = newPlaylistField.getText().trim();
            if (plName.isEmpty()) {
                statusLabel.setText("Enter a name for the new playlist.");
                return;
            }
            if (currentUser.getPlaylists().size() >= currentUser.getMaxPlaylists()) {
                statusLabel.setText("Limit reached! Free users can only create up to " + currentUser.getMaxPlaylists() + " playlists.");
                return;
            }
            Playlist newPl = new Playlist(plName);
            currentUser.addPlaylist(newPl);
            currentPlaylist = newPl;
            playlistComboModel.addElement(plName);
            playlistDropdown.setSelectedItem(plName);
            newPlaylistField.setText("");
            refreshTrackList();
            statusLabel.setText("Created & switched to playlist: " + plName);
        });

        playlistDropdown.addActionListener(e -> {
            int selectedIdx = playlistDropdown.getSelectedIndex();
            if (selectedIdx >= 0 && selectedIdx < currentUser.getPlaylists().size()) {
                currentPlaylist = currentUser.getPlaylists().get(selectedIdx);
                refreshTrackList();
                updatePlaylistStatus("Viewing playlist: " + currentPlaylist.getPlaylistName());
            }
        });

        playlistBar.add(new JLabel("New Playlist:"));
        playlistBar.add(newPlaylistField);
        playlistBar.add(createPlaylistBtn);
        playlistBar.add(new JLabel("Active:"));
        playlistBar.add(playlistDropdown);

        // Row 3: Add Song (Title, Artist, & Duration)
        JPanel inputBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField titleField = new JTextField(10);
        JTextField artistField = new JTextField(10);
        JTextField durationField = new JTextField(5);
        JButton addBtn = new JButton("Add Song");

        addBtn.addActionListener(e -> {
            if (currentPlaylist == null) {
                statusLabel.setText("Please create a playlist first.");
                return;
            }
            String title = titleField.getText().trim();
            String artist = artistField.getText().trim();
            String durText = durationField.getText().trim();

            if (title.isEmpty() || artist.isEmpty() || durText.isEmpty()) {
                statusLabel.setText("Please enter title, artist, and duration (in seconds).");
                return;
            }

            try {
                int duration = Integer.parseInt(durText);
                Track newTrack = new Track(title, artist, duration);
                currentPlaylist.addTrack(newTrack);
                refreshTrackList();
                titleField.setText("");
                artistField.setText("");
                durationField.setText("");
                updatePlaylistStatus("Added '" + newTrack.getTitle() + "'");
            } catch (NumberFormatException ex) {
                statusLabel.setText("Duration must be a whole number (e.g., 180).");
            } catch (IllegalArgumentException ex) {
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });

        inputBar.add(new JLabel("Song Title:"));
        inputBar.add(titleField);
        inputBar.add(new JLabel("Artist:"));
        inputBar.add(artistField);
        inputBar.add(new JLabel("Duration (sec):"));
        inputBar.add(durationField);
        inputBar.add(addBtn);

        topPanel.add(userBar);
        topPanel.add(playlistBar);
        topPanel.add(inputBar);

        // --- CENTER PANEL: PLAYLIST VIEW ---
        JScrollPane scrollPane = new JScrollPane(trackListView);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        // --- BOTTOM PANEL: BUTTONS & STATUS ---
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton playBtn = new JButton("Play Selected");
        JButton removeBtn = new JButton("Remove Selected");
        JButton sortBtn = new JButton("Sort");
        JButton shuffleBtn = new JButton("Shuffle");
        JButton saveBtn = new JButton("Save to File");

        playBtn.addActionListener(e -> {
            if (currentPlaylist == null) {
                statusLabel.setText("Create a playlist and add a song first.");
                return;
            }
            int idx = trackListView.getSelectedIndex();
            if (idx >= 0) {
                Track selected = currentPlaylist.getTrackList().get(idx);
                currentUser.playTrack(selected);
                if (currentUser instanceof FreeUser) {
                    statusLabel.setText("[AD] Playing (Standard): " + selected.toString());
                } else {
                    statusLabel.setText("Playing (Hi-Fi Ad-Free): " + selected.toString());
                }
            } else {
                statusLabel.setText("Select a song from the list first.");
            }
        });

        removeBtn.addActionListener(e -> {
            if (currentPlaylist == null) {
                statusLabel.setText("Create a playlist first.");
                return;
            }
            int idx = trackListView.getSelectedIndex();
            if (idx >= 0) {
                Track selected = currentPlaylist.getTrackList().get(idx);
                currentPlaylist.removeTrack(selected.getTitle());
                refreshTrackList();
                updatePlaylistStatus("Removed '" + selected.getTitle() + "'");
            } else {
                statusLabel.setText("Select a song to remove first.");
            }
        });

        sortBtn.addActionListener(e -> {
            if (currentPlaylist == null) {
                statusLabel.setText("Create a playlist first.");
                return;
            }
            Collections.sort(currentPlaylist.getTrackList());
            refreshTrackList();
            updatePlaylistStatus("Sorted shortest to longest");
        });

        shuffleBtn.addActionListener(e -> {
            if (currentPlaylist == null) {
                statusLabel.setText("Create a playlist first.");
                return;
            }
            currentPlaylist.shuffleTracks();
            refreshTrackList();
            updatePlaylistStatus("Shuffled playlist");
        });

        saveBtn.addActionListener(e -> {
            if (currentPlaylist == null) {
                statusLabel.setText("Create a playlist first.");
                return;
            }
            String filename = currentPlaylist.getPlaylistName().toLowerCase().replaceAll("\\s+", "_") + ".txt";
            currentPlaylist.savePlaylistToFile(filename);
            statusLabel.setText("Saved '" + currentPlaylist.getPlaylistName() + "' to " + filename);
        });

        actionBar.add(playBtn);
        actionBar.add(removeBtn);
        actionBar.add(sortBtn);
        actionBar.add(shuffleBtn);
        actionBar.add(saveBtn);

        bottomPanel.add(actionBar, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
private void refreshTrackList() {
    listModel.clear();
    if (currentPlaylist != null) {
        for (Track t : currentPlaylist.getTrackList()) {
            listModel.addElement(t.toString());
        }
    }
}

private void updatePlaylistStatus(String prefix) {
    if (currentPlaylist != null) {
        statusLabel.setText(prefix + " | Total Duration: " + currentPlaylist.getTotalDuration() + "s");
    }
}

public static void main(String[] args) {
    SwingUtilities.invokeLater(MusicAppFX::new);
}

}