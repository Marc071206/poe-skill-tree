# Path of Exile Passive Skill Tree Planner

A Java console application that models a Path of Exile style passive skill tree as an undirected graph.

Group assignment

## My Contribution

Group project with 4 members. I developed the core graph classes: `SkillTreeGraph`, `SkillNode` and its subclasses, and the `GraphADT` / `Traversable` interfaces.

## Features

- Create graph: add and remove vertices (skill nodes) and edges (connections)
- Breadth-First Search (BFS) traversal from any start node
- BFS shortest path between two nodes, with total passive point cost
- Text table display of the graph
- Graph diagram display with automatic layout (Java Swing), saves a PNG when no display is available
- Search for a skill node and view its connections
- Built-in sample skill tree (13 nodes, 12 edges) for quick testing

## Design

- **Graph representation:** adjacency list, O(V + E) space, suited to sparse skill trees
- **Abstract class:** `SkillNode`, with concrete subclasses `StartNode`, `SmallNode`, `NotableNode` and `KeystoneNode`
- **Factory method:** `SkillNode.create(...)` builds the correct subclass from a type label
- **Interfaces:** `GraphADT` (graph operations) and `Traversable` (traversal), both implemented by `SkillTreeGraph`
- **Polymorphism:** point cost and type label are resolved through `getPointCost()` and `getType()`
- **Visualisation:** force-directed (spring embedder) layout in `GraphVisualizer`
- **Complexity:** BFS runs in O(V + E) time and O(V) space

## Project Structure

```
src/
  Main.java              Console menu (entry point)
  SkillTreeGraph.java    Graph (adjacency list), BFS, shortest path
  GraphADT.java          Graph interface
  Traversable.java       Traversal interface
  SkillNode.java         Abstract node class
  StartNode.java
  SmallNode.java
  NotableNode.java
  KeystoneNode.java
  GraphVisualizer.java   Graph diagram
```

## How to Run

Requires JDK 11 or later.

```bash
javac -d bin src/*.java
java -cp bin Main
```

## My Contribution
Built graph data structures and implemented traversal algorithms.
