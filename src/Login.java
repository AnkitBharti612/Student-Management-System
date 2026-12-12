import java.io.File;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Login {
    // Default admin credentials
    private static String currentUsername = "admin";
    private static String currentPassword = "admin@123";

    // Load admin credentials from credentials.txt
    private static void load() {
        try {
            File file = new File("credentials.txt");
            if (!file.exists()) {
                file = new File("src/credentials.txt");
            }
            if (file.exists()) {
                Scanner fileScanner = new Scanner(file);
                if (fileScanner.hasNextLine()) {
                    currentUsername = fileScanner.nextLine();
                }
                if (fileScanner.hasNextLine()) {
                    currentPassword = fileScanner.nextLine();
                }
                fileScanner.close();
            }
        } catch (Exception e) {
        }
    }

    // Save admin credentials to credentials.txt
    private static void save() {
        try {
            // Write credentials to root folder
            FileWriter writer = new FileWriter("credentials.txt");
            writer.write(currentUsername + "\n" + currentPassword);
            writer.close();

            // Also write to src folder if it exists
            if (new File("src").isDirectory()) {
                FileWriter srcWriter = new FileWriter("src/credentials.txt");
                srcWriter.write(currentUsername + "\n" + currentPassword);
                srcWriter.close();
            }
        } catch (Exception e) {
        }
    }

    // Admin login overloaded method
    public static boolean login(String username, String password) {
        return login(null, username, password);
    }

    // Admin login method with Scanner to start the admin application
    public static boolean login(Scanner scanner, String username, String password) {
        load();
        if (username.equals(currentUsername) && password.equals(currentPassword)) {
            System.out.println("\nLogin Successful! Welcome, " + username);
            App app = new App();
            if (scanner != null) {
                app.start(scanner);
            } else {
                app.start();
            }
            return true;
        } else {
            System.out.println("\nLogin Failed: Invalid username or password!");
            return false;
        }
    }

    // Change admin password and save to file
    public static boolean changePassword(String username, String oldPassword, String newPassword) {
        load();
        if (username.equals(currentUsername) && oldPassword.equals(currentPassword)) {
            if (newPassword != null && !newPassword.isEmpty()) {
                currentPassword = newPassword;
                save();
                System.out.println("\nPassword successfully changed! Please login with your new password.");
                return true;
            } else {
                System.out.println("\nError: Invalid new password.");
                return false;
            }
        } else {
            System.out.println("\nError: Invalid username or old password.");
            return false;
        }
    }

    // Student login: verifies student existence and password, then opens Student Portal
    public static boolean studentLogin(Scanner scanner, String studentId, String password) {
        RegistrationSystem system = new RegistrationSystem();
        Student student = system.searchStudent(studentId);

        // Check if student exists in student records
        if (student == null) {
            System.out.println("\nLogin Failed: Student ID '" + studentId + "' not found!");
            return false;
        }

        // Check if password matches (default is 1234 or studentId)
        String savedPassword = getStudentPassword(studentId);
        boolean isValid = savedPassword.equals("1234")
                ? (password.equals("1234") || password.equalsIgnoreCase(studentId))
                : password.equals(savedPassword);

        if (!isValid) {
            System.out.println("\nLogin Failed: Invalid password!");
            return false;
        }

        System.out.println("\nLogin Successful! Welcome, " + student.getName());
        App app = new App();
        app.startStudent(scanner, student);
        return true;
    }

    // Change student password and permanently save it
    public static boolean changeStudentPassword(String studentId, String oldPassword, String newPassword) {
        RegistrationSystem system = new RegistrationSystem();
        Student student = system.searchStudent(studentId);

        // Validate student exists
        if (student == null) {
            System.out.println("\nError: Student ID '" + studentId + "' not found.");
            return false;
        }

        // Validate old password
        String current = getStudentPassword(studentId);
        boolean isOldValid = current.equals("1234")
                ? (oldPassword.equals("1234") || oldPassword.equalsIgnoreCase(studentId))
                : oldPassword.equals(current);

        if (!isOldValid) {
            System.out.println("\nError: Invalid old password.");
            return false;
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            System.out.println("\nError: Invalid new password.");
            return false;
        }

        // Save new password permanently to file
        saveStudentPassword(studentId.trim().toUpperCase(), newPassword.trim());
        System.out.println("\nPassword successfully changed! Please login with your new password.");
        return true;
    }

    // Read student password from student_passwords.txt (defaults to 1234 if not set)
    public static String getStudentPassword(String studentId) {
        try {
            File file = new File("student_passwords.txt");
            if (!file.exists()) {
                file = new File("src/student_passwords.txt");
            }
            if (file.exists()) {
                Scanner fileScanner = new Scanner(file);
                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine().trim();
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2 && parts[0].equalsIgnoreCase(studentId.trim())) {
                        fileScanner.close();
                        return parts[1].trim();
                    }
                }
                fileScanner.close();
            }
        } catch (Exception e) {
        }
        return "1234";
    }

    // Save all student passwords to student_passwords.txt
    private static void saveStudentPassword(String studentId, String newPassword) {
        try {
            Map<String, String> map = new HashMap<>();
            File file = new File("student_passwords.txt");
            if (!file.exists()) {
                file = new File("src/student_passwords.txt");
            }
            if (file.exists()) {
                Scanner s = new Scanner(file);
                while (s.hasNextLine()) {
                    String line = s.nextLine().trim();
                    String[] parts = line.split(":", 2);
                    if (parts.length == 2) {
                        map.put(parts[0].toUpperCase(), parts[1].trim());
                    }
                }
                s.close();
            }

            // Put updated password for this student
            map.put(studentId.toUpperCase(), newPassword);

            // Save to root directory
            FileWriter writer = new FileWriter("student_passwords.txt");
            for (String id : map.keySet()) {
                writer.write(id + ":" + map.get(id) + "\n");
            }
            writer.close();

            // Save to src directory if present
            if (new File("src").isDirectory()) {
                FileWriter srcWriter = new FileWriter("src/student_passwords.txt");
                for (String id : map.keySet()) {
                    srcWriter.write(id + ":" + map.get(id) + "\n");
                }
                srcWriter.close();
            }
        } catch (Exception e) {
        }
    }
}
