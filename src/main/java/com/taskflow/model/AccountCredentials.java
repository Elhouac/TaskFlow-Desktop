/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.model;

public class AccountCredentials {

    private int userId;
    private int adminId;
    private String fullName;
    private String passwordHash;

    public AccountCredentials(int userId, int adminId,
                              String fullName, String passwordHash) {
        this.userId = userId;
        this.adminId = adminId;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
    }

    public int getUserId() {
        return userId;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}