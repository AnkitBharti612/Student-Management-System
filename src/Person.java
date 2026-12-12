// Abstract base class representing a Person in the system
// Implements Displayable interface to enforce displayDetails() implementation
public abstract class Person implements Displayable {
    // Unique identifier of the person (e.g. Student ID)
    private String id;
    // Full name of the person
    private String name;

    // Parameterized constructor to initialize common person attributes
    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getter for ID
    public String getId() {
        return id;
    }

    // Setter for ID
    public void setId(String id) {
        this.id = id;
    }

    // Getter for Name
    public String getName() {
        return name;
    }

    // Setter for Name
    public void setName(String name) {
        this.name = name;
    }

    // Abstract method to return the role of the person (e.g., "Student")
    public abstract String getRole();
}
