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
| `ui` | JavaFX windows: `DispatchApp` (full dispatch window) and `MapApp` (route viewer) |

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
| Dela Cruz, Nash | Developer |
| Legaspi, Julian Matthew | Quality Assurance |
| Madueno, Nikko | Team Leader |
| Mangampo, Chrysler Aeon | Quality Assurance |

## 3. Pseudocode

### Priority queue ordering (IncidentQueue)

```
compare(a, b):
    if a.priority != b.priority:
        return a comes first if a.priority > b.priority   // higher number = more urgent
    return a comes first if a.sequence < b.sequence       // earlier arrival wins ties
```

### Dijkstra (Routing)

```
shortestPath(start, target):
    if start or target not in graph: return NO ROUTE
    dist[start] = 0
    frontier.push((start, 0))
    while frontier is not empty:
        (node, d) = frontier.pop_min()
        if d > dist[node]: continue          // stale entry, skip
        if node == target: break
        for each (next, weight) in graph.neighbors(node):
            candidate = d + weight
            if candidate < dist[next]:
                dist[next] = candidate
                previous[next] = node
                frontier.push((next, candidate))
    if target not in dist: return NO ROUTE
    path = rebuild by following previous[] from target back to start
    return (path, dist[target])
```

## 4. Complexity

Let V = number of locations and E = number of roads. Let n = number of pending incidents.

| Operation | Time | Space | Notes |
|---|---|---|---|
| Queue insert (`offer`) | O(log n) | O(1) extra | Binary heap sift-up |
| Queue remove (`poll`) | O(log n) | O(1) extra | Binary heap sift-down |
| Dijkstra | O((V + E) log V) | O(V + E) | Priority queue frontier |
| Graph neighbor lookup | O(degree) | O(V + E) total | Adjacency list |
| History lookup by ID | O(1) average | O(k) for k dispatches | `HashMap` |
| History report | O(k) | O(k) | Iterates the ordered list |
| CSV append | O(1) | O(1) | Appends one line |
| CSV load at startup | O(k) | O(k) | Reads every line once |

## 5. Test Results

| Test | Input | Expected | Result |
|---|---|---|---|
| Priority order | Incident A (priority 5) then B (priority 3) | A dispatched first | Pass |
| Bad priority input | `abc`, `9`, then `3` | Re-prompts, then accepts | Pass |
| Unknown location | `XYZ` | Rejected | Pass |
| Shortest route | PUP to TPDH | Route found with distance | Pass |
| No route | PUP to ISO | "No route" shown, not recorded | Pass |
| Empty queue | Dispatch with no incidents | "No pending incidents." | Pass |
| History persistence | Restart after dispatch | "Loaded N past dispatches." | Pass |
| Dijkstra unit test | Graph A-B-C | Shortest distance and path | Pass |
| Duplicate dispatch | Dispatch `i1` again | "already dispatched. Skipped." | Pass |
| Sorted report | Choose 5 after dispatching | Higher priority listed first | Pass |
| Undo | Choose 6, then 4 | Last dispatch removed | Pass |
| BFS no route | Destination ISO | "No route to ISO." | Pass |
| Duplicate ID | Submit `t1` twice | Second one rejected | Pass |
| Priority order | Dispatch with `t1` (5) and `t2` (2) | `t1` dispatched first | Pass |
| No route | Dispatch to `ISO` | "No route ... (DFS check)" | Pass |
| Undo | Undo last dispatch | Entry removed, file rewritten | Pass |
| Persistence | Restart the window | "Loaded N past dispatches." | Pass |
Change any "Pass" to "Fail" if you see a different result when you run it.

## 6. DSA Topics Used

1. Priority queue (binary heap): incident ordering by urgency, then arrival
2. Queue (FIFO): BFS frontier for fewest-stops routing
3. Graph (adjacency list): city map with weighted, two-way roads
4. Dijkstra's shortest path: fastest route by travel time
5. BFS (breadth-first search): fewest stops, ignoring distance
6. Recursive DFS (depth-first search): reachability check before routing
7. Hash table (HashMap): incident lookup by ID and duplicate detection
8. Stack (ArrayDeque): undo of the last dispatch
9. Sorting with comparators: report ordered by priority, then distance

Each structure was chosen for a specific reason, explained in section 2.

# How to Run

Requirements: JDK 21 and the JavaFX 21 SDK.

Set the JavaFX path once per PowerShell window:

```powershell
$env:JAVAFX_LIB = "C:\javafx-sdk-21\javafx-sdk-21.0.13.1\lib"
```

Compile:

```powershell
javac --module-path $env:JAVAFX_LIB --add-modules javafx.controls -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
```

Run the dispatch window:

```powershell
java --module-path $env:JAVAFX_LIB --add-modules javafx.controls,javafx.graphics -cp out ui.DispatchApp
```

Run the console menu (no JavaFX needed):

```powershell
java -cp out Main
```

Dispatch history is saved to `data/history.csv` and loaded on startup.

## Running in Eclipse

1. Import the project: **File > Import > General > Existing Projects into Workspace**, select the project folder, and click **Finish**.
2. Add the JavaFX jars: right-click the project, choose **Build Path > Configure Build Path**, open **Libraries**, click **Add External JARs...**, select every `.jar` in the JavaFX `lib` folder, then click **Apply and Close**.
3. Create the run configuration: right-click `src/ui/DispatchApp.java`, choose **Run As > Run Configurations**, create a **Java Application** named `DispatchApp`, and set **Main class** to `ui.DispatchApp` and **Project** to the project name.
4. Add the module path: on the **Arguments** tab, paste this into **VM arguments** (use your own JavaFX path):

   ```
   --module-path "C:\javafx-sdk-21\javafx-sdk-21.0.13.1\lib" --add-modules javafx.controls,javafx.graphics
   ```

5. Click **Apply**, then **Run**.
6. To run the console menu, right-click `src/Main.java` and choose **Run As > Java Application**. No VM arguments are needed.

If you see "JavaFX runtime components are missing," check that the VM arguments path matches the folder exactly. If you see "NoClassDefFoundError: javafx/application/Application," add the JavaFX jars on the **Dependencies** tab under **Modulepath Entries** as well.