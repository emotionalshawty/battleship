import java.io.*;
import java.net.*;
import java.util.Scanner;


public class GameClient {

    public static void main(String[] args) throws IOException {
        String host = args.length > 0 ? args[0] : "localhost";
        int    port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;

        System.out.println("=== Client Enfonsar la Flota ===");
        System.out.println("Connectant a " + host + ":" + port + "...");

        try (Socket socket = new Socket(host, port);
             BufferedReader in  = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), "UTF-8"));
             PrintWriter out    = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
             Scanner scanner    = new Scanner(System.in)) {

            System.out.println("Connectat\n");

            Thread receiver = new Thread(() -> {
                try {
                    String serverMsg;
                    while ((serverMsg = in.readLine()) != null) {
                        printServerMessage(serverMsg);
                        if (serverMsg.startsWith("WIN") || serverMsg.startsWith("BYE")) {
                            System.exit(0);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("\nConnecio tancada pel servidor");
                    System.exit(0);
                }
            });
            receiver.setDaemon(true);
            receiver.start();


            System.out.print("> ");
            while (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (!input.isEmpty()) {
                    out.println(input.toUpperCase()); // convierte en mayuscula, para que se pueda escribir en minuscula
                    try { Thread.sleep(150); } catch (InterruptedException ignored) {}
                }
                System.out.print("> ");
            }
        }
    }


    private static void printServerMessage(String msg) {
        if (msg.startsWith("BOARD_LINE ")) {
            System.out.println("  " + msg.substring(11));
        } else if (msg.equals("BOARD_END")) {
            System.out.println(); // línia en blanc al final del tauler
        } else if (msg.startsWith("HIT")) {
            System.out.println(msg);
        } else if (msg.startsWith("SUNK")) {
            System.out.println(msg);
        } else if (msg.startsWith("WIN")) {
            System.out.println(msg);
        } else if (msg.startsWith("MISS")) {
            System.out.println(msg);
        } else if (msg.startsWith("ERROR")) {
            System.out.println(msg);
        } else {
            System.out.println(msg);
        }
    }
}