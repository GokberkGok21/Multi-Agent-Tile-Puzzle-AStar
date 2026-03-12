import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/*
 * REQ 3: A* Search Implementation
 * This class implements the A* search algorithm using the Hamming distance heuristic.
 */
public class Astar {
    BoardState init;  // REQ 1: The initial state is defined here (set in main)
    BoardState goal;  // REQ 1: The goal state is defined here (set in mai0n)
    PriorityQueue<BoardState> open; // REQ 3: Open list (fringe) to store nodes to be explored
    HashSet<String> closed; // Closed list to keep track of visited states
    int turnCount = 0; // REQ 5: Variable to track the number of turns (iterations)
    int insertionOrder = 0; // Used for tie-breaking in PriorityQueue

    public Astar(BoardState init, BoardState goal) {
        this.init = init;
        this.goal = goal;

        /*
         * REQ 3: PriorityQueue configuration
         * This queue orders states based on f-cost (f = g + h).
         * States with lower f-costs have higher priority.
         * * Tie-breaking logic:
         * 1. Compare f-cost (lower is better)
         * 2. If f-cost is equal, compare g-cost (higher g is better, searches deeper)
         * 3. If both are equal, use insertion order (FIFO behavior)
         */
        this.open = new PriorityQueue<>((a, b) -> {
            int fCompare = Integer.compare(a.getFCost(), b.getFCost());
            if (fCompare != 0) return fCompare;

            // Prefer higher g-cost for better depth efficiency
            int gCompare = Integer.compare(b.getGCost(), a.getGCost());
            if (gCompare != 0) return gCompare;

            // FIFO strategy for stability
            return Integer.compare(a.getInsertionOrder(), b.getInsertionOrder());
        });

        this.closed = new HashSet<>();

        // Setup the initial node
        init.setGCost(0);
        init.setHCost(calculateHamming(init)); // REQ 3: Initial heuristic calculation
        init.setCurrentTurn(Color.RED); // REQ 4: The first turn is always RED
        init.setLastMovedColor(null);
        init.setInsertionOrder(insertionOrder++);

        runAstar();
    }

    private void runAstar() {
        open.add(init); // Add initial state to the open list

        System.out.println("STARTING A* SEARCH");
        printBoard(init, "INITIAL STATE");
        printBoard(goal, "GOAL STATE");
        System.out.println("Initial Hamming Distance: " + init.getHCost());

        // REQ 3: Main A* Loop
        while (!open.isEmpty()) {
            // REQ 6: Select the state with the lowest f-cost from the open list
            BoardState current = open.poll();

            String stateKey = getStateKey(current);
            // Check if state is in closed list to avoid cycles
            if (closed.contains(stateKey)) {
                continue;
            }

            turnCount++; // REQ 5: Increment the turn counter for every expanded node
            closed.add(stateKey);

            // REQ 6: Print the current state being expanded and its costs
            System.out.println("\nTURN " + turnCount + ": Expanding " + colorToString(current.getCurrentTurn()));
            printBoard(current, "Current State");
            System.out.println("g-cost: " + current.getGCost() + ", h-cost: " + current.getHCost() + ", f-cost: " + current.getFCost());

            // Generate children nodes
            ArrayList<BoardState> nextStates = generateMoves(current);
            BoardState foundGoal = null;



            // --- REQ 6: PRINT FRINGE (ALTERNATIVES NOT CHOSEN) ---
            System.out.println("\n--- ALTERNATIVE STATES IN FRINGE (Not Chosen Yet) ---");

            if (open.isEmpty()) {
                System.out.println("(Fringe is empty, no alternatives)");
            } else {
                System.out.println("\n--- ALTERNATIVE STATES IN FRINGE ---");

                List<BoardState> fringe = open.stream().sorted((a, b) -> {
                    int f = Integer.compare(a.getFCost(), b.getFCost());
                    if (f != 0) return f;
                    int g = Integer.compare(b.getGCost(), a.getGCost());
                    if (g != 0) return g;
                    return Integer.compare(a.getInsertionOrder(), b.getInsertionOrder());
                }).collect(Collectors.toList());

                for (int i = 0; i < fringe.size(); i++) {
                    BoardState s = fringe.get(i);

                    System.out.println("\nFringe Option " + (i + 1) + ": " + s.getMoveDescription());
                    System.out.println("Costs -> g: " + s.getGCost() + ", h: " + s.getHCost() + ", f: " + s.getFCost());

                    System.out.println("-----------");
                    Color[][] board = s.getBoardState();
                    for (int r = 0; r < 3; r++) {
                        System.out.print("|");
                        for (int c = 0; c < 3; c++) {
                            String tile = " ";
                            if (board[r][c] == Color.RED) tile = "R";
                            if (board[r][c] == Color.GREEN) tile = "G";
                            if (board[r][c] == Color.BLUE) tile = "B";
                            System.out.print(" " + tile + " |");
                        }
                        System.out.println("\n------------");
                    }
                }
            }


            for (BoardState next : nextStates) {
                if (!closed.contains(getStateKey(next))) {
                    open.add(next);
                }

                if (isGoal(next)) {
                    foundGoal = next;
                }
            }

            // Eğer hedef bulunduysa bitir
            if (foundGoal != null) {
                System.out.println("\nGOAL STATE REACHED!");
                printSolutionPath(foundGoal);
                return; // Stop the search
            }

            // REQ 5: Stop the search if the turn count exceeds 10
            if (turnCount == 10) {
                System.out.println("\n10TH TURN COMPLETED - SOLUTION NOT FOUND");
                System.out.println("Search stopped after turn: " + turnCount);
                return;
            }
        }

        // REQ 5: Inform user if no solution is found (e.g., open list empty)
        System.out.println("\nNo solution found");
        System.out.println("Total states expanded: " + turnCount);
    }

    /*
     * REQ 2: Generate all valid moves from the current state.
     */
    private ArrayList<BoardState> generateMoves(BoardState s) {
        ArrayList<BoardState> moves = new ArrayList<>();
        Color currentTile = s.getCurrentTurn(); // REQ 4: Identify whose turn it is
        int x, y;

        // Determine coordinates of the tile that needs to move
        if (currentTile == Color.RED) {
            x = s.getRx();
            y = s.getRy();
        } else if (currentTile == Color.GREEN) {
            x = s.getGx();
            y = s.getGy();
        } else {
            x = s.getBx();
            y = s.getBy();
        }

        // REQ 2: Definition of all 8 possible directions
        int[][] directions = {
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}, // Up, Down, Left, Right
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1} // Diagonals
        };
        String[] dirNames = {"UP", "DOWN", "LEFT", "RIGHT",
                "UP-LEFT", "UP-RIGHT", "DOWN-LEFT", "DOWN-RIGHT"};

        for (int i = 0; i < directions.length; i++) {
            int newX = x + directions[i][0];
            int newY = y + directions[i][1];

            // Check if the new position is within the board boundaries (3x3 grid)
            if (newX >= 0 && newX <= 2 && newY >= 0 && newY <= 2) {
                // Only move if the target cell is empty
                if (isEmpty(s, newX, newY)) {
                    BoardState newState = createNewState(s, currentTile, newX, newY);

                    // Update costs
                    newState.setGCost(s.getGCost() + 1); // Cost increases by 1 for each move
                    newState.setHCost(calculateHamming(newState)); // REQ 3: Recalculate heuristic

                    // REQ 4: Set the next turn order (R -> G -> B -> R...)
                    newState.setCurrentTurn(getNextTurn(currentTile));
                    newState.setLastMovedColor(currentTile);
                    newState.setMoveDescription("Move " + colorToString(currentTile) + " " + dirNames[i]);
                    newState.setInsertionOrder(insertionOrder++);

                    moves.add(newState);
                }
            }
        }

        return moves;
    }

    private boolean isEmpty(BoardState s, int x, int y) {
        return s.getBoardState()[x][y] == null;
    }

    private BoardState createNewState(BoardState s, Color c, int newX, int newY) {
        if (c == Color.RED) {
            return new BoardState(newX, newY, s.getGx(), s.getGy(), s.getBx(), s.getBy(), s);
        } else if (c == Color.GREEN) {
            return new BoardState(s.getRx(), s.getRy(), newX, newY, s.getBx(), s.getBy(), s);
        } else {
            return new BoardState(s.getRx(), s.getRy(), s.getGx(), s.getGy(), newX, newY, s);
        }
    }

    /*
     * REQ 4: Determines the turn order.
     * Sequence: Red -> Green -> Blue -> Red
     */
    private Color getNextTurn(Color current) {
        if (current == Color.RED) return Color.GREEN;
        if (current == Color.GREEN) return Color.BLUE;
        return Color.RED;
    }

    /*
     * REQ 3: Hamming Distance Heuristic
     * Calculates the number of tiles that are NOT in their goal positions.
     */
    private int calculateHamming(BoardState s) {
        int distance = 0;

        // Check Red
        if (s.getRx() != goal.getRx() || s.getRy() != goal.getRy()) {
            distance++;
        }
        // Check Green
        if (s.getGx() != goal.getGx() || s.getGy() != goal.getGy()) {
            distance++;
        }
        // Check Blue
        if (s.getBx() != goal.getBx() || s.getBy() != goal.getBy()) {
            distance++;
        }

        return distance;
    }

    private boolean isGoal(BoardState s) {
        return s.getRx() == goal.getRx() && s.getRy() == goal.getRy() &&
                s.getGx() == goal.getGx() && s.getGy() == goal.getGy() &&
                s.getBx() == goal.getBx() && s.getBy() == goal.getBy();
    }

    private String getStateKey(BoardState s) {
        // Unique key representing the board state and the current turn
        return s.getRx() + "," + s.getRy() + "," +
                s.getGx() + "," + s.getGy() + "," +
                s.getBx() + "," + s.getBy() + "," +
                colorToString(s.getCurrentTurn());
    }

    private String colorToString(Color c) {
        if (c == Color.RED) return "R";
        if (c == Color.GREEN) return "G";
        if (c == Color.BLUE) return "B";
        return "";
    }

    // REQ 6: Visualizes the board state in the console
    private void printBoard(BoardState s, String title) {
        if (!title.isEmpty()) {
            System.out.println("\n" + title);
        }
        System.out.println("-------");
        Color[][] board = s.getBoardState();
        for (int i = 0; i < 3; i++) {
            System.out.print("|");
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == null) {
                    System.out.print(" |");
                } else {
                    System.out.print(colorToString(board[i][j]) + "|");
                }
            }
            System.out.println();
        }
        System.out.println("-------");
    }

    // REQ 6: Prints the solution path from start to goal
    private void printSolutionPath(BoardState goalState) {
        ArrayList<BoardState> path = new ArrayList<>();
        BoardState current = goalState;
        // Backtrack from goal to start using parent references
        while (current != null) {
            path.add(0, current);
            current = current.getParent();
        }

        System.out.println("\nSOLUTION PATH (" + (path.size() - 1) + " moves):");
        for (int i = 0; i < path.size(); i++) {
            System.out.println("\nStep " + i + ": " + path.get(i).getMoveDescription());
            // Updated to print costs as well
            System.out.println("g-cost: " + path.get(i).getGCost() +
                    ", h-cost: " + path.get(i).getHCost() +
                    ", f-cost: " + path.get(i).getFCost());
            printBoard(path.get(i), "");
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // REQ 1: Accept initial state coordinates from the user
        System.out.println("Enter initial state (0-2):");
        System.out.print("Red x: ");
        int rx = input.nextInt();
        System.out.print("Red y: ");
        int ry = input.nextInt();

        System.out.print("Green x: ");
        int gx = input.nextInt();
        System.out.print("Green y: ");
        int gy = input.nextInt();

        System.out.print("Blue x: ");
        int bx = input.nextInt();
        System.out.print("Blue y: ");
        int by = input.nextInt();

        // REQ 1: Accept goal state coordinates from the user
        System.out.println("\nEnter goal state (0-2):");
        System.out.print("Red x: ");
        int goalRx = input.nextInt();
        System.out.print("Red y: ");
        int goalRy = input.nextInt();

        System.out.print("Green x: ");
        int goalGx = input.nextInt();
        System.out.print("Green y: ");
        int goalGy = input.nextInt();

        System.out.print("Blue x: ");
        int goalBx = input.nextInt();
        System.out.print("Blue y: ");
        int goalBy = input.nextInt();

        input.close();

        // Create the initial and goal state objects
        BoardState initial = new BoardState(rx, ry, gx, gy, bx, by);
        BoardState goalState = new BoardState(goalRx, goalRy, goalGx, goalGy, goalBx, goalBy);

        // Start the algorithm
        new Astar(initial, goalState);
    }
}

/*
 * REQ 4: BoardState Class
 * Stores the position of R, G, B tiles and manages costs.
 */
class BoardState {
    private final Color[][] arr = new Color[3][3];
    private final int rx, ry, gx, gy, bx, by; // Coordinates for each tile
    private final BoardState parent; // Pointer to parent for path reconstruction
    private int gCost; // Cost from start
    private int hCost; // Heuristic cost to goal
    private Color currentTurn; // REQ 4: Whose turn it is
    private Color lastMovedColor;
    private String moveDescription = "Initial";
    private int insertionOrder; // Tie-breaker value

    public BoardState(int rx, int ry, int gx, int gy, int bx, int by) {
        this(rx, ry, gx, gy, bx, by, null);
    }

    public BoardState(int rx, int ry, int gx, int gy, int bx, int by, BoardState parent) {
        this.rx = rx;
        this.ry = ry;
        this.gx = gx;
        this.gy = gy;
        this.bx = bx;
        this.by = by;

        arr[rx][ry] = Color.RED;
        arr[gx][gy] = Color.GREEN;
        arr[bx][by] = Color.BLUE;
        this.parent = parent;
    }

    // Getters and Setters
    public Color[][] getBoardState() { return arr; }
    public BoardState getParent() { return parent; }
    public int getRx() { return rx; }
    public int getRy() { return ry; }
    public int getGx() { return gx; }
    public int getGy() { return gy; }
    public int getBx() { return bx; }
    public int getBy() { return by; }

    public int getGCost() { return gCost; }
    public void setGCost(int gCost) { this.gCost = gCost; }

    public int getHCost() { return hCost; }
    public void setHCost(int hCost) { this.hCost = hCost; }

    public int getFCost() { return gCost + hCost; }

    public Color getCurrentTurn() { return currentTurn; }
    public void setCurrentTurn(Color currentTurn) { this.currentTurn = currentTurn; }

    public Color getLastMovedColor() { return lastMovedColor; }
    public void setLastMovedColor(Color lastMovedColor) { this.lastMovedColor = lastMovedColor; }

    public String getMoveDescription() { return moveDescription; }
    public void setMoveDescription(String moveDescription) { this.moveDescription = moveDescription; }

    public int getInsertionOrder() { return insertionOrder; }
    public void setInsertionOrder(int insertionOrder) { this.insertionOrder = insertionOrder; }
}