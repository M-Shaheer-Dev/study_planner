
package com.example.studyplanner;

public class StudySession {

    private int id;
    private String title;
    private String subject;
    private String date;
    private String time;

    public StudySession(String title, String subject,
                        String date, String time) {
        this.title = title;
        this.subject = subject;
        this.date = date;
        this.time = time;
    }

    public StudySession(int id, String title, String subject,
                        String date, String time) {
        this.id = id;
        this.title = title;
        this.subject = subject;
        this.date = date;
        this.time = time;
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

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
