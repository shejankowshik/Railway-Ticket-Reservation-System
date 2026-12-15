# Railway Ticket Reservation System

A Java Swing desktop application for an OOP lab project. It keeps the original beginner-friendly Swing and service classes and stores data in local TXT files. No database or external library is required.

## Requirements

- JDK 21
- IntelliJ IDEA Community or Ultimate

## Admin features

- Demo login: `admin` / `admin123`
- Add and edit trains, routes, departure and arrival times
- Add 2 or 3 intermediate stations and configure their arrival times in route order (`HH:mm`)
- Enter a separate AC and Non-AC fare for every pair of consecutive stations
- Deactivate a train and reactivate it later; inactive trains cannot be booked
- Permanently delete a selected train and its schedules when it has no reservation history; trains with booking history must be deactivated to preserve records
- Create schedules for today or a future date
- View passengers, reservations, tickets, and reports; cancel reservations

Enter intermediate station times and fares in route order, separated by commas. Times use the 24-hour `HH:mm` format. For a route with three consecutive sections, for example, enter fares `200, 100, 300`; a Dhaka-to-third-station fare is calculated by adding the first two section fares. Overnight timetables may pass midnight.

## Passenger features

- Register, log in, and update a profile
- Search from any station to a later station along the route and view the full route timetable
- Book today or a future date
- Choose AC or Non-AC and select up to four seats in one booking
- View and cancel personal reservations

The seat map uses green for available seats, red for booked seats, and blue for selected seats. A seat already booked for an overlapping part of the same train's journey date cannot be selected. The same seat can be booked by another passenger for a non-overlapping section.

## Fixed seat layout

Every train has exactly 200 seats:

- AC Coach 1: 50 seats (`AC1-01` to `AC1-50`)
- AC Coach 2: 50 seats (`AC2-01` to `AC2-50`)
- Non-AC Coach 1: 50 seats (`NAC1-01` to `NAC1-50`)
- Non-AC Coach 2: 50 seats (`NAC2-01` to `NAC2-50`)

## Booking dates and schedules

Passengers may search from today onward. Searching an active train for a date automatically creates its schedule if needed. Admins may also add schedules manually. There is no artificial upper date limit.

## Run in IntelliJ IDEA

1. Extract the ZIP.
2. Open the `RailwayTicketReservationSystem` folder in IntelliJ IDEA.
3. Set the Project SDK to JDK 21.
4. Mark `src` as Sources Root if IntelliJ does not detect it automatically.
5. Open `src/railway/Main.java` and run `main()`.

## Multithreading demonstration

Passenger train searches run on a background `Thread` using `TrainSearchTask`, which implements `Runnable`. The task sends its results back to Swing's Event Dispatch Thread before updating the screen. `RailwayService` synchronizes shared data operations so simultaneous booking tasks in this app cannot reserve the same seat twice. The data remains local to this running application and is not shared between laptops.

## Java and OOP concepts

The project demonstrates classes and objects, encapsulation, abstraction, inheritance, method overriding and overloading, constructors, interfaces, collections, exception handling, TXT file I/O, Swing event handling, `Runnable`, `Thread`, and synchronization.

## Local TXT storage

The application locates the project folder from its `src/railway` source directory and saves data in the project-level `data` folder: `trains.txt`, `passengers.txt`, `schedules.txt`, and `reservations.txt`. This keeps the files with the project when it is moved to another laptop. Back up the folder before manually editing it. Older train rows without intermediate times remain readable and show “time not set” until an admin edits them. Older flat-fare rows remain readable; older numeric seat numbers are migrated to coach-seat names, and old reservations without station segments continue to occupy the full route.

## Limitations

This is an educational single-computer application. It does not provide network-wide concurrent booking, payment processing, secure password hashing, or official railway timetable integration. Demo passwords are stored locally in plain text.

