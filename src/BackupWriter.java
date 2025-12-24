import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BackupWriter {
    public static void backupIfNeeded(ClientState state) throws IOException {
        int size = state.size();
        if (size % 3 != 0) return;

        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String filename = "backup_" + date + ".csv";

        List<Client> clients = state.snapshot();

        try (BufferedWriter w = Files.newBufferedWriter(Path.of(filename))) {
            w.write("username,fullName,email\n");
            for (Client c : clients) {
                w.write(csv(c.getUsername()));
                w.newLine();
            }
        }
    }

    private static String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
