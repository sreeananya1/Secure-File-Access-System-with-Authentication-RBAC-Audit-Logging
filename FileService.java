import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class FileService {

    public static void readFile(User user) {
        AuditLogger.log("FILE READ - User: " + user.getUsername());

        if (!user.getRole().equals("ADMIN") && !user.getRole().equals("USER")) {
            System.out.println("Invalid role!");
            return;
        }

        File file = new File("secure_data.txt");

        try {
            if (!file.exists()) {
                System.out.println("File does not exist.");
                return;
            }

            Scanner sc = new Scanner(file);
            System.out.println("\n--- File Content ---");
            while (sc.hasNextLine()) {
                System.out.println(sc.nextLine());
            }
            sc.close();

        } catch (IOException e) {
            System.out.println("Error reading file.");
        }
    }

    public static void writeFile(User user, String content) {

        if (!user.getRole().equals("ADMIN")) {
            System.out.println("❌ Access Denied: Only ADMIN can write to file.");
            AuditLogger.log("WRITE DENIED - User: " + user.getUsername());
            return;
        }

        try {
            FileWriter fw = new FileWriter("secure_data.txt", true);
            fw.write(content + "\n");
            fw.close();
            System.out.println("✅ Data written successfully.");
            AuditLogger.log("FILE WRITE - User: " + user.getUsername());


        } catch (IOException e) {
            System.out.println("Error writing to file.");
        }
    }
}
