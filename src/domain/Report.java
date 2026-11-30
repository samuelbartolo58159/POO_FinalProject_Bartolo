package domain;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Generates analytical summaries of ticket sales, availability, and revenue.
 */
public class Report {
    private String reportId;
    private LocalDate generationDate;
    private String reportType;

    public Report(String reportId, LocalDate generationDate, String reportType) {
        this.reportId = reportId;
        this.generationDate = generationDate;
        this.reportType = reportType;
    }

    public String getReportId() { return reportId; }
    public LocalDate getGenerationDate() { return generationDate; }
    public String getReportType() { return reportType; }

    /**
     * Builds a formatted summary report across all events and sales.
     */
    public String generateSummary(ArrayList<Event> events, ArrayList<TicketSale> sales) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORT: ").append(reportType.toUpperCase()).append(" (ID: ").append(reportId).append(") ===\n");
        sb.append("Generated on: ").append(generationDate).append("\n\n");

        double totalRevenue = 0;
        int totalTicketsSold = 0;

        for (Event e : events) {
            double eventRevenue = 0;
            for (TicketSale s : sales) {
                if (!s.isCancelled() && s.getEvent().getEventCode().equals(e.getEventCode())) {
                    eventRevenue += s.getTotalAmount();
                }
            }
            totalRevenue += eventRevenue;
            totalTicketsSold += e.getTicketsSold();
            sb.append(String.format("- %s (%s): Sold %d/%d | Available: %d | Revenue: $%.2f\n",
                    e.getName(), e.getEventCode(), e.getTicketsSold(), e.getTotalCapacity(), e.getAvailableTickets(), eventRevenue));
        }

        sb.append("\nTOTAL TICKETS SOLD: ").append(totalTicketsSold);
        sb.append(String.format("\nTOTAL REVENUE: $%.2f\n", totalRevenue));
        return sb.toString();
    }
}
