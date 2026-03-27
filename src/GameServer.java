import java.io.*;
import java.net.*;


public class GameServer {

    private static final int PORT = 5000;

    public static void main(String[] args) throws IOException {
        System.out.println("=== Servidor Enfonsar la Flota ===");
        System.out.println("Escoltant al port " + PORT + "...");

        // ServerSocket amb reuseAddress per evitar TIME_WAIT en reinicis ràpids
        try (ServerSocket serverSocket = new ServerSocket()) {
            serverSocket.setReuseAddress(true);
            serverSocket.bind(new InetSocketAddress(PORT));

            // Accepta UN ÚNIC client
            System.out.println("Esperant connexió...");
            try (Socket client = serverSocket.accept()) {
                System.out.println("Client connectat: " + client.getInetAddress());
                handleClient(client);
            }
        }
        System.out.println("Partida finalitzada. Servidor tancat.");
    }

    private static void handleClient(Socket socket) throws IOException {
        BufferedReader in  = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), "UTF-8"));
        PrintWriter out    = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

        Board board = new Board();

        logServerBoard(board, "Tauler inicial");

        out.println(" Bienvenido a hundir la flota");
        out.println("S'ha colocat una flota de" + board.getTotalShips() + " vaixells");
        out.println("Escriu ATTACK <col><fila>  (ex: ATTACK A5)");
        out.println("Escriu BOARD per veure el tauler.");
        out.println("IEscriu QUIT per sortir.");

        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim().toUpperCase();
            System.out.println("[Client] " + line);

            if (line.equals("QUIT")) {
                out.println("BYE");
                break;
            }

            if (line.equals("BOARD")) {
                sendBoardToClient(board, out);
                logServerBoard(board, "Comprovacio de BOARD");
                continue;
            }

            if (line.startsWith("ATTACK ")) {
                String coords = line.substring(7).trim();
                int[] pos = parseCoords(coords);
                if (pos == null) {
                    out.println("ERROR Format incorrecte. Usa ATTACK A5 (lletra + número)");
                    continue;
                }
                String result = board.attack(pos[0], pos[1]);
                out.println(result);
                System.out.println("[Server] " + result);

                logServerBoard(board, "Despres d'ATTACK");

                if (board.isGameOver()) {
                    break;
                }
                continue;
            }

            out.println(" Comanda desconeguda. Usa ATTACK, BOARD o QUIT.");
        }
    }

    private static void sendBoardToClient(Board board, PrintWriter out) {
        String[] lines = board.toStringForClient().split("\n");
        for (String l : lines) {
            out.println("BOARD_LINE " + l);
        }
        out.println("BOARD_END");
    }

    // Utilitat per veure el tauler complet des del servidor amb colors
    private static void logServerBoard(Board board, String reason) {
        System.out.println("\n--- " + reason + " ---");
        System.out.println(board.toStringForServer());
    }


    private static int[] parseCoords(String coords) {
        if (coords == null || coords.length() < 2 || coords.length() > 3) return null;
        char colChar = coords.charAt(0);
        if (colChar < 'A' || colChar > 'J') return null;
        int col = colChar - 'A';
        try {
            int row = Integer.parseInt(coords.substring(1)) - 1;
            if (row < 0 || row >= Board.SIZE) return null;
            return new int[]{row, col};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}