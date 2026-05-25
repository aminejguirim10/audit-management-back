# 🛡️ Audit Management Backend

Audit Management Backend is a Spring Boot REST API that powers the Audit Management platform. It handles authenticated audit workflows, questionnaire scoring, collaborative messaging, notification delivery, and AI-assisted conversations for audite users.

## ✨ Key Features

- JWT authentication with access and refresh tokens.
- Password reset flow backed by time-limited tokens and HTML emails.
- Role-based access control for ADMIN, AUDITEUR, AUDITE, and ETUDIANT.
- Audit lifecycle management with automatic status calculation based on the start and end dates.
- Audit questionnaire management: audit types, questions, options, and answers.
- Idea submission, voting, and comments for students.
- Corrective actions linked to audits and audite accounts.
- Real-time audit chat over STOMP/WebSocket.
- Real-time notifications with unread counters and active-audit tracking.
- Persistent AI conversation history with message and image attachments.
- Swagger/OpenAPI documentation.
- Standardized API responses through a shared ApiResponse wrapper.

## 🧰 Technology Stack

- Java 17
- Spring Boot 4.0.4
- Spring WebMVC
- Spring Security
- Spring Data JPA / Hibernate
- Spring Validation
- Spring Mail + Thymeleaf
- Spring WebSocket
- PostgreSQL
- JWT with jjwt
- OpenAPI / Swagger UI
- Maven Wrapper
- Docker

## 🏗️ Architecture

The project is organized into the following layers:

- controller: REST and WebSocket entry points.
- service: business rules and orchestration.
- security: JWT, authentication, WebSocket security, and mail services.
- repository: persistence layer.
- model: JPA entities and enums.
- dto: request and response contracts.
- exception: domain and security exception handling.
- config: OpenAPI and startup migrations.
- aspects: logging and performance monitoring.
- util: shared helpers.

## 💼 Main Business Modules

### 🔐 Authentication and security

- Login with email and password.
- Access and refresh token lifecycle.
- Password reset by email with a short-lived token.
- Admin-only registration endpoints.
- CORS configured for local front-end development and Vercel deployments.

### 📊 Audit management

- Create, update, view, and delete audits.
- Audit visibility depends on the authenticated user role.
- Audit status is computed from the current date and the planned start/end dates.
- Audits can be queried in summary form or in detail with questions, options, and scores.

### 📝 Audit questionnaire flow

- Manage audit types.
- Create, update, and delete questions.
- Create, update, and delete options.
- Record and update responses.
- Compute question and audit scoring.

### 💡 Ideas, comments, and votes

- Students can submit ideas.
- Students can comment on ideas.
- Students can toggle votes on ideas.
- Auditeurs can update idea status by department.

### 💬 Collaboration and notifications

- Real-time audit chat for auditeur and audite participants.
- Message persistence and notification generation.
- User-specific unread counters.
- Active-audit tracking to improve notification behavior.

### 🤖 AI conversations

- Audite users can create and manage AI conversations.
- Conversation history stores user and assistant turns.
- Images can be attached to AI conversation turns.
- Each conversation keeps a lightweight summary and a detailed history view.

## 👥 Roles and Access Rules

- ADMIN: global administration, full audit visibility, user management, and platform setup.
- AUDITEUR: audit creation and management, questions, options, corrective actions, and audit status updates.
- AUDITE: audit participation, responses, chat, notifications, and AI conversations.
- ETUDIANT: ideas, comments, and votes.

## 🌐 API Surface

The main endpoints are grouped as follows:

- Authentication: `/auth/*`
- Users: `/utilisateurs`
- Audits: `/audits`
- Audit types: `/types-audits`
- Questions and options: `/questions`, `/options`
- Responses: `/reponses`
- Ideas, comments, votes: `/ideas`, `/comments`, `/votes/toggle`
- Corrective actions: `/corrective-actions`
- Messages: `/messages`
- Notifications: `/notifications`
- AI conversations: `/ai-conversations`
- Health check: `/api/health`
- OpenAPI docs: `/swagger-ui/index.html`

### 🔄 Real-time messaging

- WebSocket endpoint: `/chat-socket`
- Application prefix: `/app`
- Broker destinations: `/topic`, `/queue`
- User destination prefix: `/user`
- Audit chat topic: `/topic/chat/audit/{auditId}`
- Notifications queues: `/queue/notifications` and `/queue/notifications/unread-count`

## 🧾 API Response Format

Most REST endpoints return a unified response structure:

```json
{
  "message": "Operation completed successfully",
  "data": {
    "...": "..."
  }
}
```

Some list endpoints return a raw collection when that is the most convenient shape for the client.

## ✅ Prerequisites

- JDK 17
- Maven Wrapper, included in the repository
- PostgreSQL database
- SMTP credentials for transactional emails
- A front-end URL for password reset links

## ⚙️ Configuration

The application reads its configuration from `src/main/resources/application.properties`. Replace the sample values below with your own environment settings.

```properties
spring.application.name=audit-management-back
server.port=8081

spring.datasource.url=jdbc:postgresql://<host>:<port>/<database>
spring.datasource.username=<db-user>
spring.datasource.password=<db-password>
spring.datasource.driver-class-name=org.postgresql.Driver

spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

application.security.jwt.secret-key=<base64-secret>
application.security.jwt.expiration=86400000
application.security.jwt.refresh-token.expiration=604800000
application.security.password-reset.token-expiration-minutes=15
application.frontend.url=http://localhost:4200

application.mail.from=<sender@example.com>
application.mail.brand-name=Audit Management
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=<smtp-user>
spring.mail.password=<smtp-app-password>
```

Notes:

- If your front-end URL changes, update the CORS whitelist in SecurityConfig as well.
- The password reset link is generated from application.frontend.url.

## 🚀 Run Locally

### Clone the repository

```bash
git clone https://github.com/aminejguirim10/audit-management-back.git
cd audit-management-back
```

On Windows:

```bash
mvnw.cmd clean test
mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw clean test
./mvnw spring-boot:run
```

Then open:

- API: http://localhost:8081
- Health check: http://localhost:8081/api/health
- Swagger UI: http://localhost:8081/swagger-ui/index.html

Important: the first administrator must be seeded manually or created through a controlled bootstrap flow, because the registration endpoints are protected by admin-only access.

## 🐳 Docker

The repository includes a multi-stage Dockerfile based on Java 17.

```bash
docker build -t audit-management-back .
docker run --rm -p 8080:8080 audit-management-back
```

The container listens on port 8080 by default. Adjust the PORT environment variable if you need a different runtime port.

## 📌 Operational Notes

- Logs are written to logs/application.log.
- Hibernate is configured with ddl-auto=update for development convenience.
- Swagger is secured with a Bearer JWT security scheme.
- The application exposes a health endpoint for readiness checks.

## 👥 Collaborators

- Mohamed Amine Jguirim
- Fares Tekaya
- Firas Hizem

## 🤝 Contributing

1. Create a feature branch.
2. Implement your changes following the existing package structure.
3. Run the test suite.
4. Open a pull request with a clear description of the change.
