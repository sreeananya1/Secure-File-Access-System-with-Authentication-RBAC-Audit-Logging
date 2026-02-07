import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static ArrayList<User> users = new ArrayList<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Secure File Access System ===");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    registerUser(sc);
                    break;

                case 2:
                    loginUser(sc);
                    break;

                case 3:
                    System.out.println("Exiting system. Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // ================= REGISTRATION =================
    private static void registerUser(Scanner sc) {

        System.out.print("Enter username: ");
        String username = sc.nextLine();

        // Check if username already exists
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                System.out.println("Username already exists!");
                return;
            }
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();

        System.out.print("Enter role (ADMIN/USER): ");
        String role = sc.nextLine().toUpperCase();

        String hashedPassword = PasswordUtil.hashPassword(password);

        User newUser = new User(username, hashedPassword, role);
        users.add(newUser);

        System.out.println("User registered successfully!");
        AuditLogger.log("USER REGISTERED - Username: " + username);
    }

    // ================= LOGIN =================
    private static void loginUser(Scanner sc) {

        System.out.print("Enter username: ");
        String username = sc.nextLine();

        User user = null;
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                user = u;
                break;
            }
        }

        if (user == null) {
            System.out.println("User not found!");
            AuditLogger.log("LOGIN FAILED - Unknown user: " + username);
            return;
        }

        System.out.print("Enter password: ");
        String password = sc.nextLine();
        String hashedInput = PasswordUtil.hashPassword(password);

        if (user.getHashedPassword().equals(hashedInput)) {

            user.resetFailedAttempts();
            System.out.println("Login successful!");
            System.out.println("Welcome, " + user.getUsername() + " (" + user.getRole() + ")");

            AuditLogger.log("LOGIN SUCCESS - User: " + user.getUsername());

            fileMenu(sc, user);

        } else {
            user.incrementFailedAttempts();
            System.out.println("Incorrect password!");

            AuditLogger.log("LOGIN FAILED - User: " + username);

            if (user.getFailedAttempts() >= 3) {
                System.out.println("⚠️ Suspicious activity detected! Account may be under attack.");
                AuditLogger.log("SUSPICIOUS LOGIN ATTEMPTS - User: " + username);
            }
        }
    }

    // ================= FILE MENU =================
    private static void fileMenu(Scanner sc, User user) {

        while (true) {
            System.out.println("\n--- File Access Menu ---");
            System.out.println("1. Read File");
            System.out.println("2. Write File");
            System.out.println("3. Logout");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    FileService.readFile(user);
                    break;

                case 2:
                    if (!user.getRole().equals("ADMIN")) {
                        System.out.println("❌ Access Denied: You cannot write to the file.");
                        AuditLogger.log("WRITE DENIED - User: " + user.getUsername());
                        break;
                    }

                    System.out.print("Enter text to write: ");
                    String content = sc.nextLine();
                    FileService.writeFile(user, content);
                    break;

                case 3:
                    System.out.println("Logged out successfully.");
                    AuditLogger.log("LOGOUT - User: " + user.getUsername());
                    return;

                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}
