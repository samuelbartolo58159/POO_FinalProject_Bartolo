package ui;

import data.PersistenceManager;
import data.SystemData;
import domain.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Console-based user interface for internal box-office staff.
 */
public class ConsoleUI {
    private SystemData data;
    private PersistenceManager persistence;
    private AnalyticsEngine analytics;
    private Staff currentStaff;
    private Scanner scanner;

    public ConsoleUI() {
        this.persistence = new PersistenceManager();
        this.analytics = new AnalyticsEngine();
        this.scanner = new Scanner(System.in);

        SystemData loaded = persistence.loadState();
        if (loaded != null) {
            this.data = loaded;
        } else {
            this.data = new SystemData();
            seedInitialData();
        }
    }

    /**
     * Seeds default staff, venues, and sample events on first run.
     */
    private void seedInitialData() {
        Staff admin = new Staff("STF-011", "Samuel Bartolo", "Box Office Manager", "Password");
        data.getStaffList().add(admin);

        Venue v1 = new Venue("VEN-01", "Teatro Los Fundadores", "Cra 22 #33-00", 400);
        Venue v2 = new Venue("VEN-02", "Universidad de caldas", "Calle 65 # 26-10", 500);
        data.getVenues().add(v1);
        data.getVenues().add(v2);

        Event e1 = new ConcertEvent("EVT-101", "Symphonic classical Night", LocalDate.now().plusDays(15), 100, 45.0, v1,
                "The Philharmonic Band", "classical");
        Event e2 = new ConferenceEvent("EVT-102", "Java 25 Tech Summit", LocalDate.now().plusDays(30), 80, 25.0, v2,
                "Ms. Cesar Augusto", true);
        data.getEvents().add(e1);
        data.getEvents().add(e2);
    }

    public void start() {
        System.out.println("==========================================");
        System.out.println("   EVENT TICKETING SYSTEM (INTERNAL USE)  ");
        System.out.println("==========================================");

        if (!login()) {
            System.out.println("Authentication failed. Exiting system.");
            return;
        }

        int option = -1;
        while (option != 0) {
            printMainMenu();
            option = readInt("Select an option: ");
            try {
                switch (option) {
                    case 1 -> manageVenuesMenu();
                    case 2 -> manageEventsMenu();
                    case 3 -> registerTicketSale();
                    case 4 -> searchAndFilterMenu();
                    case 5 -> viewReportsAndAnalytics();
                    case 6 -> exportCsvMenu();
                    case 0 -> {
                        persistence.saveState(data);
                        System.out.println("System state saved successfully. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Try again.");
                }
            } catch (Exception e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private boolean login() {
        System.out.println("Available demo staff ID: STF-011 | Password: password");
        String id = readString("Staff ID: ");
        String pass = readString("Password: ");
        for (Staff s : data.getStaffList()) {
            if (s.getStaffId().equalsIgnoreCase(id) && s.authenticate(pass)) {
                this.currentStaff = s;
                System.out.println("Welcome, " + s.getName() + " (" + s.getRole() + ")!");
                return true;
            }
        }
        return false;
    }

    private void printMainMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Manage Venues");
        System.out.println("2. Manage Events");
        System.out.println("3. Register Ticket Sale");
        System.out.println("4. Search & Filter Events / Sales");
        System.out.println("5. Reports & Decision Support");
        System.out.println("6. Export Data to CSV");
        System.out.println("0. Save & Exit");
    }

    private void manageVenuesMenu() {
        System.out.println("\n--- VENUE MANAGEMENT ---");
        System.out.println("1. List Venues");
        System.out.println("2. Register Venue");
        System.out.println("3. Edit Venue");
        System.out.println("4. Delete Venue");
        int op = readInt("Choose: ");
        switch (op) {
            case 1 -> data.getVenues().forEach(System.out::println);
            case 2 -> {
                String code = readString("Venue Code: ");
                if (findVenue(code) != null)
                    throw new IllegalArgumentException("Venue code already exists.");
                String name = readString("Venue Name: ");
                String addr = readString("Address: ");
                int cap = readInt("Total Capacity: ");
                data.getVenues().add(new Venue(code, name, addr, cap));
                System.out.println("Venue registered.");
            }
            case 3 -> {
                String code = readString("Venue Code to edit: ");
                Venue v = findVenue(code);
                if (v == null)
                    throw new IllegalArgumentException("Venue not found.");
                v.setName(readString("New Name: "));
                v.setAddress(readString("New Address: "));
                v.setTotalCapacity(readInt("New Capacity: "));
                System.out.println("Venue updated.");
            }
            case 4 -> {
                String code = readString("Venue Code to delete: ");
                Venue v = findVenue(code);
                if (v == null)
                    throw new IllegalArgumentException("Venue not found.");
                boolean hasEvents = data.getEvents().stream()
                        .anyMatch(e -> e.getVenue().getCode().equalsIgnoreCase(code));
                if (hasEvents) {
                    throw new IllegalStateException("Cannot delete venue: It has associated events.");
                }
                data.getVenues().remove(v);
                System.out.println("Venue deleted.");
            }
        }
    }

    private void manageEventsMenu() {
        System.out.println("\n--- EVENT MANAGEMENT ---");
        System.out.println("1. List All Events");
        System.out.println("2. Register Concert Event");
        System.out.println("3. Register Conference Event");
        System.out.println("4. Edit Event Capacity / Name");
        System.out.println("5. Delete Event (Only if 0 sales)");
        int op = readInt("Choose: ");
        switch (op) {
            case 1 -> data.getEvents().forEach(System.out::println);
            case 2, 3 -> {
                String code = readString("Event Code: ");
                if (findEvent(code) != null)
                    throw new IllegalArgumentException("Event code already exists.");
                String name = readString("Event Name: ");
                LocalDate date = readDate("Event Date (YYYY-MM-DD): ");
                String vCode = readString("Venue Code: ");
                Venue v = findVenue(vCode);
                if (v == null)
                    throw new IllegalArgumentException("Venue not found.");
                int cap = readInt("Event Capacity: ");
                double price = readDouble("Ticket Price: ");
                if (op == 2) {
                    String artist = readString("Main Artist: ");
                    String genre = readString("Genre: ");
                    data.getEvents().add(new ConcertEvent(code, name, date, cap, price, v, artist, genre));
                } else {
                    String speaker = readString("Keynote Speaker: ");
                    boolean ws = readString("Includes Workshop? (y/n): ").equalsIgnoreCase("y");
                    data.getEvents().add(new ConferenceEvent(code, name, date, cap, price, v, speaker, ws));
                }
                System.out.println("Event registered successfully.");
            }
            case 4 -> {
                String code = readString("Event Code to edit: ");
                Event e = findEvent(code);
                if (e == null)
                    throw new IllegalArgumentException("Event not found.");
                e.setName(readString("New Name: "));
                e.setTotalCapacity(readInt("New Capacity: "));
                System.out.println("Event updated.");
            }
            case 5 -> {
                String code = readString("Event Code to delete: ");
                Event e = findEvent(code);
                if (e == null)
                    throw new IllegalArgumentException("Event not found.");
                if (e.getTicketsSold() > 0) {
                    throw new IllegalStateException("Cannot delete event with recorded ticket sales.");
                }
                data.getEvents().remove(e);
                System.out.println("Event deleted.");
            }
        }
    }

    private void registerTicketSale() {
        System.out.println("\n--- REGISTER TICKET SALE ---");
        data.getEvents().forEach(System.out::println);
        String code = readString("Enter Event Code: ");
        Event event = findEvent(code);
        if (event == null)
            throw new IllegalArgumentException("Event not found.");

        int qty = readInt("Quantity of tickets to sell: ");
        String saleId = "SAL-" + (1000 + data.getSales().size() + 1);
        TicketSale sale = new TicketSale(saleId, event, currentStaff, qty);
        sale.processSale();
        data.getSales().add(sale);
        System.out.println("Sale completed successfully!");
        System.out.println(sale);
    }

    private void searchAndFilterMenu() {
        System.out.println("\n--- SEARCH & FILTERS ---");
        System.out.println("1. Search Event by Exact Code");
        System.out.println("2. Search Event by Partial Name");
        System.out.println("3. Filter Events with Available Tickets");
        System.out.println("4. Search Sale by Sale ID");
        System.out.println("5. List Sales by Event Code");
        int op = readInt("Choose: ");
        switch (op) {
            case 1 -> {
                Event e = findEvent(readString("Exact Event Code: "));
                System.out.println(e != null ? e : "No matching event found.");
            }
            case 2 -> {
                String term = readString("Partial Name: ").toLowerCase();
                ArrayList<Event> matches = new ArrayList<>();
                for (Event e : data.getEvents()) {
                    if (e.getName().toLowerCase().contains(term))
                        matches.add(e);
                }
                if (matches.isEmpty())
                    System.out.println("No events matched your search.");
                else
                    matches.forEach(System.out::println);
            }
            case 3 -> {
                ArrayList<Event> avail = new ArrayList<>();
                for (Event e : data.getEvents()) {
                    if (e.getAvailableTickets() > 0)
                        avail.add(e);
                }
                if (avail.isEmpty())
                    System.out.println("No events with available tickets.");
                else
                    avail.forEach(System.out::println);
            }
            case 4 -> {
                String sid = readString("Sale ID: ");
                TicketSale found = null;
                for (TicketSale s : data.getSales()) {
                    if (s.getSaleId().equalsIgnoreCase(sid))
                        found = s;
                }
                System.out.println(found != null ? found : "Sale not found.");
            }
            case 5 -> {
                String eCode = readString("Event Code: ");
                ArrayList<TicketSale> list = new ArrayList<>();
                for (TicketSale s : data.getSales()) {
                    if (s.getEvent().getEventCode().equalsIgnoreCase(eCode))
                        list.add(s);
                }
                if (list.isEmpty())
                    System.out.println("No sales found for this event.");
                else
                    list.forEach(System.out::println);
            }
        }
    }

    private void viewReportsAndAnalytics() {
        System.out.println("\n--- REPORTS & DECISION SUPPORT ---");
        Report report = new Report("REP-" + LocalDate.now(), LocalDate.now(), "General Box-Office Summary");
        System.out.println(report.generateSummary(data.getEvents(), data.getSales()));

        double threshold = readDouble("Enter remaining ticket % threshold for Near Sold-Out alert (e.g., 20): ");
        ArrayList<Event> alerts = analytics.identifyEventsCloseToSoldOut(data.getEvents(), threshold);
        System.out.println("\n[DECISION SUPPORT] Events close to sold-out (<= " + threshold + "% remaining):");
        if (alerts.isEmpty()) {
            System.out.println("None.");
        } else {
            alerts.forEach(System.out::println);
        }
    }

    private void exportCsvMenu() throws IOException {
        persistence.exportEventsToCsv("events_report.csv", data.getEvents());
        persistence.exportSalesToCsv("sales_report.csv", data.getSales());
        System.out.println("Exported 'events_report.csv' and 'sales_report.csv' successfully!");
    }

    private Venue findVenue(String code) {
        for (Venue v : data.getVenues()) {
            if (v.getCode().equalsIgnoreCase(code.trim()))
                return v;
        }
        return null;
    }

    private Event findEvent(String code) {
        for (Event e : data.getEvents()) {
            if (e.getEventCode().equalsIgnoreCase(code.trim()))
                return e;
        }
        return null;
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal number.");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return LocalDate.parse(scanner.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }
}
