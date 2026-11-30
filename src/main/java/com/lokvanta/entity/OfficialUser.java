package com.lokvanta.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Official_User")
public class OfficialUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int officialId;

    @Column(nullable = false)
    private String officialName;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false, unique = true)
    private String employeeId;

    @Column(nullable = false, unique = true)
    private String officialEmail;

    @Column(nullable = false)
    private String password;

    public OfficialUser() {
    }

    public int getOfficialId() {
        return officialId;
    }

    public void setOfficialId(int officialId) {
        this.officialId = officialId;
    }

    public String getOfficialName() {
        return officialName;
    }

    public void setOfficialName(String officialName) {
        this.officialName = officialName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getOfficialEmail() {
        return officialEmail;
    }

    public void setOfficialEmail(String officialEmail) {
        this.officialEmail = officialEmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}