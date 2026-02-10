package daos;

import models.Student;
import utils.DB; 

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public int create(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, grade, school) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DB.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, s.getName());
            ps.setString(2, s.getGrade());
            ps.setString(3, s.getSchool());
            ps.executeUpdate();
            
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return -1;
        } finally {
            DB.close(rs);
            DB.close(ps);
            DB.close(conn);
        }
    }

    public List<Student> findAll() throws SQLException {
        String sql = "SELECT id, name, grade, school, created_at FROM students ORDER BY name ASC";
        List<Student> list = new ArrayList<>();
        
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DB.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                Student s = new Student(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("grade"),
                    rs.getString("school"),
                    rs.getTimestamp("created_at").toString()
                );
                list.add(s);
            }
        } finally {
            DB.close(rs);
            DB.close(ps);
            DB.close(conn);
        }
        return list;
    }
}