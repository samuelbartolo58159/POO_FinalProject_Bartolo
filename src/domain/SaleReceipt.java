package domain;

import java.io.Serializable;

/**
 * Represents the itemized receipt details composed within a TicketSale.
 */
public class SaleReceipt implements Serializable {
    private static final long serialVersionUID = 1L;
    private String receiptId;
    private double unitPrice;
    private int quantity;

    public SaleReceipt(String receiptId, double unitPrice, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        if (unitPrice < 0) throw new IllegalArgumentException("Unit price cannot be negative.");
        this.receiptId = receiptId;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getReceiptId() { return receiptId; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }

    /**
     * Calculates subtotal for this receipt line.
     */
    public double calculateSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return String.format("Receipt #%s | Qty: %d x $%.2f = $%.2f", receiptId, quantity, unitPrice, calculateSubtotal());
    }
}
