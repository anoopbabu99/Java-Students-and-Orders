package daos;

import models.Order;
import utils.DB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public int create(Order o) throws SQLException {
        String sql = "INSERT INTO orders (student_id, total, status) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DB.getConnection();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, o.getStudentId());
            ps.setDouble(2, o.getTotal());
            ps.setString(3, o.getStatus());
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

    public List<Order> findByStudentId(int studentId) throws SQLException {
        String sql = "SELECT id, total, status, created_at FROM orders WHERE student_id = ? ORDER BY id ASC";
        List<Order> list = new ArrayList<>();

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();

            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("id"),
                    studentId,
                    rs.getDouble("total"),
                    rs.getString("status"),
                    rs.getTimestamp("created_at").toString()
                );
                list.add(o);
            }
        } finally {
            DB.close(rs);
            DB.close(ps);
            DB.close(conn);
        }
        return list;
    }
}