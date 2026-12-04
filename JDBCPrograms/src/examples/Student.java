package examples;

/** Simple model (POJO) for a student record. */
public class Student {
    private int id;
    private String name;
    private String email;
    private int age;
    private String course;
    private double marks;

    public Student() {
    }

    public Student(String name, String email, int age, String course, double marks) {
        this.name = name;
        this.email = email;
        this.age = age;
        this.course = course;
        this.marks = marks;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", name='" + name + "', email='" + email
                + "', age=" + age + ", course='" + course + "', marks=" + marks + "}";
    }
}
