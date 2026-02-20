package com.sias.model;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Student – core domain entity.
 * Follows JavaBean conventions for easy binding with Swing table models.
 */
public class Student {

    private int    id;
    private String studentId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Date   dateOfBirth;
    private String gender;
    private String address;
    private int    departmentId;
    private String departmentName;
    private String course;
    private int    yearOfStudy;
    private Date   enrollmentDate;
    private double cgpa;
    private String status;
    private String photoPath;

    // ── Constructors ─────────────────────────────────────────

    public Student() {
        this.status      = "Active";
        this.yearOfStudy = 1;
        this.cgpa        = 0.00;
        this.enrollmentDate = Date.valueOf(LocalDate.now());
    }

    public Student(String studentId, String firstName, String lastName,
                   String email, String phone, Date dateOfBirth,
                   String gender, String address, int departmentId,
                   String course, int yearOfStudy, double cgpa, String status) {
        this();
        this.studentId    = studentId;
        this.firstName    = firstName;
        this.lastName     = lastName;
        this.email        = email;
        this.phone        = phone;
        this.dateOfBirth  = dateOfBirth;
        this.gender       = gender;
        this.address      = address;
        this.departmentId = departmentId;
        this.course       = course;
        this.yearOfStudy  = yearOfStudy;
        this.cgpa         = cgpa;
        this.status       = status;
    }

    // ── Derived helpers ──────────────────────────────────────

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getGradeCategory() {
        if (cgpa >= 3.7) return "A+ (Distinction)";
        if (cgpa >= 3.0) return "A  (Excellent)";
        if (cgpa >= 2.5) return "B  (Good)";
        if (cgpa >= 2.0) return "C  (Average)";
        return "D  (Below Average)";
    }

    // ── Getters & Setters ────────────────────────────────────

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getStudentId()              { return studentId; }
    public void setStudentId(String sid)      { this.studentId = sid; }

    public String getFirstName()              { return firstName; }
    public void setFirstName(String fn)       { this.firstName = fn; }

    public String getLastName()               { return lastName; }
    public void setLastName(String ln)        { this.lastName = ln; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getPhone()                  { return phone; }
    public void setPhone(String phone)        { this.phone = phone; }

    public Date getDateOfBirth()              { return dateOfBirth; }
    public void setDateOfBirth(Date dob)      { this.dateOfBirth = dob; }

    public String getGender()                 { return gender; }
    public void setGender(String gender)      { this.gender = gender; }

    public String getAddress()                { return address; }
    public void setAddress(String address)    { this.address = address; }

    public int getDepartmentId()              { return departmentId; }
    public void setDepartmentId(int did)      { this.departmentId = did; }

    public String getDepartmentName()         { return departmentName; }
    public void setDepartmentName(String dn)  { this.departmentName = dn; }

    public String getCourse()                 { return course; }
    public void setCourse(String course)      { this.course = course; }

    public int getYearOfStudy()               { return yearOfStudy; }
    public void setYearOfStudy(int yr)        { this.yearOfStudy = yr; }

    public Date getEnrollmentDate()           { return enrollmentDate; }
    public void setEnrollmentDate(Date ed)    { this.enrollmentDate = ed; }

    public double getCgpa()                   { return cgpa; }
    public void setCgpa(double cgpa)          { this.cgpa = cgpa; }

    public String getStatus()                 { return status; }
    public void setStatus(String status)      { this.status = status; }

    public String getPhotoPath()              { return photoPath; }
    public void setPhotoPath(String path)     { this.photoPath = path; }

    @Override
    public String toString() {
        return "Student{id=" + studentId + ", name=" + getFullName() + "}";
    }
}
