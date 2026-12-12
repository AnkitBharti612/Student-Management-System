import java.util.ArrayList;
import java.util.List;

// Student class inheriting common person attributes from Person
public class Student extends Person {
    private String department;                  // Academic department (e.g., IT)
    private int semester;                       // Current semester (e.g., 3)
    private List<String> registeredCourseCodes; // List of courses currently enrolled
    private List<String> completedPrerequisites;// List of completed prerequisite subjects
    private int totalRegisteredCredits;         // Total credits accumulated in current semester

    // Constructor to initialize a Student
    public Student(String id, String name, String department, int semester) {
        super(id, name);
        this.department = department;
        this.semester = semester;
        this.registeredCourseCodes = new ArrayList<>();
        this.completedPrerequisites = new ArrayList<>();
        this.totalRegisteredCredits = 0;
    }

    // Returns department name
    public String getDepartment() {
        return department;
    }

    // Returns current semester number
    public int getSemester() {
        return semester;
    }

    // Returns total credits enrolled by the student
    public int getTotalRegisteredCredits() {
        return totalRegisteredCredits;
    }

    // Returns list of registered course codes
    public List<String> getRegisteredCourseCodes() {
        return registeredCourseCodes;
    }

    // Returns list of completed prerequisites
    public List<String> getCompletedPrerequisites() {
        return completedPrerequisites;
    }

    // Adds a completed prerequisite subject to the student
    public void addCompletedPrerequisite(String courseCode) {
        if (courseCode != null && !courseCode.trim().isEmpty()) {
            String[] codes = courseCode.split(";");
            for (String c : codes) {
                String clean = c.trim().toUpperCase();
                if (!clean.isEmpty() && !clean.equalsIgnoreCase("NONE") && !completedPrerequisites.contains(clean)) {
                    completedPrerequisites.add(clean);
                }
            }
        }
    }

    // Checks if the student has completed the required prerequisite
    public boolean hasCompletedPrerequisite(String prerequisiteCode) {
        if (prerequisiteCode == null || prerequisiteCode.trim().isEmpty() || prerequisiteCode.equalsIgnoreCase("NONE")) {
            return true;
        }
        return completedPrerequisites.contains(prerequisiteCode.trim().toUpperCase());
    }

    // Registers a course and updates total registered credits
    public void registerCourse(String courseCode, int credits) {
        if (courseCode != null) {
            String code = courseCode.trim().toUpperCase();
            if (!registeredCourseCodes.contains(code)) {
                registeredCourseCodes.add(code);
                totalRegisteredCredits += credits;
            }
        }
    }

    // Polymorphic implementation of Person's getRole() method
    @Override
    public String getRole() {
        return "Student";
    }

    // Polymorphic implementation to display complete student profile
    @Override
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("ID                 : " + getId());
        System.out.println("Name               : " + getName());
        System.out.println("Department         : " + department);
        System.out.println("Semester           : " + semester);
        System.out.println("Registered Courses : " + (registeredCourseCodes.isEmpty() ? "None" : registeredCourseCodes));
        System.out.println("Total Credits      : " + totalRegisteredCredits + " / 20");
        System.out.println("Completed Prereqs  : " + (completedPrerequisites.isEmpty() ? "None" : String.join(", ", completedPrerequisites)));
        System.out.println("----------------------------------------");
    }
}
