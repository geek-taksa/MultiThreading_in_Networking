import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class KnockKnockServer {
    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(4444)) {
            System.out.println("KnockKnockServer listening on port 4444");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                Protocol protocol = new KnockKnockProtocol();     // IMPORTANT: one protocol per client
                new Thread(new ClientHandler(clientSocket, protocol)).start();
            }
        }
    }
}

