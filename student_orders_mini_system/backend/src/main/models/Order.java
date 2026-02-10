package models;

public class Order {
    private int id;
    private int studentId;
    private double total;
    private String status;
    private String createdAt;

    public Order() {}

    public Order(int id, int studentId, double total, String status, String createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.total = total;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Order(int studentId, double total, String status) {
        this.studentId = studentId;
        this.total = total;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}