# A* Search Algorithm - 3x3 Color Tile Puzzle Solver

This project is a Java implementation of the A* Search Algorithm designed to solve a specific 3x3 tile puzzle involving Red (R), Green (G), and Blue (B) tiles.

## Key Features
- **A* Search Implementation:** Efficiently finds the path to the goal state.
- **Hamming Heuristic:** Uses the number of misplaced tiles to guide the search.
- **Tie-Breaking Logic:** Specifically designed to prioritize nodes with higher **g-cost** and **FIFO** order during f-cost ties.
- **Move Constraints:** - Tiles move in 8 directions (including diagonals).
  - Strict movement cycle: **Red -> Green -> Blue**.
  - Search depth limit: **10 turns**.

## Technical Details
- **Language:** Java
- **Data Structures:** Custom `PriorityQueue` for the Open List (Fringe).
- **OOP Design:** Modular architecture with `Board`, `State`, and `Solver` classes.

## How to Run
1. Clone the repository.
2. Compile the files: `javac *.java`
3. Run the solver: `java AStarSolver`
