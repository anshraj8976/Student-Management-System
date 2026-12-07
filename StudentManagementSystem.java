import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Main Swing GUI: add, view, search, update and delete student records. */
public class StudentManagementSystem extends JFrame {
    private final StudentDAO dao=new StudentDAO();
    private final JTextField roll=new JTextField(), name=new JTextField(), email=new JTextField(),
        course=new JTextField(), semester=new JTextField(), phone=new JTextField(), search=new JTextField(14);
    private final DefaultTableModel model=new DefaultTableModel(
        new String[]{"ID","Roll No","Name","Email","Course","Semester","Phone"},0){
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable table=new JTable(model);
    private int selectedId=-1;

    public StudentManagementSystem(){
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050,620); setLocationRelativeTo(null);
        buildUI(); refresh();
    }
    private void buildUI(){
        JPanel root=new JPanel(new BorderLayout(10,10));
        root.setBorder(new EmptyBorder(15,15,15,15)); root.setBackground(new Color(244,247,252));
        setContentPane(root);
        JLabel heading=new JLabel("STUDENT MANAGEMENT SYSTEM");
        heading.setFont(new Font("Arial",Font.BOLD,24)); heading.setForeground(new Color(25,65,115));
        root.add(heading,BorderLayout.NORTH);

        JPanel left=new JPanel(new BorderLayout(5,8)); left.setPreferredSize(new Dimension(330,0));
        JPanel form=new JPanel(new GridLayout(6,2,8,12)); form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        form.add(new JLabel("Roll Number")); form.add(roll);
        form.add(new JLabel("Full Name")); form.add(name);
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Course")); form.add(course);
        form.add(new JLabel("Semester")); form.add(semester);
        form.add(new JLabel("Phone")); form.add(phone);
        left.add(form,BorderLayout.CENTER);
        JPanel actions=new JPanel(new GridLayout(2,2,6,6));
        JButton add=new JButton("Add"), update=new JButton("Update"), delete=new JButton("Delete"), clear=new JButton("Clear");
        actions.add(add); actions.add(update); actions.add(delete); actions.add(clear);
        left.add(actions,BorderLayout.SOUTH); root.add(left,BorderLayout.WEST);

        JPanel right=new JPanel(new BorderLayout(6,8)); right.setBorder(BorderFactory.createTitledBorder("Student Records"));
        JPanel searchBar=new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search")); searchBar.add(search);
        JButton find=new JButton("Search"), showAll=new JButton("Show All");
        searchBar.add(find); searchBar.add(showAll); right.add(searchBar,BorderLayout.NORTH);
        table.setRowHeight(25); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        right.add(new JScrollPane(table),BorderLayout.CENTER); root.add(right,BorderLayout.CENTER);

        add.addActionListener(e->addStudent());
        update.addActionListener(e->updateStudent());
        delete.addActionListener(e->deleteStudent());
        clear.addActionListener(e->clearForm());
        find.addActionListener(e->doSearch());
        showAll.addActionListener(e->{search.setText("");refresh();});
        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting() && table.getSelectedRow()>=0) selectRow();
        });
    }
    private Student formStudent(){
        String r=roll.getText().trim(), n=name.getText().trim(), em=email.getText().trim(),
            co=course.getText().trim(), sem=semester.getText().trim(), ph=phone.getText().trim();
        if(r.isEmpty()||n.isEmpty()||co.isEmpty()||sem.isEmpty()){
            message("Roll number, name, course and semester are required."); return null;
        }
        int sm;
        try{sm=Integer.parseInt(sem); if(sm<1||sm>12) throw new NumberFormatException();}
        catch(NumberFormatException ex){message("Semester must be a number from 1 to 12."); return null;}
        if(!em.isEmpty()&&!em.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")){
            message("Enter a valid email address."); return null;
        }
        return new Student(r,n,em,co,sm,ph);
    }
    private void addStudent(){
        Student s=formStudent(); if(s==null)return;
        try{dao.add(s); message("Student added successfully."); clearForm(); refresh();}
        catch(SQLException ex){dbError(ex);}
    }
    private void updateStudent(){
        if(selectedId<0){message("Select a row from the table first.");return;}
        Student s=formStudent(); if(s==null)return;
        try{dao.update(new Student(selectedId,s.getRollNo(),s.getName(),s.getEmail(),s.getCourse(),s.getSemester(),s.getPhone()));
            message("Student updated successfully."); clearForm(); refresh();}
        catch(SQLException ex){dbError(ex);}
    }
    private void deleteStudent(){
        if(selectedId<0){message("Select a row from the table first.");return;}
        if(JOptionPane.showConfirmDialog(this,"Delete selected student?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{dao.delete(selectedId); message("Student deleted."); clearForm(); refresh();}
        catch(SQLException ex){dbError(ex);}
    }
    private void refresh(){try{showRows(dao.all());}catch(SQLException ex){dbError(ex);}}
    private void doSearch(){
        try{String k=search.getText().trim(); showRows(k.isEmpty()?dao.all():dao.search(k));}
        catch(SQLException ex){dbError(ex);}
    }
    private void showRows(List<Student> rows){
        model.setRowCount(0);
        for(Student s:rows) model.addRow(new Object[]{s.getId(),s.getRollNo(),s.getName(),s.getEmail(),s.getCourse(),s.getSemester(),s.getPhone()});
    }
    private void selectRow(){
        int r=table.getSelectedRow(); selectedId=Integer.parseInt(model.getValueAt(r,0).toString());
        roll.setText(val(r,1)); name.setText(val(r,2)); email.setText(val(r,3));
        course.setText(val(r,4)); semester.setText(val(r,5)); phone.setText(val(r,6));
    }
    private String val(int r,int c){Object v=model.getValueAt(r,c);return v==null?"":v.toString();}
    private void clearForm(){
        selectedId=-1; roll.setText("");name.setText("");email.setText("");
        course.setText("");semester.setText("");phone.setText("");table.clearSelection();
    }
    private void message(String m){JOptionPane.showMessageDialog(this,m);}
    private void dbError(SQLException ex){
        JOptionPane.showMessageDialog(this,"Database error: "+ex.getMessage()
            +"\nCheck MySQL service, DBConnection.java settings and Connector/J driver.",
            "Database Error",JOptionPane.ERROR_MESSAGE);
    }
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->new StudentManagementSystem().setVisible(true));
    }
}
