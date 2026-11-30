package data;

import domain.Event;
import domain.TicketSale;
import java.io.*;
import java.util.ArrayList;

/**
 * Handles binary serialization (ObjectOutputStream / ObjectInputStream)
 * and CSV report exports without external libraries.
 */
public class PersistenceManager {
    private static final String DEFAULT_DATA_FILE = "ticketing_system_data.dat";

    /**
     * Saves the complete system state to a binary file.
     */
    public void saveState(SystemData data) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DEFAULT_DATA_FILE))) {
            oos.writeObject(data);
        }
    }

    /**
     * Loads the system state from a binary file if it exists.
     */
    public SystemData loadState() {
        File file = new File(DEFAULT_DATA_FILE);
        if (!file.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (SystemData) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Warning: Could not load previous state (" + e.getMessage() + "). Starting fresh.");
            return null;
        }
    }

    /**
     * Exports events summary to a tabular CSV file.
     */
    public void exportEventsToCsv(String filePath, ArrayList<Event> events) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("EventCode,EventName,Date,VenueName,TotalCapacity,TicketsSold,AvailableTickets,TicketPrice,TypeDetails");
            for (Event e : events) {
                writer.printf("%s,\"%s\",%s,\"%s\",%d,%d,%d,%.2f,\"%s\"%n",
                        e.getEventCode(),
                        e.getName().replace("\"", "'"),
                        e.getDate(),
                        e.getVenue().getName().replace("\"", "'"),
                        e.getTotalCapacity(),
                        e.getTicketsSold(),
                        e.getAvailableTickets(),
                        e.getTicketPrice(),
                        e.getEventTypeDetails().replace("\"", "'"));
            }
        }
    }

    /**
     * Exports ticket sales history to a tabular CSV file.
     */
    public void exportSalesToCsv(String filePath, ArrayList<TicketSale> sales) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("SaleID,SaleDateTime,EventCode,EventName,Quantity,TotalAmount,ProcessedBy,ReceiptID");
            for (TicketSale s : sales) {
                writer.printf("%s,%s,%s,\"%s\",%d,%.2f,\"%s\",%s%n",
                        s.getSaleId(),
                        s.getSaleDate(),
                        s.getEvent().getEventCode(),
                        s.getEvent().getName().replace("\"", "'"),
                        s.getQuantity(),
                        s.getTotalAmount(),
                        s.getProcessedBy().getName().replace("\"", "'"),
                        s.getReceipt().getReceiptId());
            }
        }
    }
}
