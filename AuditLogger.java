import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class AuditLogger {

    private static final String LOG_FILE = "audit.log";

    public static void log(String message) {
        try {
            FileWriter fw = new FileWriter(LOG_FILE, true);
            fw.write(LocalDateTime.now() + " : " + message + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Logging failed.");
        }
    }
}
