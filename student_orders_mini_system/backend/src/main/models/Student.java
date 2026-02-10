package models;

public class Student {
    private int id;
    private String name;
    private String grade;
    private String school;
    private String createdAt;

    public Student() {}

    public Student(int id, String name, String grade, String school, String createdAt) {
        this.id = id;
        this.name = name;
        this.grade = grade;
        this.school = school;
        this.createdAt = createdAt;
    }

    public Student(String name, String grade, String school) {
        this.name = name;
        this.grade = grade;
        this.school = school;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getSchool() { return school; }
    public void setSchool(String school) { this.school = school; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}