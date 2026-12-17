
package com.example.studyplanner;

public class Task {

    private int id;
    private String title;
    private String subject;
    private String dueDate;
    private boolean completed;
    private String remoteId;

    public Task(String title, String subject,
                String dueDate, boolean completed) {

        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.completed = completed;
        this.remoteId = null;
    }

    public Task(int id, String title, String subject,
                String dueDate, boolean completed) {

        this.id = id;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.completed = completed;
        this.remoteId = null;
    }

    public Task(int id, String title, String subject,
                String dueDate, boolean completed,
                String remoteId) {

        this.id = id;
        this.title = title;
        this.subject = subject;
        this.dueDate = dueDate;
        this.completed = completed;
        this.remoteId = remoteId;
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

    public String getRemoteId() {
        return remoteId;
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

    public void setRemoteId(String remoteId) {
        this.remoteId = remoteId;
    }
}
