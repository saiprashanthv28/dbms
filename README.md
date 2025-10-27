# Smart Complaint Submission System

A Java Swing-based application for managing student complaints with role-based access control and MySQL database integration.

## Features

### Role-Based Login
- **Admin Login**: Username: `admin`, Password: `admin123`
- **User Login**: Username: `user`, Password: `user123`

### User Dashboard
- Register Complaint: Submit new complaints with category and details
- Check Complaint Status: View status tracker for submitted complaints
- Status Tracker: Visual progress with Pending (Yellow), On Progress (Blue), Accepted (Green), Rejected (Red)

### Admin Dashboard
- View all complaints in a table
- Update complaint status to Accepted or Rejected
- Real-time database updates

### Database Integration
- MySQL database: `smart_complaints`
- Table: `complaints` with fields: id, tracking_id, category, details, status

## Prerequisites

- Java 8 or higher
- MySQL Server (not installed in this environment)
- MySQL Connector/J (included: mysql-connector-java-8.0.33.jar)

## Setup Instructions

1. **Install MySQL** (macOS with Homebrew):
   ```
   brew install mysql
   brew services start mysql
   ```
   Note: MySQL is not installed in this environment. The application will fail to connect to the database without MySQL running.

2. **Create Database and Table**:
   Run the `setup.sql` script in MySQL:
   ```
   mysql -u root < setup.sql
   ```

3. **Compile the Application**:
   ```
   javac -cp mysql-connector-java-8.0.33.jar SmartComplaintFrontend.java
   ```

4. **Run the Application**:
   ```
   java -cp .:mysql-connector-java-8.0.33.jar SmartComplaintFrontend
   ```
   Note: The application will show connection errors if MySQL is not running.

## File Structure

- `SmartComplaintFrontend.java`: Main application code
- `setup.sql`: Database setup script
- `mysql-connector-java-8.0.33.jar`: MySQL JDBC driver
- `README.md`: This file

## Usage

1. Run the application
2. Select role (Admin or User) and login with credentials
3. For Users: Register complaints or check status
4. For Admins: View and update complaint statuses

## Notes

- Ensure MySQL is running before starting the application (currently not installed)
- Database connection uses root user with no password (default MySQL setup)
- Application handles database connection errors gracefully by showing error dialogs
- The application is fully functional for UI demonstration without database
- Fixed compilation errors related to inner classes and static context
