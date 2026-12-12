import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

// Utility class responsible for saving and loading CSV data files
public class FileManager {
    private static final String STUDENTS_FILE = "students.csv";
    private static final String COURSES_FILE = "courses.csv";
    private static final String REGISTRATIONS_FILE = "registrations.csv";

    // Helper method to find existing CSV file in root directory or src folder
    private static File getReadFile(String fileName) {
        File f = new File(fileName);
        if (f.exists() && f.length() > 0) {
            return f;
        }
        File inSrc = new File("src", fileName);
        if (inSrc.exists() && inSrc.length() > 0) {
            return inSrc;
        }
        return f;
    }

    // Persists all students, courses, and registrations to CSV
    public static void saveAll(Map<String, Student> students, Map<String, Course> courses) {
        saveStudents(students);
        saveCourses(courses);
        saveRegistrations(students);
        System.out.println(">> Data successfully persisted to CSV files.");
    }

    // Helper method to write content to a file
    private static void writeToFile(File file, String content) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.print(content);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    // Saves student map data into students.csv
    private static void saveStudents(Map<String, Student> students) {
        StringBuilder sb = new StringBuilder();
        for (Student s : students.values()) {
            String prereqs = String.join(";", s.getCompletedPrerequisites());
            sb.append(s.getId()).append(",")
              .append(s.getName()).append(",")
              .append(s.getDepartment()).append(",")
              .append(s.getSemester()).append(",")
              .append(prereqs).append("\n");
        }
        writeToFile(new File(STUDENTS_FILE), sb.toString());
        if (new File("src").isDirectory()) {
            writeToFile(new File("src", STUDENTS_FILE), sb.toString());
        }
    }

    // Saves course map data into courses.csv
    private static void saveCourses(Map<String, Course> courses) {
        StringBuilder sb = new StringBuilder();
        for (Course c : courses.values()) {
            sb.append(c.getCourseCode()).append(",")
              .append(c.getCourseName()).append(",")
              .append(c.getCredits()).append(",")
              .append(c.getPrerequisiteCode()).append(",")
              .append(c.getMaxCapacity()).append("\n");
        }
        writeToFile(new File(COURSES_FILE), sb.toString());
        if (new File("src").isDirectory()) {
            writeToFile(new File("src", COURSES_FILE), sb.toString());
        }
    }

    // Saves student course enrollments into registrations.csv
    private static void saveRegistrations(Map<String, Student> students) {
        StringBuilder sb = new StringBuilder();
        for (Student s : students.values()) {
            for (String code : s.getRegisteredCourseCodes()) {
                sb.append(s.getId()).append(",").append(code).append("\n");
            }
        }
        writeToFile(new File(REGISTRATIONS_FILE), sb.toString());
        if (new File("src").isDirectory()) {
            writeToFile(new File("src", REGISTRATIONS_FILE), sb.toString());
        }
    }

    // Loads all data (students, courses, registrations) into their respective maps
    public static void loadAll(Map<String, Student> students, Map<String, Course> courses) {
        loadStudents(students);
        loadCourses(courses);
        loadRegistrations(students, courses);
    }

    // Reads students.csv and populates the students map
    private static void loadStudents(Map<String, Student> students) {
        File file = getReadFile(STUDENTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    Student s = new Student(parts[0].trim(), parts[1].trim(), parts[2].trim(), Integer.parseInt(parts[3].trim()));
                    if (parts.length >= 5 && !parts[4].trim().isEmpty()) {
                        String[] prereqs = parts[4].split(";");
                        for (String p : prereqs) {
                            if (!p.trim().isEmpty()) {
                                s.addCompletedPrerequisite(p.trim());
                            }
                        }
                    }
                    students.put(s.getId().toUpperCase(), s);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading students: " + e.getMessage());
        }
    }

    // Reads courses.csv and populates the courses map
    private static void loadCourses(Map<String, Course> courses) {
        File file = getReadFile(COURSES_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) {
                    Course c = new Course(parts[0].trim(), parts[1].trim(), Integer.parseInt(parts[2].trim()), parts[3].trim(), Integer.parseInt(parts[4].trim()));
                    courses.put(c.getCourseCode(), c);
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading courses: " + e.getMessage());
        }
    }

    // Reads registrations.csv and links enrolled courses to students
    private static void loadRegistrations(Map<String, Student> students, Map<String, Course> courses) {
        File file = getReadFile(REGISTRATIONS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length >= 2) {
                    String studentId = parts[0].trim().toUpperCase();
                    String courseCode = parts[1].trim().toUpperCase();

                    Student student = students.get(studentId);
                    Course course = courses.get(courseCode);

                    if (student != null && course != null) {
                        student.registerCourse(course.getCourseCode(), course.getCredits());
                        course.enrollStudent(student.getId());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading registrations: " + e.getMessage());
        }
    }
}
