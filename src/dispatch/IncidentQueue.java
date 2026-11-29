package dispatch;

import model.Incident;
import java.util.Optional;
import java.util.PriorityQueue;

public class IncidentQueue {

    // Higher priority first; for equal priority, lower sequence (earlier arrival) first.
    private final PriorityQueue<Incident> heap = new PriorityQueue<>(
            (a, b) -> a.priority() != b.priority()
                    ? Integer.compare(b.priority(), a.priority())
                    : Long.compare(a.sequence(), b.sequence()));

    public void add(Incident incident) {
        heap.offer(incident);
    }

    public Optional<Incident> next() {
        return Optional.ofNullable(heap.poll());
    }

    public int size() {
        return heap.size();
    }
}