package domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a historical ticket sale transaction.
 * Composition: Owns a SaleReceipt instance.
 */
public class TicketSale implements Serializable {
    private static final long serialVersionUID = 1L;
    private String saleId;
    private LocalDateTime saleDate;
    private int quantity;
    private double totalAmount;
    private Event event;
    private Staff processedBy;
    private SaleReceipt receipt;
    private boolean cancelled;

    public TicketSale(String saleId, Event event, Staff processedBy, int quantity) {
        if (event == null) throw new IllegalArgumentException("Event cannot be null.");
        if (processedBy == null) throw new IllegalArgumentException("Staff operator cannot be null.");
        if (quantity <= 0) throw new IllegalArgumentException("Ticket quantity must be at least 1.");

        this.saleId = saleId;
        this.saleDate = LocalDateTime.now();
        this.event = event;
        this.processedBy = processedBy;
        this.quantity = quantity;
        this.receipt = new SaleReceipt("REC-" + saleId, event.getTicketPrice(), quantity);
        this.totalAmount = calculateTotal(event.getTicketPrice());
        this.cancelled = false;
    }

    public String getSaleId() { return saleId; }
    public LocalDateTime getSaleDate() { return saleDate; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public Event getEvent() { return event; }
    public Staff getProcessedBy() { return processedBy; }
    public SaleReceipt getReceipt() { return receipt; }
    public boolean isCancelled() { return cancelled; }

    /**
     * Calculates total amount based on unit price and quantity.
     */
    public double calculateTotal(double unitPrice) {
        return unitPrice * this.quantity;
    }

    /**
     * Executes business validation and updates event ticket availability.
     */
    public void processSale() {
        if (!event.checkAvailability(quantity)) {
            throw new IllegalStateException("Sale rejected: Requested " + quantity + " tickets, but only " + event.getAvailableTickets() + " left.");
        }
        event.sellTickets(quantity);
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("[%s] %s | Event: %s | Qty: %d | Total: $%.2f | Staff: %s | %s",
                saleId, saleDate.format(fmt), event.getName(), quantity, totalAmount, processedBy.getName(), receipt.toString());
    }
}
