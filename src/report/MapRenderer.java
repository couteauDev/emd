package report;

import model.Location;
import java.util.Arrays;
import java.util.List;

public class MapRenderer {

    public String render(List<Location> locations, List<String> highlightIds, int rows, int cols) {
        char[][] grid = new char[rows][cols];
        for (char[] row : grid) {
            Arrays.fill(row, '.');
        }
        for (Location loc : locations) {
            char symbol = loc.name().charAt(0);
            grid[loc.row()][loc.col()] = highlightIds.contains(loc.id()) ? '*' : symbol;
        }
        StringBuilder out = new StringBuilder();
        for (char[] row : grid) {
            out.append(row).append('\n');
        }
        return out.toString();
    }
}