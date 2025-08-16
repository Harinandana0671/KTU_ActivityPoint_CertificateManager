# KTU Activity Point and Certificate Manager

A comprehensive Java application for managing student activity points and certificates according to Kerala Technological University (KTU) requirements.

## Overview

This application provides a complete solution for:
- Managing student records and information
- Tracking and verifying student activity points as per KTU guidelines
- Processing certificate requests and generation
- Role-based access control for students, faculty, and administrators

## Features

### Student Management
- Add, update, and delete student records
- Search and filter students
- Track activity points progress
- Support for regular and lateral entry students

### Activity Point Management
- Six main activity categories as per KTU requirements:
  1. National Initiatives (NCC/NSS)
  2. Sports & Games
  3. Cultural Activities
  4. Professional Self Initiatives
  5. Entrepreneurship and Innovation
  6. Leadership & Management
- Multi-level achievement tracking (College to International)
- Evidence document management
- Faculty verification system
- Automatic point calculation and validation

### Certificate Management
- Multiple certificate types support
- Request submission and tracking
- Approval workflow
- Certificate number generation
- Document management

### User Management
- Role-based access (Admin, Faculty, Student)
- Secure authentication
- User activity tracking

## System Requirements

- **Java Development Kit (JDK)**: Version 8 or higher
- **MySQL Database**: Version 5.7 or higher
- **MySQL Connector/J**: Version 8.0.33
- **Apache NetBeans IDE**: Version 12 or higher (recommended)
- **Operating System**: Windows, macOS, or Linux

## Installation

### 1. Database Setup

1. Install MySQL Server on your system
2. Create a new database:
   ```sql
   CREATE DATABASE ktu_activity_cert_manager;
   ```
3. Import the database schema from `ktu_database_schema.sql`:
   ```bash
   mysql -u root -p ktu_activity_cert_manager < ktu_database_schema.sql
   ```

### 2. Project Setup

1. Clone or download the project files
2. Open NetBeans IDE
3. Import the project:
   - File → Open Project
   - Navigate to the project directory
   - Select the project folder

### 3. Configure Database Connection

1. Edit `src/config/DatabaseConfig.java`
2. Update the database connection parameters:
   ```java
   public static final String DB_URL = "jdbc:mysql://localhost:3306/ktu_activity_cert_manager";
   public static final String DB_USERNAME = "your_username";
   public static final String DB_PASSWORD = "your_password";
   ```

### 4. Add MySQL Connector

1. Download MySQL Connector/J from the official MySQL website
2. Place the JAR file in the `lib/` directory
3. Add it to the project classpath in NetBeans:
   - Right-click project → Properties
   - Libraries → Add JAR/Folder
   - Select the MySQL connector JAR file

## Building and Running

### Using NetBeans IDE

1. Open the project in NetBeans
2. Right-click the project → Clean and Build
3. Run the project (F6) or right-click → Run

### Using Command Line (Ant)

1. Navigate to the project directory
2. Build the project:
   ```bash
   ant compile
   ant jar
   ```
3. Run the application:
   ```bash
   ant run
   ```

## Usage

### Default Login Credentials

- **Username**: admin
- **Password**: admin123

### Student Features

Students can:
- View their activity points summary
- Submit new activity point records
- Request certificates
- Track certificate request status

### Faculty Features

Faculty can:
- Manage student records
- Verify activity point submissions
- Process certificate requests
- View reports and statistics

### Administrator Features

Administrators have full access to:
- All student and faculty features
- User management
- System configuration
- Complete data management

## Project Structure

```
KTU_ActivityPoint_CertificateManager/
├── src/
│   ├── config/          # Configuration classes
│   ├── database/        # Database connection utilities
│   ├── models/          # Data model classes
│   ├── dao/             # Data Access Object classes
│   ├── gui/             # User interface components
│   ├── utils/           # Utility classes
│   └── main/            # Main application class
├── lib/                 # External JAR libraries
├── resources/           # Application resources
├── build.xml            # Ant build configuration
└── README.md           # This file
```

## Key Technologies

- **Programming Language**: Java 8+
- **GUI Framework**: Java Swing
- **Database**: MySQL
- **Build Tool**: Apache Ant
- **IDE**: Apache NetBeans
- **Architecture**: MVC (Model-View-Controller)

## Database Schema

The application uses a normalized database design with the following main tables:

- `students` - Student information
- `activity_categories` - KTU activity categories
- `activities` - Available activities and point values
- `student_activity_points` - Activity point records
- `certificate_types` - Available certificate types
- `certificate_requests` - Certificate requests
- `users` - System users and authentication

## KTU Activity Point Requirements

The system implements KTU's activity point requirements:

- **Regular Students**: Minimum 100 points required
- **Lateral Entry Students**: Minimum 75 points required
- **Maximum points per category**: 60 (80 for Level IV & V achievements)
- **Six main categories** as per KTU guidelines
- **Five achievement levels** (College to International)

## Contributing

To contribute to this project:

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## Support

For support and questions:

1. Check the documentation
2. Review the code comments
3. Test with sample data
4. Contact the development team

## License

This project is developed for educational purposes and KTU compliance. Please ensure you have appropriate permissions for use in production environments.

## Changelog

### Version 1.0.0
- Initial release
- Complete activity point management
- Certificate request system
- User authentication
- Student management
- KTU compliance features

## Future Enhancements

Planned features for future versions:

- Report generation and printing
- Email notifications
- Document upload and storage
- Advanced search and filtering
- Dashboard analytics
- Mobile application support
- API for external integrations

---

**Developed for Kerala Technological University (KTU)**  
**Version**: 1.0.0  
**Last Updated**: 2024