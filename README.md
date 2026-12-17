# Event Seat Booking System

A BookMyShow-style full-stack web app where users browse events, pick seats on a live seat map, hold them for 5 minutes, and confirm a booking. The main focus of the project is **preventing double booking** when several users pick the same seat at the same time.

- **Backend (this repo):** Java, Spring Boot, Spring Security (JWT), JPA/Hibernate, MySQL
- **Frontend repo:** https://github.com/Soumithreddi/seat-booking-frontend (HTML, CSS, JavaScript)

## Features

**For customers**
- Register and log in (JWT authentication, passwords hashed with BCrypt)
- Browse events and filter by category
- View the shows for an event (venue, date and time, price)
- Interactive seat map with Available, Held and Booked seats (premium seats cost 1.5x)
- Hold up to 6 seats for 5 minutes with a live countdown
- Leave the page and come back: your held seats and the remaining time are restored
- Confirm a booking, view booking history, cancel a booking (seats are released)

**For admins**
- Create venues and generate a seat layout (rows, seats per row, premium rows)
- Create events and schedule shows (a seat is created for every venue seat)

## How double booking is prevented

1. Every seat of every show is a row in `show_seats` with a status: `AVAILABLE`, `LOCKED` or `BOOKED`.
2. Holding seats runs in a database transaction. A seat can only be held if it is available, its hold has expired, or the same user already holds it.
3. `ShowSeat` has a JPA `@Version` field (optimistic locking). If two users try to take the same seat at the same moment, one update fails and the API returns **409 Conflict** with a clear message.
4. Confirming a booking checks that the seat is still held by that user and that the hold has not expired.
5. A scheduled job (`@Scheduled`, every 60 seconds) releases expired holds.

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot, Spring Web, Spring Data JPA |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Database | MySQL |
| Build | Maven |
| Other | Lombok, Bean Validation |

## Database

Tables: `users`, `venue`, `seat`, `event`, `shows`, `show_seats`, `bookings`, `booking_seats`.
Tables are created automatically by JPA (`ddl-auto=update`).

## API overview

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Create an account, returns a JWT |
| POST | `/api/auth/login` | Public | Log in, returns a JWT |
| GET | `/api/events?category=` | Public | List events |
| GET | `/api/events/{id}` | Public | Event details |
| GET | `/api/events/{id}/shows` | Public | Shows for an event |
| GET | `/api/shows/{id}` | Public | Show details |
| GET | `/api/shows/{id}/seats` | Public | Seat map (marks the caller's own held seats) |
| POST | `/api/shows/{id}/lock` | User | Hold seats for 5 minutes |
| POST | `/api/shows/{id}/release` | User | Release my held seats |
| POST | `/api/bookings` | User | Confirm a booking |
| GET | `/api/bookings/my` | User | My bookings |
| PUT | `/api/bookings/{id}/cancel` | User | Cancel a booking |
| POST | `/api/admin/venues` | Admin | Create a venue |
| POST | `/api/admin/venues/{id}/seats/generate` | Admin | Generate seats for a venue |
| POST | `/api/admin/events` | Admin | Create an event |
| POST | `/api/admin/shows` | Admin | Create a show |

## Run it locally

**Requirements:** JDK 17, Maven (or the included `mvnw`), MySQL 8

1. Create the database:
   ```sql
   CREATE DATABASE seat_booking;
   ```
2. Set these environment variables (the app reads them from `application.properties`):

   | Variable | Example |
   |---|---|
   | `DB_PASSWORD` | your MySQL password |
   | `JWT_SECRET` | a random string of at least 32 characters |
   | `DB_URL` (optional) | `jdbc:mysql://localhost:3306/seat_booking` |
   | `DB_USERNAME` (optional) | `root` |

3. Start the backend:
   ```
   mvnw spring-boot:run
   ```
   It runs on `http://localhost:8080`.
4. Start the frontend from its own repo (for example with the VS Code **Live Server** extension on port 5500).
5. To create an admin, register a user and then run:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'your@email.com';
   ```
   Log in again to get a token with the admin role.

## Screenshots

| Events | Seat map |
|---|---|
| ![Events](docs/screenshots/events.png) | ![Seat map](docs/screenshots/seat-map.png) |

| Seats held with timer | My bookings |
|---|---|
| ![Held seats](docs/screenshots/held-seats.png) | ![My bookings](docs/screenshots/my-bookings.png) |

## Possible improvements

- Admin web page for managing venues, events and shows
- Real payment gateway integration
- Unit and integration tests for the booking service
- Swagger / OpenAPI documentation
- Deployment with Docker

## Author

Patlolla Soumith Reddy | [GitHub](https://github.com/Soumithreddi) | [LinkedIn](https://www.linkedin.com/in/patlolla-soumith-reddy/)
