package domain;

import java.time.LocalDate;

/**
 * Specialized event representing an academic or professional conference.
 */
public class ConferenceEvent extends Event {
    private static final long serialVersionUID = 1L;
    private String keynoteSpeaker;
    private boolean includesWorkshop;

    public ConferenceEvent(String eventCode, String name, LocalDate date, int totalCapacity, double ticketPrice, Venue venue, String keynoteSpeaker, boolean includesWorkshop) {
        super(eventCode, name, date, totalCapacity, ticketPrice, venue);
        this.keynoteSpeaker = keynoteSpeaker != null ? keynoteSpeaker.trim() : "TBA";
        this.includesWorkshop = includesWorkshop;
    }

    public String getKeynoteSpeaker() { return keynoteSpeaker; }
    public boolean isIncludesWorkshop() { return includesWorkshop; }

    public void setKeynoteSpeaker(String keynoteSpeaker) {
        if (keynoteSpeaker != null && !keynoteSpeaker.isBlank()) this.keynoteSpeaker = keynoteSpeaker.trim();
    }

    public void setIncludesWorkshop(boolean includesWorkshop) {
        this.includesWorkshop = includesWorkshop;
    }

    @Override
    public String getEventTypeDetails() {
        return "Conference [Speaker: " + keynoteSpeaker + ", Workshop: " + (includesWorkshop ? "Yes" : "No") + "]";
    }
}
