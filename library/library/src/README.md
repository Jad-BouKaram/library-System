# Library Management System

A Spring Boot REST API that simulates the day-to-day operations of a library — managing books, authors, borrowers, and the borrowing/returning of books. It was built as a two-part code challenge: Part 1 covers the core CRUD and borrowing logic, and Part 2 adds a third-party API integration, input validation, and borrowing limits.

## Overview

The system exposes REST endpoints for four main resources — Books, Authors, Borrowers, and Borrowing Transactions. Data is exchanged through DTOs, validated at the controller layer, and persisted to PostgreSQL via Spring Data JPA. When a book is created, the author is fetched automatically from the Open Library API using the book's ISBN, so you don't have to enter author details by hand.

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

## Tech Stack

- Java 21
- Spring Boot 4.1
- Spring Data JPA / Hibernate
- PostgreSQL
- Lombok
- Bean Validation (Hibernate Validator)
- Gradle

## Architecture

The project follows a standard layered structure:

```
Controller  ->  Service  ->  Repository  ->  Entity
```

Each layer has one job: controllers handle HTTP and validation, services hold the business logic, repositories talk to the database, and entities map to tables. DTOs are used at the controller edge so the API never exposes entities directly, and relations are flattened in responses (e.g. `authorName` instead of the whole `Author` object) to keep the JSON clean.

## Prerequisites

- Java 21 (JDK)
- PostgreSQL running locally
- Gradle (or just use the included Gradle wrapper)

## Database Setup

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

Settings live in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library_db
spring.datasource.username=library_user
spring.datasource.password=library_pass

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Maximum number of books a borrower can hold at once
borrower.transaction.limit=5
```

## Running the App

From the project root:

```bash
./gradlew bootRun
```

(On Windows: `gradlew.bat bootRun`, or just hit Run in IntelliJ.)

The app starts on `http://localhost:8080`.

## API Endpoints

> Test with Postman. Set the request body to **raw → JSON**.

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
| POST | `/transactions/borrow` | Borrow a book |
| PATCH | `/transactions/return/{id}` | Return a book |

Example — borrow a book:

```json
{
  "bookId": 1,
  "clientId": 1
}
```

## Open Library Integration

When you create a book, the app calls the Open Library Search API to find the author by ISBN:

```
https://openlibrary.org/search.json?q=isbn:{isbn}&fields=author_name
```

The author name is pulled from the response and either matched to an existing author or saved as a new one. If Open Library doesn't have the book, the book is still created — just without an author — so a missing lookup never breaks book creation.

## Validation

Input is validated at the DTO level with Bean Validation annotations:
- Book: title and ISBN required, category must be a valid enum value, ISBN must be unique
- Borrower: name and phone required, email must be a valid email format

## Notes

Endpoint paths above reflect the standard layout — adjust them to match your controllers' `@RequestMapping` values if you named them differently.