# Hotel Reservation System (Java, OOP + File I/O)

Console-based hotel reservation system built for TASK 4.

## Features
- Search available rooms, filter by category (Standard / Deluxe / Suite)
- Book a room (guest details + check-in/check-out dates)
- Cancel a reservation (frees the room again)
- Payment simulation (Card / UPI / Net Banking, ~95% success rate)
- View booking details by Reservation ID, and view all reservations
- Persistence via CSV files (`data/rooms.csv`, `data/reservations.csv`) — no external DB needed, but the FileStorage class can be swapped for JDBC easily

## Class Design (OOP)
| Class | Responsibility |
|---|---|
| `RoomType` (enum) | Room categories + base price/night |
| `Room` | Room number, type, availability |
| `Guest` | Guest name & phone |
| `ReservationStatus` (enum) | BOOKED / CANCELLED |
| `Reservation` | Booking record: room, guest, dates, amount, status, payment ref |
| `PaymentSimulator` | Simulates a payment gateway |
| `FileStorage` | Reads/writes rooms & reservations as CSV (File I/O) |
| `HotelService` | Core business logic: search, book, cancel, persist |
| `Main` | Console menu, user interaction |

20 rooms are auto-seeded on first run (101-110 Standard, 111-116 Deluxe, 117-120 Suite).

## How to Compile & Run
```bash
javac -d out src/hotel/*.java
cd out
java hotel.Main
```

Data is saved to `data/rooms.csv` and `data/reservations.csv` (relative to wherever you run it from), and reloads automatically next time you start the app.

## Sample Menu
```
1. Search Available Rooms
2. Book a Room
3. Cancel a Reservation
4. View Booking Details (by Reservation ID)
5. View All Reservations
6. View All Rooms (Admin view)
0. Exit
```
