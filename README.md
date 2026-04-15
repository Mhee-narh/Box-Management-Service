# Box Management System

## Overview

The Box Management System is a RESTful service built with Java and Spring Boot that manages smart delivery boxes. These boxes are capable of carrying and delivering small items to remote locations while enforcing constraints such as weight limits and battery levels.

---

## Features

* Create a new box
* Load items into a box
* View items loaded in a box
* Get available boxes for loading
* Check battery level
* Manage full delivery lifecycle:

    * IDLE → LOADING → LOADED → DELIVERING → DELIVERED → RETURNING → IDLE

---

## Technology Stack

* Java 25
* Spring Boot
* Spring Data JPA (Hibernate)
* PostgreSQL (or H2 for testing)
* Lombok
* Maven

---

## Project Structure

```
src/main/java/com/yourpackage
│
├── controller      # REST Controllers
├── service         # Business logic
├── repository      # JPA repositories
├── model           # Entities
├── dto             # Request/Response objects
├── enums           # Constants
├── exception       # Custom exceptions & handlers
└── config          
```

---

## Setup and Run

### 1. Configure the database

Update `application.properties`:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/box_management_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
server.port=7778
```

### 2. Build and run the application

```
mvn clean install
mvn spring-boot:run
```

## Business Rules

* Maximum weight per box is 500g
* A box cannot be loaded if battery level is below 25%
* A box cannot be loaded beyond its weight limit
* Only boxes in IDLE state can be loaded
* State transitions must follow the defined lifecycle

---

## State Transitions

```
IDLE → LOADING → LOADED → DELIVERING → DELIVERED → RETURNING → IDLE
```

---

## Error Handling

Global exception handling is implemented using `@RestControllerAdvice`.

Example error response:

```
{
  "timestamp": "2026-04-15T10:00:00",
  "message": "Weight limit exceeded",
  "status": 400
}
```

---

## Logging

The system logs key events such as:

* When a box starts loading
* When loading is completed
* Delivery state transitions
* Errors and constraint violations

---

## Assumptions

* Boxes are initialized in IDLE state
* Items are immutable after being loaded
* Each box has a unique transaction reference (txref)
* External communication with physical boxes is out of scope
* Concurrency handling is not implemented

---
## Author

This project was developed as part of a backend engineering assessment.
