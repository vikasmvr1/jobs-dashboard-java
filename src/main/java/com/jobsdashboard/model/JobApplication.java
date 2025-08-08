package com.jobsdashboard.model;

import java.time.LocalDateTime;

public class JobApplication {
    private String id;
    private String company;
    private String position;
    private String status;
    private LocalDateTime dateApplied;
    private String emailSubject;
    private String emailFrom;

    public JobApplication() {}

    public JobApplication(String id, String company, String position, String status, 
                         LocalDateTime dateApplied, String emailSubject, String emailFrom) {
        this.id = id;
        this.company = company;
        this.position = position;
        this.status = status;
        this.dateApplied = dateApplied;
        this.emailSubject = emailSubject;
        this.emailFrom = emailFrom;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getDateApplied() { return dateApplied; }
    public void setDateApplied(LocalDateTime dateApplied) { this.dateApplied = dateApplied; }

    public String getEmailSubject() { return emailSubject; }
    public void setEmailSubject(String emailSubject) { this.emailSubject = emailSubject; }

    public String getEmailFrom() { return emailFrom; }
    public void setEmailFrom(String emailFrom) { this.emailFrom = emailFrom; }
}
