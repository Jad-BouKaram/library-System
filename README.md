# Library Management System

A Spring Boot project that simulates the day-to-day operations of a library — managing books, authors, borrowers, and the borrowing/returning of books — and notifies borrowers by email when they borrow a book.

The project is made of **two microservices**:

- **Library App (MS1)** — the main REST API (books, authors, borrowers, borrowing transactions). Runs on port **8080**.
- **Email Notification Service (MS2)** — a small, separate service whose only job is to send emails. Runs on port **8081**.

When a book is borrowed, MS1 calls MS2 (using a Feign client) and MS2 sends the borrower a confirmation email.

It was built as a three-part code challenge:

- **Part 1** — core CRUD and borrowing logic.
- **Part 2** — Open Library API integration, input validation, and a per-borrower borrowing limit.
- **Part 3** — the email notification microservice and inter-service communication with Feign.

Interactive API documentation is provided by **Swagger UI** (springdoc-openapi).

## Architecture

```
                 borrow a book
   Client  ─────────────────────▶  Library App (MS1)  ─── Feign ───▶  Email Service (MS2)
                                     port 8080                          port 8081
                                        │                                   │
                                        ▼                                   ▼
                                   PostgreSQL                          Sends email
```

Inside the **Library App (MS1)**, each layer has one job:

```
Controller  ->  Service  ->  Repository  ->  Entity
```

Controllers handle HTTP and validation, services hold the business logic, repositories talk to the database, and entities map to tables. DTOs are used at the controller edge so the API never exposes entities directly, and relations are flattened in responses (e.g. `authorName` instead of the whole `Author` object) to keep the JSON clean.

The **Email Service (MS2)** is much simpler — it has only a controller, a service, and a DTO. It has no database.

## Project Structure

The repository holds both apps:

```
Library/
├── library/              # Library App (MS1)
│   └── ... Spring Boot project (build.gradle, src/, etc.)
│
└── email-service/        # Email Notification Service (MS2)
    └── ... Spring Boot project (build.gradle, src/, etc.)
```

Each app is its own independent Spring Boot project and is run separately.

## Features

**Books**
- Create, view, update, and delete books
- Author is resolved automatically from the ISBN via the Open Library API
- Search books by title, category, or author
- Availability is tracked and updated as books are borrowed and returned

**Authors**
- Full CRUD
- List all books written by a given author

**Borrowers**
- Full CRUD with email and phone validation

**Borrowing Transactions**
- Borrow a book (blocked if the book is unavailable)
- Return a book (updates status and availability)
- Per-borrower limit on how many books can be held at once (configurable)
- On a successful borrow, the borrower receives a confirmation email via MS2

**Email Notification (MS2)**
- Exposes a single endpoint to send an email
- Sends mail through Gmail using Spring Mail (`JavaMailSender`)
- Logs every email it sends

## Tech Stack

- Java 21
- Spring Boot 4.1
- Spring Data JPA / Hibernate
- PostgreSQL
- Spring Cloud OpenFeign (MS1 → MS2 communication)
- Spring Mail / Java Mail Sender (MS2)
- springdoc-openapi (Swagger UI)
- Lombok
- Bean Validation (Hibernate Validator)
- Gradle

## Prerequisites

- Java 21 (JDK)
- PostgreSQL running locally
- A Gmail account with an App Password (only needed if you want MS2 to actually send email — see below)
- Gradle (or just use the included Gradle wrapper)

## Database Setup (Library App / MS1)

Create the database and user in pgAdmin (or psql). Run the first line on its own, then the rest:

```sql
CREATE DATABASE library_db;

CREATE USER library_user WITH PASSWORD 'library_pass';
GRANT ALL PRIVILEGES ON DATABASE library_db TO library_user;

-- then, connected to library_db:
GRANT ALL ON SCHEMA public TO library_user;
```

You only create the empty database and user — the tables are generated automatically from the entities on startup.

## Configuration

### Library App (MS1) — `src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library_db
spring.datasource.username=library_user
spring.datasource.password=library_pass

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Maximum number of books a borrower can hold at once
borrower.transaction.limit=5

# Address of the email microservice (MS2)
email.service.url=http://localhost:8081
```

### Email Service (MS2) — `src/main/resources/application.properties`

```properties
server.port=8081

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=youraddress@gmail.com
spring.mail.password=your-app-password-here
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

> **Important:** never commit your real Gmail App Password to GitHub. Use a placeholder in the committed file and keep the real one only on your machine.

#### Getting a Gmail App Password (needed for MS2 to send real email)

1. Turn ON **2-Step Verification** on your Google account.
2. Go to https://myaccount.google.com/apppasswords
3. Generate a new password (16 characters).
4. Remove the spaces and paste it into `spring.mail.password`.

The 16-character code is shown only once — copy it right away. If it ever leaks, revoke it and generate a new one.

## Running the Apps

Each app is started from its own folder. To run the full flow, run **both** (in two terminals).

**Library App (MS1):**

```bash
cd library
./gradlew bootRun
```

Starts on `http://localhost:8080`.

**Email Service (MS2):**

```bash
cd email-service
./gradlew bootRun
```

Starts on `http://localhost:8081`.

(On Windows use `gradlew.bat bootRun`, or just hit Run in IntelliJ.)

## API Documentation (Swagger UI)

Both apps expose interactive Swagger UI documentation, generated automatically from the controllers and DTOs by springdoc-openapi. Start an app and open it in a browser:

- **Library App (MS1):** `http://localhost:8080/swagger-ui.html`
- **Email Service (MS2):** `http://localhost:8081/swagger-ui.html`

The raw OpenAPI document (JSON) is available at `/v3/api-docs` on each app.

From Swagger UI you can browse every endpoint and test it directly with the **Try it out** button — no Postman needed.

The Swagger dependency (in each app's `build.gradle`) is:

```gradle
implementation 'org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.3'
```

> Use the latest 3.x version that supports your Spring Boot version (the 3.x line is for Spring Boot 4.x).

## API Endpoints

> You can test these in Swagger UI, or in Postman with the body set to **raw → JSON**.

### Books

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/books` | Create a book (author fetched from ISBN) |
| GET | `/books/{id}` | Get a single book |
| GET | `/books` | Get all books |
| PATCH | `/books/{id}` | Update a book |
| DELETE | `/books/{id}` | Delete a book |
| GET | `/books/search?title=...` | Search by title |
| GET | `/books/search?category=...` | Search by category |
| GET | `/books/author/{authorId}` | Books by a given author |

Example — create a book:

```json
{
  "title": "1984",
  "isbn": "9780451526538",
  "category": "FICTION"
}
```

Note there is no author field — it's resolved from the ISBN automatically.

### Authors

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/authors` | Create an author |
| GET | `/authors/{id}` | Get an author |
| GET | `/authors` | Get all authors |
| PATCH | `/authors/{id}` | Update an author |
| DELETE | `/authors/{id}` | Delete an author |

### Borrowers

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/clients` | Create a borrower |
| GET | `/clients/{id}` | Get a borrower |
| GET | `/clients` | Get all borrowers |
| PATCH | `/clients/{id}` | Update a borrower |
| DELETE | `/clients/{id}` | Delete a borrower |

### Borrowing Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/transactions/borrow` | Borrow a book (sends a confirmation email) |
| PATCH | `/transactions/return` | Return a book |

Example — borrow a book:

```json
{
  "bookId": 1,
  "clientId": 1
}
```

### Email Service (MS2)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/send-email` | Send an email |

Example — send an email:

```json
{
  "email": "user@example.com",
  "message": "Book 1984 borrowed successfully"
}
```

> Endpoint paths reflect the standard layout — adjust them to match your controllers' `@RequestMapping` values if you named them differently.

## Open Library Integration

When you create a book, the app calls the Open Library API to find the author by ISBN:

```
https://openlibrary.org/api/books?bibkeys=ISBN:{isbn}&format=json&jscmd=data
```

The author name is pulled from the response and either matched to an existing author or saved as a new one. If Open Library doesn't have the book, the book is still created — just without an author — so a missing lookup never breaks book creation.

## Email Notification Flow (MS1 → MS2)

When a book is borrowed successfully:

1. MS1 finishes the borrow (sets the transaction to `BORROWED`, marks the book unavailable).
2. MS1 builds the message `"Book [title] borrowed successfully"`.
3. MS1 calls MS2's `/send-email` endpoint using a **Feign client**, passing the borrower's email and the message.
4. MS2 receives the request and sends the email through Gmail, then logs the activity.

Feign is enabled on MS1 with `@EnableFeignClients`, and the call target is configured with the `email.service.url` property.

### Testing the email flow

- **MS2 alone:** run MS2 and POST to `http://localhost:8081/send-email` (in Swagger UI or Postman). Check for a 200 response, the log line, and a real email.
- **Full flow:** run **both** apps, then borrow a book on MS1 (`POST /transactions/borrow`). MS1 calls MS2 by itself — you should see the log line in MS2 and the email arrive.

## Validation

Input is validated at the DTO level with Bean Validation annotations:

- **Book:** title and ISBN required, category must be a valid enum value, ISBN must be unique
- **Borrower:** name and phone required, email must be a valid email format

## Notes

- The two apps are independent Spring Boot projects and must be run separately.
- MS2 only needs the **Web** and **Java Mail Sender** dependencies — it has no database and calls no other service.
- Keep your Gmail App Password out of version control.
