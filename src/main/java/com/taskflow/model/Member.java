/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.model;

public class Member {

    private int id;
    private int adminId;
    private String fullName;
    private String email;

    public Member(int id, int adminId, String fullName, String email) {
        this.id = id;
        this.adminId = adminId;
        this.fullName = fullName;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }
}
