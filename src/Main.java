import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int choice;

        // Main menu loop: runs until the user chooses Exit (5)
        do {
            System.out.println("\n===========================");
            System.out.println("   --- MENU SYSTEM ---");
            System.out.println("===========================");
            System.out.println("1. Admin Login");
            System.out.println("2. Student Login");
            System.out.println("3. Change Admin Password");
            System.out.println("4. Change Student Password");
            System.out.println("5. Exit");
            System.out.print("Enter your choice (1-5): ");

            choice = scanner.nextInt();
            scanner.nextLine(); // Clear buffer

            // Handle user choice using switch-case
            switch (choice) {
                case 1:
                    // Admin Login Screen
                    System.out.println("\n--- Admin Login Screen ---");
                    System.out.print("Enter username: ");
                    String loginUser = scanner.nextLine();
                    System.out.print("Enter password: ");
                    String loginPass = scanner.nextLine();

                    Login.login(scanner, loginUser, loginPass);
                    break;

                case 2:
                    // Student Login Screen
                    System.out.println("\n--- Student Login Screen ---");
                    System.out.print("Enter Student ID: ");
                    String stId = scanner.nextLine().trim();
                    System.out.print("Enter password: ");
                    String stPass = scanner.nextLine().trim();

                    Login.studentLogin(scanner, stId, stPass);
                    break;

                case 3:
                    // Change Admin Password Screen
                    System.out.println("\n--- Change Admin Password Screen ---");
                    System.out.print("Enter username: ");
                    String chUser = scanner.nextLine();
                    System.out.print("Enter old password: ");
                    String oldPass = scanner.nextLine();
                    System.out.print("Enter new password: ");
                    String newPass = scanner.nextLine();

                    Login.changePassword(chUser, oldPass, newPass);
                    break;

                case 4:
                    // Change Student Password Screen
                    System.out.println("\n--- Change Student Password Screen ---");
                    System.out.print("Enter Student ID: ");
                    String stuId = scanner.nextLine().trim();
                    System.out.print("Enter old password: ");
                    String oldStuPass = scanner.nextLine().trim();
                    System.out.print("Enter new password: ");
                    String newStuPass = scanner.nextLine().trim();

                    Login.changeStudentPassword(stuId, oldStuPass, newStuPass);
                    break;

                case 5:
                    // Exit the program
                    System.out.println("\nExiting program. Thank you!");
                    break;

                default:
                    // Invalid input message
                    System.out.println("\nInvalid choice! Please choose 1, 2, 3, 4, or 5.");
            }

        } while (choice != 5);

        scanner.close();
    }
}
