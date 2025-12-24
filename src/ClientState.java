import java.util.ArrayList;
import java.util.List;

public class ClientState {
    private final List<Client> clients = new ArrayList<>();

    public synchronized boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    public synchronized Client findByUsername(String username) {
        for (Client c : clients) {
            if (c.getUsername().equalsIgnoreCase(username)) return c;
        }
        return null;
    }

    public synchronized Client authenticate(String username, String password) {
        Client c = findByUsername(username);
        if (c == null) return null;
        return c.getPassword().equals(password) ? c : null;
    }

    public synchronized boolean addClient(Client client) {
        if (usernameExists(client.getUsername())) return false;
        clients.add(client);
        return true;
    }

    public synchronized boolean changeUsername(Client client, String newUsername) {
        if (usernameExists(newUsername)) return false;
        client.setUsername(newUsername);
        return true;
    }

    public synchronized int size() {
        return clients.size();
    }

    public synchronized List<Client> snapshot() {
        return new ArrayList<>(clients);
    }
}
