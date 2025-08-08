# Job Applications Dashboard - Java Spring Boot

A job applications dashboard that reads emails to identify job applications and track their statuses.

## Features

- **Email Integration**: IMAP-based email scanning (Gmail, Outlook, etc.)
- **Smart Parsing**: Intelligent job application detection with filtering
- **Status Tracking**: Track application statuses (Applied, Interview, Offer, Rejected)
- **REST API**: Full CRUD operations for job applications
- **Filtering**: Excludes GitHub notifications, API integrations, and technical emails

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2, Maven
- **Email**: JavaMail API for IMAP integration
- **Storage**: In-memory storage (for demo purposes)

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Running the Application

1. Clone the repository:
```bash
git clone https://github.com/vikasmvr1/jobs-dashboard-java.git
cd jobs-dashboard-java
```

2. Run the application:
```bash
mvn spring-boot:run
```

3. The API will be available at `http://localhost:8080`

### API Endpoints

- `GET /api/health` - Health check
- `POST /api/scan-emails` - Scan emails for job applications
- `GET /api/applications` - Get all job applications
- `PUT /api/applications/{id}` - Update application status
- `DELETE /api/applications/{id}` - Delete application

### Email Configuration

Send a POST request to `/api/scan-emails` with:

```json
{
  "email": "your-email@gmail.com",
  "password": "your-app-password",
  "imapServer": "imap.gmail.com",
  "imapPort": 993
}
```

**Note**: For Gmail, use an App Password instead of your regular password.

## Email Parsing Features

### Smart Filtering
- Excludes GitHub notifications and repository updates
- Filters out API integration emails (Anthropic, OpenAI, etc.)
- Removes marketing and promotional emails
- Ignores system notifications and password resets

### Job Detection
- Identifies emails from HR departments and recruiters
- Detects job-related keywords and patterns
- Extracts company names from email domains
- Determines application status from email content

### Supported Email Providers
- Gmail (imap.gmail.com:993)
- Outlook (outlook.office365.com:993)
- Yahoo (imap.mail.yahoo.com:993)
- Custom IMAP servers

## Development

### Building
```bash
mvn clean package
```

### Testing
```bash
mvn test
```

## Deployment

The application can be deployed to any Java-compatible platform:
- Spring Boot JAR deployment
- Docker containers
- Cloud platforms (AWS, Azure, GCP)

## Security Notes

- Use App Passwords for email authentication
- Store credentials securely (environment variables)
- Enable 2FA on email accounts
- Consider OAuth2 for production deployments

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is open source and available under the MIT License.
