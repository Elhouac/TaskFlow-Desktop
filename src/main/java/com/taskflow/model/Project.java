/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.model;

public class Project {

    private int id;
    private int adminId;
    private String name;
    private String description;

    public Project(int id, int adminId, String name, String description) {
        this.id = id;
        this.adminId = adminId;
        this.name = name;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
