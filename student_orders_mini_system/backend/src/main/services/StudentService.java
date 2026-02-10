package services;

import daos.StudentDAO;
import models.Student;
import java.sql.SQLException;
import java.util.List;

public class StudentService {
    
    private final StudentDAO studentDAO = new StudentDAO();

    public int registerStudent(String name, String grade, String school) throws Exception {
        if (name == null || grade == null || school == null) {
            throw new IllegalArgumentException("name, grade, and school are required");
        }
        Student s = new Student(name, grade, school);
        return studentDAO.create(s);
    }

    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.findAll();
    }
}