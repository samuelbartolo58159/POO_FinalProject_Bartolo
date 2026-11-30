package domain;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Abstract base class representing a scheduled event.
 */
public abstract class Event implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String eventCode;
    protected String name;
    protected LocalDate date;
    protected int totalCapacity;
    protected int ticketsSold;
    protected double ticketPrice;
    protected Venue venue;

    public Event(String eventCode, String name, LocalDate date, int totalCapacity, double ticketPrice, Venue venue) {
        if (eventCode == null || eventCode.isBlank()) throw new IllegalArgumentException("Event code is required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Event name is required.");
        if (date == null) throw new IllegalArgumentException("Event date is required.");
        if (venue == null) throw new IllegalArgumentException("Venue is required.");
        if (!venue.validateCapacity(totalCapacity)) {
            throw new IllegalArgumentException("Event capacity exceeds venue maximum capacity (" + venue.getTotalCapacity() + ").");
        }
        if (ticketPrice < 0) throw new IllegalArgumentException("Ticket price cannot be negative.");

        this.eventCode = eventCode.trim();
        this.name = name.trim();
        this.date = date;
        this.totalCapacity = totalCapacity;
        this.ticketsSold = 0;
        this.ticketPrice = ticketPrice;
        this.venue = venue;
    }

    public String getEventCode() { return eventCode; }
    public String getName() { return name; }
    public LocalDate getDate() { return date; }
    public int getTotalCapacity() { return totalCapacity; }
    public int getTicketsSold() { return ticketsSold; }
    public double getTicketPrice() { return ticketPrice; }
    public Venue getVenue() { return venue; }

    public int getAvailableTickets() {
        return totalCapacity - ticketsSold;
    }

    public void setName(String name) {
        if (name != null && !name.isBlank()) this.name = name.trim();
    }

    public void setDate(LocalDate date) {
        if (date != null) this.date = date;
    }

    public void setTotalCapacity(int newCapacity) {
        if (newCapacity < this.ticketsSold) {
            throw new IllegalArgumentException("New capacity cannot be less than already sold tickets (" + this.ticketsSold + ").");
        }
        if (!venue.validateCapacity(newCapacity)) {
            throw new IllegalArgumentException("New capacity exceeds venue limit.");
        }
        this.totalCapacity = newCapacity;
    }

    /**
     * Checks if the requested number of tickets is available.
     */
    public boolean checkAvailability(int requested) {
        return requested > 0 && (ticketsSold + requested) <= totalCapacity;
    }

    /**
     * Registers sold tickets and updates availability.
     */
    public void sellTickets(int quantity) {
        if (!checkAvailability(quantity)) {
            throw new IllegalStateException("Not enough tickets available. Remaining: " + getAvailableTickets());
        }
        this.ticketsSold += quantity;
    }

    /**
     * Polymorphic method to retrieve specialized details of the event subclass.
     */
    public abstract String getEventTypeDetails();

    @Override
    public String toString() {
        return String.format("[%s] %s | Date: %s | Venue: %s | Sold: %d/%d | Avail: %d | Price: $%.2f | %s",
                eventCode, name, date, venue.getName(), ticketsSold, totalCapacity, getAvailableTickets(), ticketPrice, getEventTypeDetails());
    }
}
