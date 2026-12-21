package report;

import history.DispatchHistory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReportGenerator {

    // Sorted by priority (highest first), then by distance (shortest first).
    public String generate(DispatchHistory history) {
        List<DispatchHistory.Entry> sorted = new ArrayList<>(history.all());
        sorted.sort(Comparator
                .comparingInt((DispatchHistory.Entry e) -> e.incident().priority()).reversed()
                .thenComparingInt(DispatchHistory.Entry::distance));

        StringBuilder sb = new StringBuilder("DISPATCH REPORT (sorted by priority, then distance)\n");
        sb.append("=".repeat(60)).append('\n');
        for (DispatchHistory.Entry e : sorted) {
            sb.append(String.format("%-10s P%d  %-10s  dist=%d  route: %s%n",
                    e.incident().id(), e.incident().priority(),
                    e.incident().locationId(), e.distance(), e.unitRoute()));
        }
        sb.append("Total dispatches: ").append(sorted.size()).append('\n');
        return sb.toString();
    }
}