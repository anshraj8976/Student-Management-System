/** Model for a student row. */
public class Student {
    private final int id;
    private final String rollNo, name, email, course, phone;
    private final int semester;

    public Student(int id, String rollNo, String name, String email,
                   String course, int semester, String phone) {
        this.id=id; this.rollNo=rollNo; this.name=name; this.email=email;
        this.course=course; this.semester=semester; this.phone=phone;
    }
    public Student(String rollNo, String name, String email,
                   String course, int semester, String phone) {
        this(0, rollNo, name, email, course, semester, phone);
    }
    public int getId(){return id;}
    public String getRollNo(){return rollNo;}
    public String getName(){return name;}
    public String getEmail(){return email;}
    public String getCourse(){return course;}
    public int getSemester(){return semester;}
    public String getPhone(){return phone;}
}
