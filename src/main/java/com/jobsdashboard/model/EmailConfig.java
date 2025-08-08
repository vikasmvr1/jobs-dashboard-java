package com.jobsdashboard.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EmailConfig {
    @NotBlank
    @Email
    private String email;
    
    @NotBlank
    private String password;
    
    private String imapServer = "imap.gmail.com";
    private int imapPort = 993;

    public EmailConfig() {}

    public EmailConfig(String email, String password, String imapServer, int imapPort) {
        this.email = email;
        this.password = password;
        this.imapServer = imapServer;
        this.imapPort = imapPort;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getImapServer() { return imapServer; }
    public void setImapServer(String imapServer) { this.imapServer = imapServer; }

    public int getImapPort() { return imapPort; }
    public void setImapPort(int imapPort) { this.imapPort = imapPort; }
}
