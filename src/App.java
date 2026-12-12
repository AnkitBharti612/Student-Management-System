import java.util.Scanner;

// Main interactive console application providing both Admin and Student portals
public class App {
    // Default entry point starting with standard System.in
    public void start() {
        start(new Scanner(System.in));
    }

    // Admin Portal: provides full administrative control over the registration system
    public void start(Scanner scanner) {
        RegistrationSystem system = new RegistrationSystem();

        while (true) {
            System.out.println("\n============================================");
            System.out.println("    STUDENT COURSE REGISTRATION SYSTEM      ");
            System.out.println("============================================");
            System.out.println("1. Add Student");
            System.out.println("2. View/Search Students");
            System.out.println("3. Add Course");
            System.out.println("4. View/Search Courses");
            System.out.println("5. Register Student for Course");
            System.out.println("6. View Student Academic Summary");
            System.out.println("7. View Students Registered in a Course");
            System.out.println("8. Delete Student");
            System.out.println("9. Save Data");
            System.out.println("10. LOGOUT");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                // Parse integer choice safely
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        // Option 1: Add a new student record
                        System.out.print("Enter Student ID: ");
                        String id = scanner.nextLine().trim();
                        if (id.isEmpty()) {
                            System.out.println(">> INPUT ERROR: Student ID cannot be empty.");
                            break;
                        }

                        System.out.print("Enter Student Name: ");
                        String name = scanner.nextLine().trim();

                        System.out.print("Enter Department: ");
                        String dept = scanner.nextLine().trim();

                        System.out.print("Enter Semester: ");
                        int sem = Integer.parseInt(scanner.nextLine().trim());

                        Student student = new Student(id, name, dept, sem);

                        System.out.print("Enter completed prerequisite course codes (e.g. C or C;MATH, or leave blank): ");
                        String prereqs = scanner.nextLine().trim();
                        if (!prereqs.isEmpty()) {
                            student.addCompletedPrerequisite(prereqs);
                        }

                        system.addStudent(student);
                        break;

                    case 2:
                        // Option 2: Sub-menu to view, search, or delete students
                        System.out.println("1. View All Students\n2. Search Student by ID\n3. Delete Student by ID");
                        System.out.print("Choice: ");
                        int subChoiceS = Integer.parseInt(scanner.nextLine().trim());

                        if (subChoiceS == 1) {
                            system.displayAllStudents();
                        } else if (subChoiceS == 2) {
                            System.out.print("Enter Student ID: ");
                            Student s = system.searchStudent(scanner.nextLine().trim());
                            if (s != null) {
                                s.displayDetails();
                            } else {
                                System.out.println("Student not found.");
                            }
                        } else if (subChoiceS == 3) {
                            System.out.print("Enter Student ID to delete: ");
                            String delId = scanner.nextLine().trim();
                            system.deleteStudent(delId);
                        } else {
                            System.out.println("Invalid option.");
                        }
                        break;

                    case 3:
                        // Option 3: Add a new course
                        System.out.print("Enter Course Code: ");
                        String code = scanner.nextLine().trim();
                        if (code.isEmpty()) {
                            System.out.println(">> INPUT ERROR: Course Code cannot be empty.");
                            break;
                        }

                        System.out.print("Enter Course Name: ");
                        String cName = scanner.nextLine().trim();

                        System.out.print("Enter Credits: ");
                        int credits = Integer.parseInt(scanner.nextLine().trim());

                        System.out.print("Enter Prerequisite Course Code (type NONE if none): ");
                        String pre = scanner.nextLine().trim();

                        System.out.print("Enter Maximum Seat Capacity: ");
                        int capacity = Integer.parseInt(scanner.nextLine().trim());

                        system.addCourse(new Course(code, cName, credits, pre, capacity));
                        break;

                    case 4:
                        // Option 4: Sub-menu to view all or search course by code
                        System.out.println("1. View All Courses\n2. Search Course by Code");
                        System.out.print("Choice: ");
                        int subChoiceC = Integer.parseInt(scanner.nextLine().trim());

                        if (subChoiceC == 1) {
                            system.displayAllCourses();
                        } else if (subChoiceC == 2) {
                            System.out.print("Enter Course Code: ");
                            Course c = system.searchCourse(scanner.nextLine().trim());
                            if (c != null) {
                                c.displayDetails();
                            } else {
                                System.out.println("Course not found.");
                            }
                        } else {
                            System.out.println("Invalid option.");
                        }
                        break;

                    case 5:
                        // Option 5: Register any student for any course (admin action)
                        System.out.print("Enter Student ID: ");
                        String regStudentId = scanner.nextLine().trim();
                        System.out.print("Enter Course Code: ");
                        String regCourseCode = scanner.nextLine().trim();
                        system.registerStudentForCourse(regStudentId, regCourseCode);
                        break;

                    case 6:
                        // Option 6: View student academic summary report
                        System.out.print("Enter Student ID: ");
                        system.displayStudentSummary(scanner.nextLine().trim());
                        break;

                    case 7:
                        // Option 7: View all students registered in a course
                        System.out.print("Enter Course Code: ");
                        system.displayStudentsInCourse(scanner.nextLine().trim());
                        break;

                    case 8:
                        // Option 8: Delete student by ID
                        System.out.print("Enter Student ID to delete: ");
                        String delStudentId = scanner.nextLine().trim();
                        system.deleteStudent(delStudentId);
                        break;

                    case 9:
                        // Option 9: Save all data to CSV files
                        system.saveAllData();
                        break;

                    case 10:
                        // Option 10: Save and logout back to Main Menu
                        system.saveAllData();
                        System.out.println("Exiting to Main Menu. Goodbye!");
                        return;

                    default:
                        System.out.println("Invalid option. Please choose between 1 and 10.");
                }

            } catch (RegistrationException e) {
                System.out.println(">> REGISTRATION ERROR: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println(">> INPUT ERROR: Expected numeric value.");
            } catch (Exception e) {
                System.out.println(">> UNEXPECTED ERROR: " + e.getMessage());
            }
        }
    }

    // Student Portal: displays dedicated menu for logged-in students
    public void startStudent(Scanner scanner, Student student) {
        RegistrationSystem system = new RegistrationSystem();

        while (true) {
            System.out.println("\n============================================");
            System.out.println("              STUDENT PORTAL                ");
            System.out.println("============================================");
            System.out.println("Welcome, " + student.getName() + " (" + student.getId() + ")");
            System.out.println("Department: " + student.getDepartment() + " | Semester: " + student.getSemester());
            System.out.println("============================================");
            System.out.println("1. View Available Courses");
            System.out.println("2. Register for Course");
            System.out.println("3. View My Registered Courses");
            System.out.println("4. Change Password");
            System.out.println("5. LOGOUT");
            System.out.print("Enter your choice (1-5): ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        // View all available courses
                        system.displayAllCourses();
                        break;
                    case 2:
                        // Register logged-in student for a course
                        System.out.print("Enter Course Code: ");
                        String code = scanner.nextLine().trim();
                        system.registerStudentForCourse(student.getId(), code);
                        break;
                    case 3:
                        // View enrolled courses and academic summary
                        system.displayStudentSummary(student.getId());
                        break;
                    case 4:
                        // Change student password
                        System.out.println("\n--- Change Password Screen ---");
                        System.out.print("Enter old password: ");
                        String oldPass = scanner.nextLine().trim();
                        System.out.print("Enter new password: ");
                        String newPass = scanner.nextLine().trim();
                        Login.changeStudentPassword(student.getId(), oldPass, newPass);
                        break;
                    case 5:
                        // Save data and exit to main menu
                        system.saveAllData();
                        System.out.println("Exiting to Main Menu. Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option. Please choose between 1 and 5.");
                }
            } catch (RegistrationException e) {
                System.out.println(">> REGISTRATION ERROR: " + e.getMessage());
            } catch (Exception e) {
                System.out.println(">> UNEXPECTED ERROR: " + e.getMessage());
            }
        }
    }
}
