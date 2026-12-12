import java.util.ArrayList;
import java.util.List;

// Course class representing an academic course in the university system
// Implements Displayable to show course details
public class Course implements Displayable {
    private String courseCode;               // Unique course code (e.g., ITT201)
    private String courseName;               // Name of the course (e.g., Data Structure)
    private int credits;                     // Credit value of the course (typically 1-3)
    private String prerequisiteCode;         // Required prerequisite course code (or "NONE")
    private int maxCapacity;                 // Maximum number of students allowed to enroll
    private List<String> enrolledStudentIds; // List of student IDs currently registered

    // Constructor to initialize a Course object
    public Course(String courseCode, String courseName, int credits, String prerequisiteCode, int maxCapacity) {
        this.courseCode = (courseCode != null) ? courseCode.trim().toUpperCase() : "";
        this.courseName = (courseName != null) ? courseName.trim() : "";
        this.credits = credits;
        this.prerequisiteCode = (prerequisiteCode == null || prerequisiteCode.trim().isEmpty()) 
                                ? "NONE" : prerequisiteCode.trim().toUpperCase();
        this.maxCapacity = maxCapacity;
        this.enrolledStudentIds = new ArrayList<>();
    }

    // Returns the unique course code
    public String getCourseCode() {
        return courseCode;
    }

    // Returns the course title/name
    public String getCourseName() {
        return courseName;
    }

    // Returns the number of credits for this course
    public int getCredits() {
        return credits;
    }

    // Returns the prerequisite code required to take this course
    public String getPrerequisiteCode() {
        return prerequisiteCode;
    }

    // Returns maximum seating capacity
    public int getMaxCapacity() {
        return maxCapacity;
    }

    // Returns list of student IDs enrolled in this course
    public List<String> getEnrolledStudentIds() {
        return enrolledStudentIds;
    }

    // Returns the current enrollment count
    public int getCurrentEnrollment() {
        return enrolledStudentIds.size();
    }

    // Checks if there are available seats in the course
    public boolean hasAvailableSeats() {
        return enrolledStudentIds.size() < maxCapacity;
    }

    // Enrolls a student if seats are available and student is not already enrolled
    public boolean enrollStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return false;
        }
        String sid = studentId.trim();
        if (hasAvailableSeats() && !enrolledStudentIds.contains(sid)) {
            enrolledStudentIds.add(sid);
            return true;
        }
        return false;
    }

    // Unenrolls/drops a student from this course
    public boolean unenrollStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return false;
        }
        String sid = studentId.trim();
        for (int i = 0; i < enrolledStudentIds.size(); i++) {
            if (enrolledStudentIds.get(i).equalsIgnoreCase(sid)) {
                enrolledStudentIds.remove(i);
                return true;
            }
        }
        return false;
    }

    // Displays formatted details of the course
    @Override
    public void displayDetails() {
        System.out.println("----------------------------------------");
        System.out.println("Course Code  : " + courseCode);
        System.out.println("Course Name  : " + courseName);
        System.out.println("Credits      : " + credits);
        System.out.println("Prerequisite : " + prerequisiteCode);
        System.out.println("Seats        : " + enrolledStudentIds.size() + " / " + maxCapacity);
        System.out.println("----------------------------------------");
    }
}
