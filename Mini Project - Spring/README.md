# Parking Slot Booking System

A simple, beginner-friendly Parking Slot Booking System built with **Spring Boot**, **Java 25**, **MySQL**, and a vanilla **HTML/CSS/JavaScript** frontend.

## Tech Stack
- **Backend:** Java 25, Spring Boot 3.5.x
- **ORM:** Spring Data JPA / Hibernate
- **Database:** MySQL
- **Frontend:** HTML5, CSS3, JavaScript (Fetch API)
- **Build Tool:** Maven

---

## Prerequisites
1. **Java Development Kit (JDK 25 or 21+)** installed and configured in your `PATH`.
2. **MySQL Server** installed and running on `localhost:3306`.
3. **Apache Maven** installed (or open directly in IntelliJ IDEA).

---

## Database Configuration
Open [application.properties](file:///src/main/resources/application.properties) and update your MySQL credentials if they differ from the defaults:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/parking_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```
*Note: Hibernate automatically creates the `parking_slots` and `bookings` tables on startup via `spring.jpa.hibernate.ddl-auto=update`.*

---

## How to Run

### Option 1: Using IntelliJ IDEA (Recommended for College Projects)
1. Open IntelliJ IDEA -> **Open** -> Select `Mini Project - Spring` folder.
2. IntelliJ will detect `pom.xml` and download dependencies automatically.
3. Ensure Project SDK is set to **Java 25** (or compatible JDK) in **File -> Project Structure -> Project**.
4. Run `ParkingSystemApplication.java` (`src/main/java/com/parking/system/ParkingSystemApplication.java`).

### Option 2: Using Maven in Terminal
```bash
mvn clean spring-boot:run
```

---

## Accessing the Application
Once the server starts on port `8080`:
- Open your browser and go to: **`http://localhost:8080/`**

---

## REST API Endpoints

### Parking Slots
- `GET /api/slots` - List all parking slots
- `GET /api/slots/available` - List available parking slots
- `GET /api/slots/{id}` - Get slot by ID
- `GET /api/slots/summary` - Get dashboard counts
- `POST /api/slots` - Create a new slot
- `PUT /api/slots/{id}` - Update slot details
- `DELETE /api/slots/{id}` - Delete a slot

### Bookings
- `GET /api/bookings` - List all bookings
- `GET /api/bookings/{id}` - Get booking by ID
- `POST /api/bookings` - Book a slot (automatically marks slot as `Booked`)
- `PUT /api/bookings/{id}` - Update a booking
- `DELETE /api/bookings/{id}` - Cancel booking (automatically restores slot to `Available`)
