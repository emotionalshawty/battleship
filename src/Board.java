import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Tauler de joc 10x10 per a Enfonsar la Flota.
 * Gestiona la col·locació aleatòria de vaixells i el registre d'atacs.
 */
public class Board {

    // ANSI colors for terminals that support them (PowerShell/IDEA do)
    private static final String RESET  = "\u001B[0m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String BLUE   = "\u001B[36m";

    public static final int SIZE = 10;

    private final Ship[][] grid = new Ship[SIZE][SIZE];

    private final boolean[][] attacked = new boolean[SIZE][SIZE];

    private final List<Ship> ships = new ArrayList<>();
    private int sunkCount = 0;

    private static final Object[][] FLEET = {
        {"Cuirassat",      4},
        {"Creuer-1",       3},
        {"Creuer-2",       3},
        {"Destructor-1",   2},
        {"Destructor-2",   2},
        {"Destructor-3",   2},
        {"Patruller-1",    1},
        {"Patruller-2",    1},
        {"Patruller-3",    1},
        {"Patruller-4",    1},
    };

    public Board() {
        placeShipsRandom();
    }



    private void placeShipsRandom() {
        Random rnd = new Random();
        for (Object[] def : FLEET) {
            Ship ship = new Ship((String) def[0], (int) def[1]);
            ships.add(ship);
            boolean placed = false;
            while (!placed) {
                boolean horizontal = rnd.nextBoolean();
                int row = rnd.nextInt(SIZE);
                int col = rnd.nextInt(SIZE);
                if (canPlace(ship, row, col, horizontal)) {
                    placeShip(ship, row, col, horizontal);
                    placed = true;
                }
            }
        }
    }

    private boolean canPlace(Ship ship, int row, int col, boolean horizontal) {
        for (int i = 0; i < ship.getSize(); i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            if (r >= SIZE || c >= SIZE) return false;
            if (grid[r][c] != null) return false;
            if (hasAdjacentShip(r, c)) return false; //hace que no se puedan tocar entre si, que haya minimno un espacio entre ellos
        }
        return true;
    }


    private boolean hasAdjacentShip(int row, int col) {
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int r = row + dr;
                int c = col + dc;
                if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) continue;
                if (grid[r][c] != null) return true;
            }
        }
        return false;
    }

    private void placeShip(Ship ship, int row, int col, boolean horizontal) {
        for (int i = 0; i < ship.getSize(); i++) {
            int r = horizontal ? row : row + i;
            int c = horizontal ? col + i : col;
            grid[r][c] = ship;
        }
    }


    public String attack(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            return "Error: Coordenades fora del tauler";
        }
        if (attacked[row][col]) {
            return "Error: Ja has atacat aquesta casella";
        }
        attacked[row][col] = true;

        Ship ship = grid[row][col];
        if (ship == null) {
            return "MISS Aigua a " + (char)('A' + col) + (row + 1);
        }

        ship.hit();
        if (ship.isSunk()) {
            sunkCount++;
            if (isGameOver()) {
                return "WIN Has enfonsat el " + ship.getName() + " Has guanyat";
            }
            return "SUNK Has enfonsat el " + ship.getName() + "!";
        }
        return "HIT Impacte al " + ship.getName() + " a " + (char)('A' + col) + (row + 1) + "!";
    }

    //se han hundido todos?
    public boolean isGameOver() {
        return sunkCount == ships.size();
    }

    //numero de barcos que hay en el tablero
    public int getTotalShips() {
        return ships.size();
    }

    //numero de barcos hundidos
    public int getSunkCount() {
        return sunkCount;
    }

    //tabla de juego para el cliente: muestra agua en azulk, impactos X en rojo y fallos 0 en rojo, pero no enseña los barcos no atacados
    public String toStringForClient() {
        StringBuilder sb = new StringBuilder();
        sb.append("   A B C D E F G H I J\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < SIZE; c++) {
                if (!attacked[r][c]) {
                    sb.append(BLUE).append("~ ").append(RESET);
                } else if (grid[r][c] == null) {
                    sb.append(RED).append("O ").append(RESET); // tir fallat en vermell
                } else {
                    sb.append(RED).append("X ").append(RESET); // impacte en vermell
                }
            }
            sb.append("\n");
        }
        sb.append("Enfonsats: ").append(sunkCount).append("/").append(ships.size());
        return sb.toString();
    }

    //muestra el tablero como el server pero sin enseñar barcos
    public String toStringForServer() {
        StringBuilder sb = new StringBuilder();
        sb.append("   A B C D E F G H I J\n");
        for (int r = 0; r < SIZE; r++) {
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < SIZE; c++) {
                boolean wasAttacked = attacked[r][c];
                Ship ship = grid[r][c];

                if (ship != null && wasAttacked) {
                    sb.append(RED).append("X ").append(RESET); // impacte
                } else if (ship != null) {
                    sb.append(YELLOW).append("# ").append(RESET); // vaixell visible des del servidor
                } else if (wasAttacked) {
                    sb.append(RED).append("O ").append(RESET); // aigua atacada
                } else {
                    sb.append(BLUE).append("~ ").append(RESET); // aigua desconeguda
                }
            }
            sb.append("\n");
        }
        sb.append("Enfonsats: ").append(sunkCount).append("/").append(ships.size());
        return sb.toString();
    }
}