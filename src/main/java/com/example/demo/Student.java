package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String branch;

    @Column(name = "roll_no")
    private String rollNo;

    private int year = 1;

    public int getId() { return id; }
    public String getName() { return name; }
    public String getBranch() { return branch; }
    public String getRollNo() { return rollNo; }
    public int getYear() { return year; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setBranch(String branch) { this.branch = branch; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public void setYear(int year) { this.year = year; }
}