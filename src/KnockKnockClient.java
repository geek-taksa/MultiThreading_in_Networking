import java.io.*;
import java.net.*;

public class KnockKnockClient {
    public static void main(String[] args) throws IOException {

        String host = "127.0.0.1";
        int port = 4444; // default = KnockKnock

        // If you run: java KnockKnockClient 4445  -> connects to registration server
        if (args.length >= 1) {
            port = Integer.parseInt(args[0]);
        }

        boolean smartMode = (port == 4445); // registration needs smart prompts

        try (
                Socket socket = new Socket(host, port);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))
        ) {
            System.out.println("Connected to " + host + ":" + port);

            String fromServer;
            while ((fromServer = in.readLine()) != null) {
                System.out.println("Server: " + fromServer);

                boolean shouldAskUser =
                        !smartMode                 // KnockKnock (4444): always ask user input
                                || needsUserInput(fromServer); // Registration (4445): only if prompt

                if (shouldAskUser) {
                    String fromUser = stdIn.readLine();
                    if (fromUser == null) break;
                    System.out.println("Client: " + fromUser);
                    out.println(fromUser);
                }

                // Stop nicely when server indicates final message
                String low = fromServer.trim().toLowerCase();
                if (low.equals("bye.") ||
                        low.equals("goodbye.") ||
                        low.equals("registration complete.") ||
                        low.equals("thanks. your information has been updated.")) {
                    break;
                }
            }
        }
    }

    private static boolean needsUserInput(String serverLine) {
        if (serverLine == null) return false;

        String trimmed = serverLine.trim();
        String low = trimmed.toLowerCase();

        return trimmed.endsWith(":")
                || trimmed.endsWith("?")
                || low.contains("(yes/no)")
                || low.contains("(y/n)")
                || low.contains("(student/teacher/other)");
    }
}

