package report;

import history.DispatchHistory;

public class ReportGenerator {

    public String generate(DispatchHistory history) {
        StringBuilder sb = new StringBuilder("DISPATCH REPORT\n");
        sb.append("=".repeat(40)).append('\n');
        for (DispatchHistory.Entry e : history.all()) {
            sb.append(String.format("%-10s P%d  %-10s  dist=%d%n",
                    e.incident().id(), e.incident().priority(),
                    e.incident().locationId(), e.distance()));
        }
        sb.append("Total dispatches: ").append(history.all().size()).append('\n');
        return sb.toString();
    }
}