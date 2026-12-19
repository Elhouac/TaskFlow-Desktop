/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.model;

public class Session {

    private final int userId;
    private final int adminId;
    private final Role role;
    private final String fullName;

    public Session(int userId, int adminId, Role role,
                   String fullName) {
        this.userId = userId;
        this.adminId = adminId;
        this.role = role;
        this.fullName = fullName;
    }

    public int getUserId() {
        return userId;
    }

    public int getAdminId() {
        return adminId;
    }

    public Role getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }
}
