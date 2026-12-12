import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Core business logic controller managing students, courses, and registrations
public class RegistrationSystem {
    private Map<String, Student> studentMap; // In-memory map of student ID to Student object
    private Map<String, Course> courseMap;   // In-memory map of course code to Course object

    // Constructor: initializes data structures and loads persisted data from CSV files
    public RegistrationSystem() {
        this.studentMap = new HashMap<>();
        this.courseMap = new HashMap<>();
        FileManager.loadAll(studentMap, courseMap);
    }

    // Adds a new student after validating non-null, non-empty ID, and uniqueness
    public void addStudent(Student student) throws RegistrationException {
        if (student == null) {
            throw new RegistrationException("Invalid student: Student cannot be null.");
        }
        if (student.getId() == null || student.getId().trim().isEmpty()) {
            throw new RegistrationException("Invalid Student ID: ID cannot be empty.");
        }
        String key = student.getId().trim().toUpperCase();
        if (studentMap.containsKey(key)) {
            throw new RegistrationException("Duplicate ID: Student ID '" + student.getId() + "' already exists.");
        }
        studentMap.put(key, student);
        System.out.println(">> Student added successfully.");
    }

    // Deletes a student by ID and unenrolls them from all registered courses
    public void deleteStudent(String studentId) throws RegistrationException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new RegistrationException("Delete Failed: Student ID cannot be empty.");
        }
        String sid = studentId.trim().toUpperCase();
        Student student = studentMap.get(sid);
        if (student == null) {
            throw new RegistrationException("Delete Failed: Student ID '" + studentId.trim() + "' not found.");
        }

        // Unenroll student from each course they were enrolled in
        for (String courseCode : student.getRegisteredCourseCodes()) {
            Course course = courseMap.get(courseCode.toUpperCase());
            if (course != null) {
                course.unenrollStudent(student.getId());
            }
        }

        // Remove student from map
        studentMap.remove(sid);
        System.out.println(">> Student '" + student.getId() + "' (" + student.getName() + ") has been deleted successfully.");
    }

    // Adds a new course after validating code and checking duplicates
    public void addCourse(Course course) throws RegistrationException {
        if (course == null) {
            throw new RegistrationException("Invalid course: Course cannot be null.");
        }
        if (course.getCourseCode() == null || course.getCourseCode().trim().isEmpty()) {
            throw new RegistrationException("Invalid Course Code: Course code cannot be empty.");
        }
        String key = course.getCourseCode().trim().toUpperCase();
        if (courseMap.containsKey(key)) {
            throw new RegistrationException("Duplicate Course: Course code '" + course.getCourseCode() + "' already exists.");
        }
        courseMap.put(key, course);
        System.out.println(">> Course added successfully.");
    }

    // Registers a student for a course after validating all academic and capacity rules
    public void registerStudentForCourse(String studentId, String courseCode) throws RegistrationException {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new RegistrationException("Registration Failed: Student ID cannot be empty.");
        }
        if (courseCode == null || courseCode.trim().isEmpty()) {
            throw new RegistrationException("Registration Failed: Course code cannot be empty.");
        }

        Student student = studentMap.get(studentId.trim().toUpperCase());
        if (student == null) {
            throw new RegistrationException("Registration Failed: Student ID '" + studentId.trim() + "' not found.");
        }

        Course course = courseMap.get(courseCode.trim().toUpperCase());
        if (course == null) {
            throw new RegistrationException("Registration Failed: Course code '" + courseCode.trim() + "' not found.");
        }

        // Rule 1: Check if already registered
        if (student.getRegisteredCourseCodes().contains(course.getCourseCode())) {
            throw new RegistrationException("Registration Failed: Student is already registered in " + course.getCourseCode() + ".");
        }

        // Rule 2: Check prerequisite
        if (!student.hasCompletedPrerequisite(course.getPrerequisiteCode())) {
            throw new RegistrationException("Registration Failed: Prerequisite " + course.getPrerequisiteCode() + " not completed.");
        }

        // Rule 3: Check 20-credit maximum semester limit
        if (student.getTotalRegisteredCredits() + course.getCredits() > 20) {
            throw new RegistrationException("Registration Failed: Exceeds 20-credit limit. Current: " 
                + student.getTotalRegisteredCredits() + ", Course: " + course.getCredits() 
                + ", Maximum: 20.");
        }

        // Rule 4: Check seat availability
        if (!course.hasAvailableSeats()) {
            throw new RegistrationException("Registration Failed: Course " + course.getCourseCode() + " is full (Capacity: " + course.getMaxCapacity() + ").");
        }

        // Apply registration
        student.registerCourse(course.getCourseCode(), course.getCredits());
        course.enrollStudent(student.getId());
        System.out.println(">> Successfully registered " + student.getName() + " for " + course.getCourseCode() + " (" + course.getCourseName() + ").");
    }

    // Displays academic report of a student including registered courses, credits, and prerequisites
    public void displayStudentSummary(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            System.out.println("Student ID cannot be empty.");
            return;
        }

        Student student = studentMap.get(studentId.trim().toUpperCase());
        if (student == null) {
            System.out.println("Student ID not found.");
            return;
        }

        System.out.println("\n================ STUDENT ACADEMIC SUMMARY ================");
        System.out.println("Student ID       : " + student.getId());
        System.out.println("Student Name     : " + student.getName());
        System.out.println("Department       : " + student.getDepartment());
        System.out.println("Semester         : " + student.getSemester());
        System.out.println("---------------------------------------------------------");
        System.out.println("Enrolled Courses :");

        if (student.getRegisteredCourseCodes().isEmpty()) {
            System.out.println("   No courses registered.");
        } else {
            for (String code : student.getRegisteredCourseCodes()) {
                Course c = courseMap.get(code.toUpperCase());
                int creds = (c != null) ? c.getCredits() : 0;
                String name = (c != null) ? c.getCourseName() : "Unknown";
                System.out.printf("   - %-8s %-25s (%d credits)\n", code, name, creds);
            }
        }

        int registered = student.getTotalRegisteredCredits();
        int remaining = 20 - registered;
        System.out.println("---------------------------------------------------------");
        System.out.println("Total Credits Registered : " + registered);
        System.out.println("Remaining Credit Allowance: " + remaining);
        System.out.println("Completed Prerequisites  : " + (student.getCompletedPrerequisites().isEmpty() ? "None" : String.join(", ", student.getCompletedPrerequisites())));
        System.out.println("=========================================================");
    }

    // Displays all students enrolled in a specific course
    public void displayStudentsInCourse(String courseCode) {
        if (courseCode == null || courseCode.trim().isEmpty()) {
            System.out.println("Course code cannot be empty.");
            return;
        }

        Course course = courseMap.get(courseCode.trim().toUpperCase());
        if (course == null) {
            System.out.println("Course code not found.");
            return;
        }

        System.out.println("\nStudents registered in " + course.getCourseCode() + " (" + course.getCourseName() + "):");
        List<String> enrolled = course.getEnrolledStudentIds();
        if (enrolled.isEmpty()) {
            System.out.println("No students enrolled.");
        } else {
            for (String sid : enrolled) {
                Student s = studentMap.get(sid.toUpperCase());
                if (s != null) {
                    System.out.println("- " + s.getId() + " : " + s.getName() + " (" + s.getDepartment() + ")");
                }
            }
        }
    }

    // Displays all students in the system
    public void displayAllStudents() {
        if (studentMap.isEmpty()) {
            System.out.println("No students available.");
            return;
        }
        for (Student s : studentMap.values()) {
            s.displayDetails();
        }
    }

    // Displays all courses in the system
    public void displayAllCourses() {
        if (courseMap.isEmpty()) {
            System.out.println("No courses available.");
            return;
        }
        for (Course c : courseMap.values()) {
            c.displayDetails();
        }
    }

    // Searches for a student by ID
    public Student searchStudent(String id) {
        if (id == null) return null;
        return studentMap.get(id.trim().toUpperCase());
    }

    // Searches for a course by course code
    public Course searchCourse(String code) {
        if (code == null) return null;
        return courseMap.get(code.trim().toUpperCase());
    }

    // Persists all current data to CSV files
    public void saveAllData() {
        FileManager.saveAll(studentMap, courseMap);
    }
}
