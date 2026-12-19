/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.taskflow.model;

import java.time.LocalDate;

public class Task {

    private int id;
    private int projectId;
    private Integer memberId;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;
    private LocalDate dueDate;

    public Task(int id, int projectId, Integer memberId,
                String title, String description,
                TaskStatus status, Priority priority,
                LocalDate dueDate) {

        this.id = id;
        this.projectId = projectId;
        this.memberId = memberId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public int getId() {
        return id;
    }

    public int getProjectId() {
        return projectId;
    }

    public Integer getMemberId() {
        return memberId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}
