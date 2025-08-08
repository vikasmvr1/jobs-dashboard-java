package com.jobsdashboard.service;

import com.jobsdashboard.model.EmailConfig;
import com.jobsdashboard.model.JobApplication;
import org.springframework.stereotype.Service;

import javax.mail.*;
import javax.mail.internet.MimeMessage;
import javax.mail.search.FlagTerm;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmailService {
    
    private final Set<String> excludedDomains = Set.of(
        "github.com", "notifications@github.com", "noreply@github.com",
        "anthropic.com", "openai.com", "stripe.com", "aws.amazon.com",
        "vercel.com", "netlify.com", "heroku.com", "digitalocean.com",
        "cloudflare.com", "sendgrid.com", "mailgun.com", "twilio.com"
    );
    
    private final Set<String> excludedKeywords = Set.of(
        "pull request", "commit", "repository", "fork", "star", "github",
        "api key", "integration", "webhook", "deployment", "build failed",
        "newsletter", "promotion", "sale", "discount", "marketing",
        "password reset", "account verification", "billing", "invoice"
    );
    
    private final Set<String> jobKeywords = Set.of(
        "application", "interview", "position", "role", "job", "career",
        "hiring", "recruiter", "hr", "human resources", "talent",
        "application received", "thank you for applying", "next steps",
        "phone screen", "technical interview", "offer", "rejection"
    );

    public List<JobApplication> scanEmails(EmailConfig config) throws Exception {
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.imaps.host", config.getImapServer());
        props.put("mail.imaps.port", config.getImapPort());
        props.put("mail.imaps.ssl.enable", "true");

        Session session = Session.getDefaultInstance(props, null);
        Store store = session.getStore("imaps");
        store.connect(config.getImapServer(), config.getEmail(), config.getPassword());

        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);

        Message[] messages = inbox.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false));
        List<JobApplication> applications = new ArrayList<>();

        for (Message message : messages) {
            if (message instanceof MimeMessage) {
                MimeMessage mimeMessage = (MimeMessage) message;
                JobApplication app = parseJobApplicationEmail(mimeMessage);
                if (app != null) {
                    applications.add(app);
                }
            }
        }

        inbox.close(false);
        store.close();

        return applications;
    }

    private JobApplication parseJobApplicationEmail(MimeMessage message) throws Exception {
        String subject = message.getSubject() != null ? message.getSubject().toLowerCase() : "";
        String from = message.getFrom() != null && message.getFrom().length > 0 
            ? message.getFrom()[0].toString().toLowerCase() : "";
        
        String content = "";
        try {
            Object messageContent = message.getContent();
            if (messageContent instanceof String) {
                content = ((String) messageContent).toLowerCase();
            }
        } catch (Exception e) {
            content = "";
        }

        if (isExcludedEmail(from, subject, content)) {
            return null;
        }

        if (!isJobRelatedEmail(subject, content, from)) {
            return null;
        }

        String company = extractCompany(from, subject, content);
        String position = extractPosition(subject, content);
        String status = determineStatus(subject, content);

        if (company == null || company.trim().isEmpty()) {
            return null;
        }

        LocalDateTime dateApplied = message.getSentDate() != null 
            ? message.getSentDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
            : LocalDateTime.now();

        return new JobApplication(
            UUID.randomUUID().toString(),
            company,
            position != null ? position : "Unknown Position",
            status,
            dateApplied,
            message.getSubject(),
            message.getFrom()[0].toString()
        );
    }

    private boolean isExcludedEmail(String from, String subject, String content) {
        String combinedText = (from + " " + subject + " " + content).toLowerCase();
        
        for (String domain : excludedDomains) {
            if (from.contains(domain)) {
                return true;
            }
        }
        
        for (String keyword : excludedKeywords) {
            if (combinedText.contains(keyword)) {
                return true;
            }
        }
        
        return false;
    }

    private boolean isJobRelatedEmail(String subject, String content, String from) {
        String combinedText = (subject + " " + content + " " + from).toLowerCase();
        
        for (String keyword : jobKeywords) {
            if (combinedText.contains(keyword)) {
                return true;
            }
        }
        
        return from.contains("hr") || from.contains("recruiter") || from.contains("talent") ||
               from.contains("careers") || from.contains("jobs");
    }

    private String extractCompany(String from, String subject, String content) {
        Pattern emailPattern = Pattern.compile("@([a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})");
        Matcher matcher = emailPattern.matcher(from);
        
        if (matcher.find()) {
            String domain = matcher.group(1);
            if (!excludedDomains.contains(domain)) {
                String[] parts = domain.split("\\.");
                if (parts.length >= 2) {
                    return capitalizeFirst(parts[parts.length - 2]);
                }
            }
        }
        
        Pattern companyPattern = Pattern.compile("(?:from|at|with)\\s+([A-Z][a-zA-Z\\s&]+?)(?:\\s|$|,|\\.|!)");
        matcher = companyPattern.matcher(subject + " " + content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        
        return "Unknown Company";
    }

    private String extractPosition(String subject, String content) {
        String[] positionKeywords = {
            "software engineer", "developer", "programmer", "architect",
            "manager", "director", "analyst", "consultant", "specialist",
            "coordinator", "associate", "intern", "senior", "junior", "lead"
        };
        
        String combinedText = (subject + " " + content).toLowerCase();
        
        for (String keyword : positionKeywords) {
            if (combinedText.contains(keyword)) {
                return capitalizeFirst(keyword);
            }
        }
        
        Pattern positionPattern = Pattern.compile("(?:position|role|job)\\s+(?:of|as|for)?\\s*([a-zA-Z\\s]+?)(?:\\s|$|,|\\.|!)");
        Matcher matcher = positionPattern.matcher(combinedText);
        if (matcher.find()) {
            return capitalizeFirst(matcher.group(1).trim());
        }
        
        return "Unknown Position";
    }

    private String determineStatus(String subject, String content) {
        String combinedText = (subject + " " + content).toLowerCase();
        
        if (combinedText.contains("congratulations") || combinedText.contains("offer") || 
            combinedText.contains("welcome aboard")) {
            return "Offer";
        }
        
        if (combinedText.contains("unfortunately") || combinedText.contains("regret") || 
            combinedText.contains("not selected") || combinedText.contains("declined")) {
            return "Rejected";
        }
        
        if (combinedText.contains("interview") || combinedText.contains("phone screen") || 
            combinedText.contains("next steps") || combinedText.contains("schedule")) {
            return "Interview";
        }
        
        if (combinedText.contains("received") || combinedText.contains("thank you for applying") || 
            combinedText.contains("application") || combinedText.contains("reviewing")) {
            return "Applied";
        }
        
        return "Applied";
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }
}
