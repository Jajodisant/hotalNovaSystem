# HotelNova - Hotel Management System

## Description
HotelNova is a hotel management system developed in Java SE that allows managing rooms, guests, users, and reservations. It uses a simple graphical interface with JOptionPane, JDBC for persistence in PostgreSQL, and a layered architecture (DAO, Service, Controller).

## Features Implemented
- ✅ Room management (create, list, search, status change, delete by role)
- ✅ Reservation management (create, edit, search)
- ✅ Role-based access (OWNER, RECEPTIONIST, CUSTOMER)
- ✅ Business validations
- ✅ CSV export
- ✅ Operation logs
- ✅ Login with database-backed users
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
3. Run the application. If the `users` table is empty, default users will be created automatically on first login.

## Test Data
The application does not include pre-inserted test data in the database. You can use the following sample data for testing:

### Login Credentials
- **Owner**
  - Username: `jainer`
  - Password: `jainer123`
- **Receptionist**
  - Username: `recepcion`
  - Password: `recepcion123`
- **Customer**
  - Username: `cliente`
  - Password: `cliente123`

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

### Reservation Test Flow
After creating sample rooms, you can test reservations with data like:
- Room type: `DOUBLE`
- Number of guests: `2`
- Check-in: a future date such as `2026-05-10`
- Check-out: a later date such as `2026-05-12`
- Guest name: any valid name
- Guest email: a unique email such as `test@example.com`

The system will only allow the reservation if:
- the room capacity supports the number of guests,
- the room is active,
- the room is not under maintenance,
- and there is no overlapping reservation for the selected dates.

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
1. **Login**: Authenticates against the `users` table and opens a menu based on role
2. **List rooms**: Displays all registered rooms
3. **Search rooms**: Search by room number or by filters
4. **Create room**: Available for `OWNER`
5. **Change room status**: Available for `OWNER` and `RECEPTIONIST`
6. **Delete room**: Available for `OWNER`
7. **Create reservation**: Available for all roles
8. **Edit reservation**: Available for `OWNER` and `RECEPTIONIST`
9. **Search reservation**: Search by reservation ID or room number
10. **Export CSV**: Generates `habitaciones_export.csv` for rooms

## Roles
- **OWNER**: Full access to rooms and reservations
- **RECEPTIONIST**: Can manage reservations and change room status
- **CUSTOMER**: Can search rooms, create reservations, and search reservations

## Author
JAINER PABON BORJA, CLAN HAMILTON - Cohort 6

## Limitations and Future Improvements
- ❌ No graphical form separation for each role beyond menu options
- ❌ No reservation cancellation flow yet
- ❌ No user administration screen yet
- ❌ Complete unit tests (only basic structure)
- ❌ JDBC transactions for complex operations

## Next Steps
1. Add reservation cancellation and check-in/check-out flows
2. Add transactions for multi-step reservation operations
3. Complete JUnit tests for reservations, login, and DAOs
4. Improve security and move credentials/configuration to safer environment handling
