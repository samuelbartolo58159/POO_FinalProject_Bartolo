package data;

import domain.Event;
import domain.Staff;
import domain.TicketSale;
import domain.Venue;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Container class holding the complete application state for binary serialization.
 */
public class SystemData implements Serializable {
    private static final long serialVersionUID = 1L;
    private ArrayList<Venue> venues;
    private ArrayList<Event> events;
    private ArrayList<TicketSale> sales;
    private ArrayList<Staff> staffList;

    public SystemData() {
        this.venues = new ArrayList<>();
        this.events = new ArrayList<>();
        this.sales = new ArrayList<>();
        this.staffList = new ArrayList<>();
    }

    public ArrayList<Venue> getVenues() { return venues; }
    public ArrayList<Event> getEvents() { return events; }
    public ArrayList<TicketSale> getSales() { return sales; }
    public ArrayList<Staff> getStaffList() { return staffList; }
}
