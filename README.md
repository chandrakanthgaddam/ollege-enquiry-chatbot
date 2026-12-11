# AI-Powered Chatbot for College Enquiries

An end-to-end web application built with **Java 17, Spring Boot, MySQL, Google Gemini API, HTML, CSS, JavaScript, and Bootstrap 5** to answer college-related enquiries in real time.

## Key Features
- **Google Gemini AI Integration (`GeminiService`)**: Uses the Gemini `generateContent` REST API with grounded college FAQ context and recent conversation history (falls back seamlessly to the MySQL Knowledge Base when no API key is configured).
- **Spring Boot & MySQL Backend**: Stores and retrieves college FAQs (`college_faq`), conversation history (`chat_message`), and student callback tickets (`enquiry_ticket`).
- **Responsive Bootstrap 5 UI**: Clean admissions portal with quick enquiry topic chips, live AI mode indicator, Knowledge Base search & add modal, and student enquiry ticket submission.

## Tech Stack
- **Backend**: Java 17, Spring Boot 3.3.5, Spring Data JPA, Jakarta Validation
- **Database**: MySQL 8+ (with optional `dev` H2 profile for instant local preview)
- **Gen AI**: Google Gemini API (`gemini-2.5-flash` by default)
- **Frontend**: HTML5, CSS3, JavaScript (ES6), Bootstrap 5.3, Bootstrap Icons

## Quick Setup & Run

### 1. Configure MySQL
Ensure MySQL is running on `localhost:3306` (the app auto-creates `college_chatbot` via `createDatabaseIfNotExist=true` and seeds initial college FAQs on startup).

Set environment variables (PowerShell):
```powershell
$env:MYSQL_USER="root"
$env:MYSQL_PASSWORD="your_mysql_password"
$env:GEMINI_API_KEY="your_google_gemini_api_key"
```

### 2. Run with Maven
```powershell
mvn spring-boot:run
```
> **No local MySQL right now?** Run with the built-in `dev` profile (H2 in-memory MySQL mode):
> ```powershell
> mvn spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=dev"
> ```

### 3. Open in Browser
Visit **http://localhost:8080**

## API Endpoints
- `POST /api/chat` — Send a student query and receive an AI/KB response
- `GET /api/chat/history/{sessionId}` — Fetch conversation history
- `DELETE /api/chat/history/{sessionId}` — Clear conversation history
- `GET /api/faqs?q=...` — List or search college FAQs
- `POST /api/faqs` — Add a new FAQ to MySQL
- `POST /api/enquiries` — Submit a formal student enquiry ticket
- `GET /api/status` — Check server & Gemini AI configuration status
