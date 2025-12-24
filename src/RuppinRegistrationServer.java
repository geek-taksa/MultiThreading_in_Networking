import java.net.ServerSocket;
import java.net.Socket;

public class RuppinRegistrationServer {
    public static void main(String[] args) throws Exception {
        ClientState clientState = new ClientState();

        try (ServerSocket serverSocket = new ServerSocket(4445)) {
            System.out.println("RuppinRegistrationServer listening on port 4445");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                Protocol protocol = new RuppinRegistrationProtocol(clientState);
                new Thread(new ClientHandler(clientSocket, protocol)).start();
            }
        }
    }
}