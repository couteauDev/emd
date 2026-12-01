# APEX: Emergency Response Dispatch System

**Group 12 · DSA Final Project**

## 1. Problem Analysis and Requirements

### Problem
Emergency responders need the fastest route from a dispatch center to each incident, and urgent incidents must be handled first.

### Requirements
- Accept emergency requests
- Prioritize incidents (1 to 5, with 5 most urgent)
- Find the shortest route from the dispatch center to each location
- Track response history
- Generate dispatch reports

### Scope
- Simulated city map with 6 locations
- Incident priority levels
- Route computation with Dijkstra's algorithm
- Dispatch history saved to a CSV file
- Visual map window (JavaFX) showing routes with arrows

### Limitations
- No real GPS integration
- No live traffic data
- Single dispatch center only

## 2. System Design

### Flowchart

```mermaid
flowchart TD
    A[Submit incident] --> B[Priority queue]
    B --> C{Queue empty?}
    C -- Yes --> D[No pending incidents]
    C -- No --> E[Pop highest priority]
    E --> F[Dijkstra: CENTER to location]
    F --> G{Reachable?}
    G -- No --> H[Report no route]
    G -- Yes --> I[Record in history]
    I --> J[Append to CSV file]
    J --> K[Show route on map]
```

### Module Layout

| Package | Responsibility |
|---|---|
| `model` | Immutable data: `Incident`, `Location`, and the city data in `CityMap` |
| `dispatch` | Priority queue of incidents |
| `routing` | `Graph` (adjacency list), `Dijkstra`, `RouteResult` |
| `history` | `DispatchHistory` (in-memory lookup) and `HistoryStore` (CSV file) |
| `report` | Text report and ASCII map |
| `ui` | JavaFX map window |

### Data Structures and Why

| Structure | Used for | Reason |
|---|---|---|
| Binary heap (`PriorityQueue`) | Incident queue | Always returns the most urgent incident in O(log n) |
| Adjacency list (`Map<String, List<Edge>>`) | City graph | Stores only existing roads, efficient for sparse maps |
| Priority queue as frontier | Dijkstra | Expands the closest unvisited node first |
| Hash table (`HashMap`) | History lookup by incident ID | Average O(1) lookup |
| Array list | Ordered history for reports | Keeps chronological order |
| Grid (`char[][]`) | ASCII map | Simple fixed-size display |

## Team

| Name | Role |
|---|---|
| Nikko Madueno | Team Leader |
| Nash Dela Cruz | Developer |
| Chrysler Aeon Mangampo | Quality Assurance |
| Julian Matthew Legaspi | Quality Assurance |