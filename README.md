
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

### Prerequisites

- Java JDK 24 (or a compatible version)
- Eclipse IDE
- MySQL Server
- MySQL Connector/J

### Database Setup

1. Download or clone this repository.
2. Open MySQL Command Line Client.
3. Execute the database/schema.sql file.
4. Create a dedicated database user.

```sql
CREATE USER 'placement_user'@'localhost'
IDENTIFIED BY 'YOUR_STRONG_PASSWORD';

GRANT SELECT, INSERT, UPDATE, DELETE
ON placement_management.*
TO 'placement_user'@'localhost';
```

Replace YOUR_STRONG_PASSWORD with your own password.

### Application Setup

1. Create a Java project in Eclipse.
2. Import the src folder into the project.
3. Add MySQL Connector/J to the Java Build Path.
4. Open Run Configurations.
5. Configure the following environment variables:

   - MYSQL_USER = placement_user
   - MYSQL_PASSWORD = your database password

6. Apply the configuration.

### Admin Account Setup

The application uses hashed passwords for admin
authentication.

The AdminSetup.java class provides a method for
creating an administrator account.

A first-time admin account must be configured
before accessing the admin dashboard.

### Run the Application

Run WelcomePage.java as a Java Application.

### Project Limitations

- Requires a locally configured MySQL database.
- Designed as an academic desktop application.
- First-time admin provisioning requires manual setup.
- Not intended for production deployment.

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

