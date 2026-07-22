# Grand Luxe Hotel Management System

A desktop Object-Oriented Hotel Management System built in Java and JavaFX, featuring Role-Based Access Control (RBAC), multi-category analytics reporting, dynamic billing, dual data persistence (CSV and Java Object Serialization), and a guest self-service portal.

Developed as a term project for the Object-Oriented Programming (OOP) course at Misr International University (MIU), receiving a full mark score (15/15).

---

## Key Highlights

- **Role-Based Access Control (RBAC)**: Custom operational views and permission levels for Admin, Receptionist, and Guest roles.
- **5 Comprehensive CRUD Modules**: Integrated management for Rooms, Reservations, System Users, Additional Services, and Billing.
- **Advanced Analytics Engine**: Streams-driven reporting across 4 categories (Room Occupancy, Service Utilization, Staff/Guest Activity, and Financial Metrics) with custom date-range filtering.
- **Dual Data Persistence**: Seamless support for human-readable CSV import/export alongside binary Java Object Serialization (`.dat`).
- **Dynamic Cost Calculation & Billing**: Supports per-night and flat-rate service charges, real-time room availability status updates, and one-click checkout.
- **Guest Self-Service Portal**: Guest profile management, direct room booking, service requests, and a 1-5 star stay rating system.

---

## Technical Stack

| Layer | Technologies |
|---|---|
| **Language** | Java (JDK 11+) |
| **GUI Framework** | JavaFX (BorderPane, TableView, FilteredList, DatePicker, ComboBox, Scene) |
| **Data Binding** | JavaFX Observable Properties (`SimpleStringProperty`, `SimpleDoubleProperty`), `ObservableList`, `FilteredList` |
| **Data Persistence** | CSV File I/O (`bookings.csv`, `rooms.csv`, `services.csv`, `users.csv`) and Java Serialization (`ObjectOutputStream`/`ObjectInputStream`) |
| **Collections & Queries** | Java Collections Framework (`ArrayList`, `HashMap`), Java Streams API |
| **Concurrency** | Multithreaded background monitoring (Daemon Threads) |

---

## Quantified Project Metrics

| Metric | Detail |
|---|---|
| **Academic Grade** | 15/15 (Full Mark) |
| **Codebase Size** | ~3,800+ Lines of Code across 15 Java source files |
| **User Roles** | 3 (Admin, Receptionist, Guest) |
| **Distinct Dashboards** | 4 (Admin, Receptionist Dashboard, Guest Dashboard, Login Screen) |
| **CRUD Modules** | 5 (Rooms, Bookings, Users, Services, Checkout & Billing) |
| **Analytics Reports** | 4 Categories (Rooms, Services, Staff Performance, Financials) |
| **Room Categories** | 3 (Standard @ $100/night, Deluxe @ $200/night, Suite @ $500/night) |
| **Persistence Formats** | 2 (CSV Text Format + Java Binary Serialization) |

---

## System Architecture & User Roles

### Role-Based Permissions

1. **Admin**: Full administrative authority. Manages rooms, services, system users, and bookings. Accesses the real-time KPI dashboard, date-filtered analytics engine, and CSV import/export tools.
2. **Receptionist**: Operational authority. Handles walk-in and phone reservations, manages active guest check-ins/check-outs, updates room availability, and processes billing.
3. **Guest**: Self-service access. Explores available room categories, submits new bookings, requests additional hotel services, views stay history, and submits 1-5 star ratings for completed stays.

### Class Relationship Overview

```
User (abstract)
├── Guest           (Manages guest profile & personal stay history)
└── Receptionist    (Executes check-ins, check-outs & room status updates)

Room                (Tracks room number, price, category & occupancy status)
Room_Category       (Defines category metadata: Standard, Deluxe, Suite)

Reservation         (Composes Guest, Receptionist, Room & List<AdditionalService>)
                    (Calculates stay costs, dates, status & guest rating)

AdditionalService   (Defines service pricing model: Flat-rate vs. Per-night)

Admin               (System orchestrator, report generator & background monitor)

File_IO<T>          (Generic interface defining persistence contracts)
UserRole            (Enum: Admin, Guest, Receptionist)
ReservationStatus   (Enum: Active, Canceled, Checked_out)
```

---

## Object-Oriented Design & Principles

The system was designed to showcase object-oriented design principles and advanced Java capabilities:

### Core OOP Pillars

- **Abstraction**:
  - `User` is an `abstract class` defining mandatory contracts like `displayInfo()`.
  - Generic interface `File_IO<T>` abstracts data persistence across entities.
- **Inheritance**:
  - `Guest` and `Receptionist` extend `User`, inheriting base attributes (`userId`, `name`, `email`, `phone`, `username`, `password`, `role`) while introducing role-specific functionality.
- **Polymorphism**:
  - Method overriding on `displayInfo()` across subclasses.
  - Implementations of `File_IO<T>` (`File_IO<User>`, `File_IO<Room>`, `File_IO<Reservation>`, `File_IO<AdditionalService>`) supply entity-specific serialization routines.
- **Encapsulation**:
  - Model attributes are encapsulated with `private` or `protected` visibility and accessed via getters and setters. Static dataset access is controlled via dedicated class methods.

### Key Java Implementation Patterns

- **Generics**: Type-safe generic persistence interface `File_IO<T>`.
- **Java Streams API**: Complex aggregate queries using `filter()`, `map()`, `collect()`, `groupingBy()`, `summingDouble()`, and `Collectors.counting()` to generate real-time metrics without external database engines.
- **Reactive UI Search**: Live table filtering powered by `FilteredList` and `ObservableList` bindings connected to search inputs.
- **Multithreading**: Concurrency utilizing background daemon threads (`startAdminThread`, `startReceptionistThread`) for automated availability checks and system status monitoring.
- **Java Serialization**: Custom object serialization implementing `Serializable` with explicit `serialVersionUID` maintenance.

---

## Repository Structure

```
.
├── docs/
│   ├── UML_Diagram.svg       # Architecture & Class Diagram
│   └── project-details.md    # In-depth technical specification
├── src/
│   ├── AdditionalService.java
│   ├── Admin.java
│   ├── File_IO.java
│   ├── Guest.java
│   ├── GuestDashboard.java
│   ├── HotelManagementSystem.java
│   ├── LoginWindow.java
│   ├── Receptionist.java
│   ├── ReceptionistDashboard.java
│   ├── Reservation.java
│   ├── ReservationStatus.java
│   ├── Room.java
│   ├── Room_Category.java
│   ├── User.java
│   └── UserRole.java
├── .gitignore
├── Project FInal.iml
└── README.md
```

---

## Getting Started

### Prerequisites

- **Java Development Kit (JDK)**: Version 11 or higher.
- **JavaFX SDK**: Version 17+ or matching your JDK installation.
- **IDE**: IntelliJ IDEA, Eclipse, or VS Code configured with JavaFX support.

### Compilation and Running

#### Option 1: IntelliJ IDEA (Recommended)

1. Open IntelliJ IDEA and choose **Open Project**.
2. Select the repository root folder.
3. Verify that JavaFX libraries are added to the Project Structure (`File > Project Structure > Libraries`).
4. Set the VM Options in your Run Configuration if required:
   ```bash
   --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```
5. Run `HotelManagementSystem.java` or `LoginWindow.java`.

#### Option 2: Command Line

```bash
# Compile all source files with JavaFX on classpath
javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -d out src/*.java

# Run the main application
java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -cp out HotelManagementSystem
```

---

## Documentation Links

For further technical detail and design diagrams, consult the `docs/` folder:

- [System Class Diagram (UML)](docs/UML_Diagram.svg)
- [Comprehensive Specification](docs/project-details.md)

---

## Academic Information

- **Institution**: Misr International University (MIU)
- **Course**: Object-Oriented Programming (CSC201 / OOP)
- **Academic Year**: 2nd Year Computer Science
- **Project Grade**: 15 / 15 (Full Mark)
- **Timeline**: December 2025 – January 2026
