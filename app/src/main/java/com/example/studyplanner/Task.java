
package com.example.studyplanner;

public class Task {

    private int id;
    private String title;
    private String subject;
    private String dueDate;
    private boolean completed;

    // Constructor for new tasks
    public Task(String title, String subject,
                String dueDate, boolean completed) {

        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    // Constructor for tasks retrieved from SQLite
    public Task(int id, String title, String subject,
                String dueDate, boolean completed) {

        this.id = id;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public String getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
