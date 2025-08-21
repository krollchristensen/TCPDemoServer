import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class TCPClient {

    // små kontakter til øvelser (sæt true/false efter behov)
    private static final boolean SEND_UTF8 = true;     // øvelse 2 (standard)
    private static final boolean SEND_LONG = false;    // øvelse 3
    private static final boolean SEND_SEQUENCE = false;// øvelse 4
    private static final boolean SEND_UPPER = false;   // øvelse 7 (kommando)
    private static final boolean SEND_QUIT = false;    // øvelse 7 (luk pænt)

    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5000;

        try (Socket socket = new Socket(hostname, port)) {
            // øvelse 5: timeout så vi ikke hænger for evigt på readLine()
            socket.setSoTimeout(2000); // 2 sekunder

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

            if (SEND_SEQUENCE) {
                // øvelse 4: send 20 linjer i rækkefølge
                for (int i = 1; i <= 20; i++) {
                    String msg = "SEQ=" + i;
                    writer.println(msg); // newline afgrænser en besked
                    System.out.println("sendte: " + msg);
                    readOneLineWithTimeout(reader); // læs svarlinje
                }

            } else if (SEND_LONG) {
                // øvelse 3: send en meget lang linje (tcp truncerer ikke)
                StringBuilder sb = new StringBuilder();
                while (sb.length() < 3000) { sb.append("ABCDE æøå "); }
                String longLine = sb.toString();
                writer.println(longLine);
                System.out.println("sendte lang linje: " + longLine.length() + " tegn");
                readOneLineWithTimeout(reader);

            } else if (SEND_UPPER) {
                // øvelse 7: brug kommandoen UPPER:
                String msg = "UPPER:hej på dig æøå";
                writer.println(msg);
                System.out.println("sendte: " + msg);
                readOneLineWithTimeout(reader);

            } else if (SEND_UTF8) {
                // øvelse 2: kort besked med æ/ø/å
                String msg = "Hej server – æ ø å test";
                writer.println(msg);
                System.out.println("sendte: " + msg);
                readOneLineWithTimeout(reader);

            } else {
                // fallback: helt simpel besked
                writer.println("Hello Server");
                readOneLineWithTimeout(reader);
            }

            if (SEND_QUIT) {
                // øvelse 7: luk forbindelsen pænt
                writer.println("QUIT");
                readOneLineWithTimeout(reader); // forvent "Farvel."
            }

        } catch (UnknownHostException ex) {
            System.out.println("server ikke fundet: " + ex.getMessage());
        } catch (IOException ex) {
            System.out.println("i/o-fejl: " + ex.getMessage());
        }
    }

    // hjælper: læs én linje med timeout-håndtering (øvelse 5)
    private static void readOneLineWithTimeout(BufferedReader reader) throws IOException {
        try {
            String response = reader.readLine();
            if (response == null) {
                System.out.println("server lukkede forbindelsen.");
            } else {
                System.out.println("server response: " + response);
            }
        } catch (SocketTimeoutException e) {
            System.out.println("ingen respons inden for 2 sekunder.");
        }
    }
}
