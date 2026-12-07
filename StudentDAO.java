import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Keeps SQL/database operations separate from the Swing interface. */
public class StudentDAO {
    private Student read(ResultSet r) throws SQLException {
        return new Student(r.getInt("student_id"), r.getString("roll_no"),
            r.getString("full_name"), r.getString("email"), r.getString("course"),
            r.getInt("semester"), r.getString("phone"));
    }
    private void fill(PreparedStatement p, Student s) throws SQLException {
        p.setString(1,s.getRollNo()); p.setString(2,s.getName());
        p.setString(3,s.getEmail()); p.setString(4,s.getCourse());
        p.setInt(5,s.getSemester()); p.setString(6,s.getPhone());
    }
    public void add(Student s) throws SQLException {
        String q="INSERT INTO students(roll_no,full_name,email,course,semester,phone) VALUES(?,?,?,?,?,?)";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(q)){
            fill(p,s); p.executeUpdate();
        }
    }
    public List<Student> all() throws SQLException {
        List<Student> list=new ArrayList<Student>();
        try(Connection c=DBConnection.getConnection();
            PreparedStatement p=c.prepareStatement("SELECT * FROM students ORDER BY student_id DESC");
            ResultSet r=p.executeQuery()){
            while(r.next()) list.add(read(r));
        }
        return list;
    }
    public List<Student> search(String key) throws SQLException {
        List<Student> list=new ArrayList<Student>();
        String q="SELECT * FROM students WHERE roll_no LIKE ? OR full_name LIKE ? OR email LIKE ? OR course LIKE ? ORDER BY student_id DESC";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(q)){
            String k="%"+key+"%";
            for(int i=1;i<=4;i++) p.setString(i,k);
            try(ResultSet r=p.executeQuery()){while(r.next()) list.add(read(r));}
        }
        return list;
    }
    public void update(Student s) throws SQLException {
        String q="UPDATE students SET roll_no=?,full_name=?,email=?,course=?,semester=?,phone=? WHERE student_id=?";
        try(Connection c=DBConnection.getConnection(); PreparedStatement p=c.prepareStatement(q)){
            fill(p,s); p.setInt(7,s.getId());
            if(p.executeUpdate()==0) throw new SQLException("Student record not found.");
        }
    }
    public void delete(int id) throws SQLException {
        try(Connection c=DBConnection.getConnection();
            PreparedStatement p=c.prepareStatement("DELETE FROM students WHERE student_id=?")){
            p.setInt(1,id);
            if(p.executeUpdate()==0) throw new SQLException("Student record not found.");
        }
    }
}
