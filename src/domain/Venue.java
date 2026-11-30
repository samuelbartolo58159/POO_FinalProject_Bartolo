package domain;

import java.io.Serializable;

/**
 * Represents a physical venue where events are hosted.
 */
public class Venue implements Serializable {
    private static final long serialVersionUID = 1L;
    private String code;
    private String name;
    private String address;
    private int totalCapacity;

    public Venue(String code, String name, String address, int totalCapacity) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Venue code cannot be empty.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Venue name cannot be empty.");
        if (totalCapacity <= 0) throw new IllegalArgumentException("Capacity must be greater than zero.");
        this.code = code.trim();
        this.name = name.trim();
        this.address = address != null ? address.trim() : "";
        this.totalCapacity = totalCapacity;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public int getTotalCapacity() { return totalCapacity; }

    public void setName(String name) {
        if (name != null && !name.isBlank()) this.name = name.trim();
    }

    public void setAddress(String address) {
        if (address != null) this.address = address.trim();
    }

    public void setTotalCapacity(int totalCapacity) {
        if (totalCapacity <= 0) throw new IllegalArgumentException("Capacity must be positive.");
        this.totalCapacity = totalCapacity;
    }

    /**
     * Validates if the venue can accommodate a requested event capacity.
     */
    public boolean validateCapacity(int requested) {
        return requested > 0 && requested <= this.totalCapacity;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - Max Cap: %d", code, name, address, totalCapacity);
    }
}
