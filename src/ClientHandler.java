import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final Protocol protocol;

    public ClientHandler(Socket socket, Protocol protocol) {
        this.socket = socket;
        this.protocol = protocol;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            send(out, protocol.processInput(null));

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equals("q")) break;

                String output = protocol.processInput(inputLine);
                send(out, output);

                if (protocol.shouldClose()) break;
            }
        } catch (IOException e) {
            System.out.println("Client disconnected/error: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
        }
    }

    private void send(PrintWriter out, String output) {
        if (output == null) return;
        String[] lines = output.split("\\R"); // split by any newline
        for (String line : lines) out.println(line);
    }
}
