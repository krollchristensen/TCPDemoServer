import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class TCPServer {

    public static void main(String[] args) {
        final int PORT = 5000;

        // serveren lytter og håndterer én klient ad gangen (sekventielt)
        // formål: vise grundprincipper (øvelse 1–7)
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("TCP-server: lytter på port " + PORT);

            while (true) { // accepter næste klient efter hver session
                Socket socket = serverSocket.accept(); // blokerer til en klient forbinder

                // øvelse 1: vis klientens adresse
                System.out.printf("klient forbundet: %s%n", socket.getRemoteSocketAddress());

                try (BufferedReader reader = new BufferedReader(
                         // øvelse 2: brug UTF-8 i begge ender for æ/ø/å
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter writer = new PrintWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {

                    String text;
                    while ((text = reader.readLine()) != null) {
                        // øvelse 7: simple kommandoer
                        if (text.equalsIgnoreCase("QUIT")) {
                            writer.println("Farvel.");
                            break; // luk denne klient pænt
                        }
                        if (text.startsWith("UPPER:")) {
                            String payload = text.substring("UPPER:".length());
                            writer.println(payload.toUpperCase(Locale.ROOT));
                            continue;
                        }

                        // øvelse 6: afvis for lange linjer (applikationsregel)
                        if (text.length() > 1000) {
                            writer.println("Fejl: linjen er for lang (maks 1000 tegn).");
                            continue;
                        }

                        // normal echo
                        writer.println("Echo: " + text);
                    }
                } catch (IOException e) {
                    System.out.println("fejl på klientforbindelse: " + e.getMessage());
                } finally {
                    try { socket.close(); } catch (IOException ignored) {}
                    System.out.println("forbindelse lukket.");
                }
            }

        } catch (IOException e) {
            System.out.println("server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
