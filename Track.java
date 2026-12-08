package musicengine;

public class Track implements Comparable<Track> {
    private String title;
    private String artist;
    private int durationSeconds;

    public Track(String title, String artist, int durationSeconds) {
        if (durationSeconds < 0) {
            throw new IllegalArgumentException("Duration cannot be negative!");
        }
        this.title = title;
        this.artist = artist;
        this.durationSeconds = durationSeconds;
    }

    public String getTitle() {
        return this.title;
    }

    public String getArtist() {
        return this.artist;
    }

    public int getDuration() {
        return this.durationSeconds;
    }

    public int getDurationSeconds() {
        return this.durationSeconds;
    }

    @Override
    public String toString() {
        return this.title + " by " + this.artist + " (" + this.durationSeconds + "s)";
    }

    @Override
    public int compareTo(Track other) {
        return Integer.compare(this.durationSeconds, other.durationSeconds);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Track)) return false;
        Track other = (Track) obj;
        return this.title.equalsIgnoreCase(other.title) && 
               this.artist.equalsIgnoreCase(other.artist);
    }
}