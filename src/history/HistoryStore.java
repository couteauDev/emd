package history;

import model.Incident;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class HistoryStore {

    private final Path file;

    public HistoryStore(Path file) {
        this.file = file;
    }

    // Appends one dispatch as one CSV line.
    public void append(DispatchHistory.Entry entry) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, toLine(entry) + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
    }

    // Rewrites the whole file. Used after an undo so the file matches memory.
    public void rewrite(List<DispatchHistory.Entry> entries) throws IOException {
        Files.createDirectories(file.getParent());
        List<String> lines = entries.stream().map(HistoryStore::toLine).toList();
        Files.write(file, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
    }

    // Reads every saved line back into entries. Returns an empty list if no file exists yet.
    public List<DispatchHistory.Entry> loadAll() throws IOException {
        List<DispatchHistory.Entry> entries = new ArrayList<>();
        if (!Files.exists(file)) {
            return entries;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] p = line.split(",");
            Incident incident = new Incident(
                    p[0], Integer.parseInt(p[1]), Long.parseLong(p[2]), p[3]);
            entries.add(new DispatchHistory.Entry(incident, p[4], Integer.parseInt(p[5])));
        }
        return entries;
    }

    private static String toLine(DispatchHistory.Entry entry) {
        Incident i = entry.incident();
        return String.join(",",
                i.id(),
                String.valueOf(i.priority()),
                String.valueOf(i.sequence()),
                i.locationId(),
                entry.unitRoute(),
                String.valueOf(entry.distance()));
    }
}