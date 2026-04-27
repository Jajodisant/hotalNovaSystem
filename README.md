# HotelNova - Hotel Management System

## Description
HotelNova is a hotel management system developed in Java SE that allows managing rooms, guests, users, and reservations. It uses a simple graphical interface with JOptionPane, JDBC for persistence in PostgreSQL, and a layered architecture (DAO, Service, Controller).

## Features Implemented
- ✅ Room management (create, list, filter)
- ✅ Business validations
- ✅ CSV export
- ✅ Operation logs
- ✅ Basic login
- ✅ Main menu with JOptionPane

## Technologies
- Java 21
- PostgreSQL
- JDBC
- Maven
- JOptionPane (Swing)

## Prerequisites
- JDK 21
- Maven
- PostgreSQL with configured database

## Cloning the Repository
To clone this repository, run the following command in your terminal:
```bash
git clone https://github.com/Jajodisant/HotelNova.git
cd HotelNova
```

## Setup
1. Configure the database in `src/main/resources/config.properties`
2. Execute the SQL schema in `src/main/resources/schema.sql`

## Test Data
The application does not include pre-inserted test data in the database. You can use the following sample data for testing:

### Login Credentials
- **Username**: `admin`
- **Password**: `admin123`

### Sample Rooms
Create these rooms via the "Create room" option in the app for testing:
- **Room 1**:
  - Number: 101
  - Type: SINGLE
  - Capacity: 1
  - Price per night: 50.00
  - Status: AVAILABLE

- **Room 2**:
  - Number: 102
  - Type: DOUBLE
  - Capacity: 2
  - Price per night: 80.00
  - Status: AVAILABLE

- **Room 3**:
  - Number: 201
  - Type: SUITE
  - Capacity: 4
  - Price per night: 150.00
  - Status: MAINTENANCE

- **Room 4**:
  - Number: 202
  - Type: DOUBLE
  - Capacity: 2
  - Price per night: 90.00
  - Status: OCCUPIED

### Optional: Manual Database Inserts
If you prefer to insert sample rooms directly into the database, run these SQL commands after setting up the schema:
```sql
INSERT INTO "hotelNova".rooms (number_room, type_room, capacity, price_per_night, status, is_active) VALUES
(101, 'SINGLE', 1, 50.00, 'AVAILABLE', TRUE),
(102, 'DOUBLE', 2, 80.00, 'AVAILABLE', TRUE),
(201, 'SUITE', 4, 150.00, 'MAINTENANCE', TRUE),
(202, 'DOUBLE', 2, 90.00, 'OCCUPIED', TRUE);
```

Note: Other tables (users, guests, reservations) exist in the schema but are not fully implemented in the application yet.

## Execution

**Note**: This application uses JOptionPane for its user interface, which requires a graphical desktop environment. It cannot be run in a headless terminal (e.g., SSH without X11 forwarding). Run it in an IDE like IntelliJ IDEA or VSCode with GUI support.

### In Visual Studio Code (VSCode)
1. Open the project folder in VSCode.
2. Ensure you have the Java Extension Pack installed.
3. Open the integrated terminal (Ctrl + `).
4. Run the following command:
   ```bash
   mvn clean package
   java -jar target/HotelNova-1.0-SNAPSHOT.jar
   ```

### In IntelliJ IDEA
1. Open IntelliJ IDEA and select "Open" from the welcome screen.
2. Navigate to the project folder and select the `pom.xml` file to open the project.
3. Wait for Maven to import dependencies (check the Maven tool window at the bottom).
4. To run the application:
   - **Option 1 (Recommended)**: In the Maven tool window (View > Tool Windows > Maven), expand the project > Plugins > exec > exec:java. Right-click and select "Run Maven Build" with goal `exec:java -Dexec.mainClass="org.hotelnova.Main"`.
   - **Option 2**: Right-click on `Main.java` in the Project Explorer and select "Run 'Main.main()'". If the classpath doesn't include dependencies, edit the run configuration: Run > Edit Configurations > Select the Main configuration > Ensure "Use classpath of module" is set to the correct Maven module.

### Valid Login Credentials
- **Username**: `admin`
- **Password**: `admin123`

### Running Tests
To run the unit tests (JUnit), use the following commands in the terminal:
```bash
mvn test
```
This will execute all tests in the `src/test/java` directory, including `RoomServiceTest.java`.

## Project Structure
- `model/` - Domain classes
- `dao/` - Data access interfaces and implementations
- `service/` - Business logic
- `controller/` - UI controllers
- `exception/` - Custom exceptions
- `util/` - Utilities (DB connection, CSV export)

## Functionalities
1. **Login**: Use admin/admin123
2. **List rooms**: Displays a table with all rooms
3. **Create room**: Form to add new rooms
4. **Export CSV**: Generates `habitaciones_export.csv`

## Author
JAINER PABON BORJA, CLAN HAMILTON - Cohort 6

## Limitations and Future Improvements
- ❌ Reservation system not implemented (check-in/check-out, IVA calculations)
- ❌ Complete user management (only basic login)
- ❌ Complete unit tests (only basic structure)
- ❌ JDBC transactions for complex operations

## Next Steps
1. Implement DAO and Service for users and reservations
2. Add transactions for check-in/check-out
3. Complete JUnit tests
4. Improve security (password hashing, environment variables)
