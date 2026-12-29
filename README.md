
# Student Placement Management System

A Java-based desktop application designed to automate and simplify college placement activities using Java Swing, JDBC and MySQL.

## Project Overview

The Student Placement Management System provides a centralized platform for students and placement administrators to manage job opportunities, student eligibility and placement applications.

## Features

### Student Module

- Student registration and login
- View student profile
- View available job opportunities
- CGPA-based eligibility checking
- Apply for eligible jobs
- Duplicate application prevention
- Track application status
- Logout

### Admin Module

- Admin authentication
- Dashboard statistics
- Student management
- Company management
- Job management
- Search and filter applications
- Update application status
- Logout

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java | Application logic |
| Java Swing | Graphical user interface |
| JDBC | Database connectivity |
| MySQL | Database management |
| Eclipse IDE | Development environment |
| PBKDF2 | Password hashing |

## Database Tables

- students
- admin
- companies
- jobs
- applications

## Security Features

- Salted password hashing
- Prepared statements
- Environment variables for database credentials
- Input validation
- Restricted database user permissions
- Primary and foreign key constraints
- Duplicate application prevention

## Project Structure

```text
student-placement-management-system/
├── src/
│   └── com/
│       └── placement/
├── database/
│   └── schema.sql
├── docs/
├── screenshots/
├── .gitignore
└── README.md
```

## Installation and Setup

1. Download or clone this repository.
2. Install Java JDK, Eclipse IDE and MySQL Server.
3. Create a Java project in Eclipse.
4. Import the Java source files.
5. Add MySQL Connector/J to the Java Build Path.
6. Execute database/schema.sql in MySQL.
7. Create a dedicated MySQL user with the required database permissions.
8. Configure MYSQL_USER and MYSQL_PASSWORD environment variables in Eclipse Run Configurations.
9. Configure an admin account before using the admin module.
10. Run WelcomePage.java.

## Application Status

- Pending
- Shortlisted
- Selected
- Rejected

## Future Enhancements

- Spring Boot web application
- Resume upload functionality
- Email notifications
- Company login module
- Interview scheduling
- Placement analytics
- Cloud deployment

## Concepts Implemented

- Object-Oriented Programming
- Java Swing
- JDBC Connectivity
- CRUD Operations
- Exception Handling
- SQL Queries
- Relational Database Management
- Authentication and Password Hashing

## Developer

**Tejal Deore**

B.Tech Computer Engineering

Aspiring Java Developer

## Application Screenshots

### 1. Welcome Page
![Welcome Page](screenshots/Screenshot%202026-12-29%20233531.png)

### 2. Student Login
![Student Login](screenshots/Screenshot%202026-12-29%20233628.png)

### 3. Student Dashboard
![Student Dashboard](screenshots/Screenshot%202026-12-29%20233712.png)

### 4. Student Registration
![Student Registration](screenshots/Screenshot%202026-12-29%20233732.png)

### 5. Admin Login
![Admin Login](screenshots/Screenshot%202026-12-29%20233745.png)

### 6. Admin Dashboard
![Admin Dashboard](screenshots/Screenshot%202026-12-29%20233801.png)

### 7. Management Interface
![Management Interface](screenshots/Screenshot%202026-12-29%20233820.png)

