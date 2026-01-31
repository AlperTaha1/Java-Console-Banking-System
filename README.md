# Java Console Banking System

A console-based banking application written in Java and MySQL.
This project focuses on backend logic rather than UI and was built
to better understand how real banking systems handle data,
security, and failure scenarios.

## Overview

This project was created as a learning exercise to move beyond basic examples
and work with problems that appear in real backend systems.

The main goal was to understand:
- how money transfers remain consistent,
- how passwords are stored securely,
- and what happens if something goes wrong in the middle of a transaction.

The application runs entirely in the console and focuses purely on backend behavior.

## Tech Stack

* **Language:** Java 21 (used to practice modern Java features)
* **Database:** MySQL
* **Data Access:** JDBC  
  *(No ORM was used on purpose, to better understand SQL queries and transactions)*
* **Build Tool:** Maven
* **Security:** SHA-256 password hashing with salt
* **Logging:** Java File I/O

## Main Features & Design Decisions

### Secure Authentication

User passwords are never stored in plain text.
Before saving credentials to the database, passwords are hashed using SHA-256
with a salt. During login, the entered password is hashed again and compared
with the stored value.

The focus here was understanding the hashing flow rather than building a
production-ready authentication system.

### Transaction Management (ACID)

This was one of the main reasons for building the project.

All money transfers are handled using database transactions.
If an error occurs during a transfer (for example, money is deducted
from the sender but cannot be added to the receiver), the entire operation
is rolled back.

This prevents inconsistent states and ensures that money cannot
"disappear" due to partial operations.

### Input Validation

The system includes multiple validation checks to prevent invalid data:
- Negative values are blocked for operations like deposit or transfer.
- TC Identity Numbers are validated using regex to ensure they are exactly
  11 digits and numeric.
- IBANs are generated automatically and checked against the database
  to avoid duplicates.

### Audit Logging

Important operations such as account creation, failed login attempts,
and money transfers are written to a local log file with timestamps.

Logging was mainly added to track system behavior during testing
and to make debugging easier when something unexpected happens.

### Configuration Management

Database credentials are not hardcoded.
Connection details are stored in a separate `db.properties` file,
making configuration easier and keeping sensitive data out of the source code.

## Notes

This project is still evolving and was built primarily as a learning exercise
while improving my backend, database, and Java skills.

There are many areas that could be improved or refactored over time,
and feedback or suggestions are always welcome.
