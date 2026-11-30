package domain;

import java.time.LocalDate;

/**
 * Specialized event representing a musical concert.
 */
public class ConcertEvent extends Event {
    private static final long serialVersionUID = 1L;
    private String mainArtist;
    private String genre;

    public ConcertEvent(String eventCode, String name, LocalDate date, int totalCapacity, double ticketPrice, Venue venue, String mainArtist, String genre) {
        super(eventCode, name, date, totalCapacity, ticketPrice, venue);
        this.mainArtist = mainArtist != null ? mainArtist.trim() : "TBA";
        this.genre = genre != null ? genre.trim() : "General";
    }

    public String getMainArtist() { return mainArtist; }
    public String getGenre() { return genre; }

    public void setMainArtist(String mainArtist) {
        if (mainArtist != null && !mainArtist.isBlank()) this.mainArtist = mainArtist.trim();
    }

    public void setGenre(String genre) {
        if (genre != null && !genre.isBlank()) this.genre = genre.trim();
    }

    @Override
    public String getEventTypeDetails() {
        return "Concert [Artist: " + mainArtist + ", Genre: " + genre + "]";
    }
}
