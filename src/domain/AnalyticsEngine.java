package domain;

import java.util.ArrayList;

/**
 * Decision-support component that analyzes event occupancy and alerts staff
 * about events nearing sold-out status.
 */
public class AnalyticsEngine {

    public AnalyticsEngine() {}

    /**
     * Identifies events whose remaining ticket percentage is at or below the threshold.
     * Example: thresholdPercentage = 20.0 returns events with <= 20% tickets left (or >= 80% sold).
     */
    public ArrayList<Event> identifyEventsCloseToSoldOut(ArrayList<Event> events, double thresholdPercentage) {
        ArrayList<Event> nearSoldOut = new ArrayList<>();
        if (events == null) return nearSoldOut;

        for (Event event : events) {
            if (event.getTotalCapacity() > 0) {
                double remainingPct = ((double) event.getAvailableTickets() / event.getTotalCapacity()) * 100.0;
                if (remainingPct <= thresholdPercentage) {
                    nearSoldOut.add(event);
                }
            }
        }
        return nearSoldOut;
    }
}
