package com.company.procurepulse.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emp_code", nullable = false, unique = true, length = 20)
    private String empCode;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    // ❗ NO FOREIGN KEY, JUST ID
    @Column(name = "dept_id", nullable = false)
    private Long deptId;

    // ===== Constructors =====

    public Employee() {
        // Required by Hibernate
    }

    public Employee(String empCode, String name, String email, Long deptId) {
        this.empCode = empCode;
        this.name = name;
        this.email = email;
        this.deptId = deptId;
    }

    // ===== Getters & Setters =====

    public Long getId() {
        return id;
    }

    public String getEmpCode() {
        return empCode;
    }

    public void setEmpCode(String empCode) {
        this.empCode = empCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    @Override
    public String toString() {
        return "Employee [id=" + id +
                ", empCode=" + empCode +
                ", name=" + name +
                ", email=" + email +
                ", deptId=" + deptId + "]";
    }
}