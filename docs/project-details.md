# Hotel Management System — Full Project Details

> **Purpose of this document:** Provide all technical details, features, architecture, and measurable metrics about this project so that another AI can write a polished, professional CV "Projects" section entry.

---

## 1. Project Overview

| Field | Detail |
|---|---|
| **Project Name** | Grand Luxe Hotel Management System |
| **Course** | Object-Oriented Programming (OOP) |
| **Academic Level** | 2nd Year Computer Science |
| **University** | Misr International University (MIU) |
| **Timeline** | December 2025 – January 2026 |
| **Team Size** | 5 members |
| **Grade** | 15/15 (Full Mark) |
| **Language** | Java |
| **UI Framework** | JavaFX |
| **Data Persistence** | CSV file I/O + Java Object Serialization (`.dat` binary files) |
| **Architecture** | Monolithic desktop application with Role-Based Access Control |

---

## 2. Technology Stack

| Layer | Technologies |
|---|---|
| **Language** | Java (JDK 11+) |
| **GUI Framework** | JavaFX (Scene, Stage, BorderPane, VBox, HBox, TableView, DatePicker, ComboBox, etc.) |
| **Data Binding** | JavaFX Observable properties (`SimpleStringProperty`, `SimpleDoubleProperty`, `SimpleBooleanProperty`), `ObservableList`, `FilteredList` |
| **Persistence** | Dual persistence — CSV text files (`bookings.csv`, `rooms.csv`, `services.csv`, `users.csv`) **and** Java Object Serialization via `ObjectOutputStream`/`ObjectInputStream` (`.dat` files) |
| **Build System** | IntelliJ IDEA project (`.iml` file) |
| **Collections** | `ArrayList`, `HashMap`, Java Streams API with `Collectors` |
| **Date/Time** | `java.time.LocalDate`, `java.util.Date` |

---

## 3. Quantified Metrics

| Metric | Value |
|---|---|
| **Total Source Files** | 15 Java files |
| **Total Lines of Code** | ~3,800+ lines |
| **Number of Classes** | 15 (including inner/static classes and enums) |
| **Number of Enums** | 2 (`UserRole`, `ReservationStatus`) |
| **Interfaces Implemented** | 2 (`Serializable`, custom `File_IO<T>` generic interface) |
| **User Roles Implemented** | 3 (Admin, Receptionist, Guest) |
| **Distinct Dashboard UIs** | 4 (Admin via main system, Receptionist Dashboard, Guest Dashboard, Login Screen) |
| **CRUD Modules** | 5 (Rooms, Reservations/Bookings, Users, Services, Billing) |
| **Report Types** | 4 (Room Analytics, Service Analytics, User/Staff Performance, Financial Reports) |
| **Room Categories** | 3 (Standard, Deluxe, Suite) |
| **Persistence Formats** | 2 (CSV + Java binary serialization) |
| **Data Import/Export** | CSV import & export with `FileChooser` dialogs |

---

## 4. OOP Concepts Demonstrated

### 4.1 Core Pillars

| OOP Concept | Where / How It Was Applied |
|---|---|
| **Abstraction** | `User` is declared as an `abstract class` with an abstract method `displayInfo()`. Concrete subclasses (`Guest`, `Receptionist`) provide their own implementations. The `File_IO<T>` generic interface abstracts file persistence operations. |
| **Inheritance** | `Guest extends User`, `Receptionist extends User` — both inherit common fields (userId, name, email, phone, username, password, role) and methods, then add role-specific behavior. |
| **Polymorphism** | `displayInfo()` is overridden in `Guest` and `Receptionist` with different implementations. The `File_IO<T>` interface is implemented by `User`, `Room`, `Reservation`, and `AdditionalService` — each with type-specific serialization logic. Method overriding is used throughout for role-specific behavior. |
| **Encapsulation** | All model classes use `private` fields with public getter/setter methods. Internal data structures (`allRooms`, `allUsers`, `allReservations`) are `private static` with controlled access via static management methods. |

### 4.2 Additional OOP & Java Concepts

| Concept | Implementation Details |
|---|---|
| **Generics** | `File_IO<T>` interface uses a generic type parameter, implemented as `File_IO<User>`, `File_IO<Room>`, `File_IO<Reservation>`, `File_IO<AdditionalService>` |
| **Interfaces** | Custom `File_IO<T>` interface defining `saveData()` and `loadData()` contracts; `Serializable` interface for binary persistence |
| **Enums** | `UserRole` (Admin, Guest, Receptionist) and `ReservationStatus` (Active, Canceled, Checked_out) |
| **Collections Framework** | `ArrayList`, `HashMap` for O(1) lookups by room number and reservation ID, `ObservableList` and `FilteredList` for reactive UI binding |
| **Java Streams API** | Heavy use of `stream()`, `filter()`, `map()`, `collect()`, `groupingBy()`, `summingDouble()`, `mapToDouble()`, `flatMap()`, `Collectors.counting()`, `Collectors.toList()` for analytics and data aggregation |
| **Lambda Expressions** | Used extensively for event handlers, stream operations, predicates in `FilteredList`, and `Runnable` functional interfaces |
| **Exception Handling** | Comprehensive try-catch blocks throughout all CRUD operations, file I/O, data parsing, and user input validation with user-friendly error alerts |
| **Serialization** | Java Object Serialization (`ObjectOutputStream`/`ObjectInputStream`) with `serialVersionUID` for version control |
| **Static Members** | Static `ArrayList` and `HashMap` collections act as in-memory databases (`allRooms`, `allUsers`, `allReservations`, `allServices`) with static management methods |
| **Inner/Static Classes** | `Booking`, `Room`, `Service`, `User` defined as `public static class` inside `HotelManagementSystem`; `MyReservationRecord`, `RoomRecord`, `ReservationRecord` as static inner classes in dashboard classes |
| **Multithreading** | `Admin.startAdminThread()` spawns a daemon thread for periodic system status checks; `Receptionist.startReceptionistThread()` runs a background availability thread with proper `InterruptedException` handling |
| **Composition** | `Reservation` composes `Guest`, `Receptionist`, `Room`, and a list of `AdditionalService` objects |
| **Association** | `Admin` maintains local lists of `Room`, `Reservation`, `AdditionalService`, and `User` objects alongside delegating to static class methods |

---

## 5. System Architecture & Roles

### 5.1 Role-Based Access Control (RBAC)

The system implements **3 distinct user roles** with different permission levels and UI views:

| Role | Permissions / Features |
|---|---|
| **Admin** | Full system access: Manage Rooms (CRUD), Manage Services (CRUD), Manage Users (CRUD), View Reports & Analytics (4 report categories), Dashboard with real-time KPIs, Manage Bookings, Checkout & Billing, CSV Import/Export |
| **Receptionist** | Operational access: Create/Update/Cancel Reservations, Room Management, Checkout & Billing, Dashboard, Check-in/Check-out guests, View available rooms |
| **Guest** | Self-service access: Book a Room, View personal stay history, Rate completed stays (1-5 star rating system), View profile, Request additional services |

### 5.2 Application Entry Points

The system has **two application entry points**, demonstrating iterative development:

1. **`LoginWindow.java`** — Initial login UI with role-based dashboard routing to separate `AdminDashboard` (via main system), `ReceptionistDashboard`, and `GuestDashboard` classes
2. **`HotelManagementSystem.java`** — Consolidated single-class application with integrated login, sidebar navigation, and all views

---

## 6. Feature Breakdown

### 6.1 Authentication & Authorization
- Role-based login screen with role selector dropdown (Admin / Receptionist / Guest)
- Credential validation against persisted user database
- Session-aware UI: sidebar menu items dynamically adapt based on the logged-in user's role
- Secure logout with automatic data persistence on logout

### 6.2 Reservation Management System
- **Create** reservations with guest name, room selection (with category filter), stay duration, and optional add-on services
- **Update** existing reservations (change room, duration, services) with automatic room status management
- **Cancel** reservations with business rule enforcement (cannot cancel completed or already-cancelled bookings)
- **Real-time room availability tracking** — rooms automatically marked "Occupied" on booking, "Available" on checkout/cancel
- **Category-based room filtering** — filter available rooms by Standard, Deluxe, or Suite before selection
- Dynamic cost calculation: `(room price × nights) + Σ(service charges)` with per-night vs. flat-rate service pricing
- Booking auto-tagging with the creating user's name and creation date

### 6.3 Room Inventory Management
- Full CRUD for rooms with room number, category (Standard/Deluxe/Suite with editable custom types), price, and status
- **Real-time search and filtering** using `FilteredList` — search by room number, type, or status
- Color-coded room status indicators (Green = Available, Red = Occupied, Orange = Maintenance)
- Support for 3 default categories with 10 pre-seeded rooms (6 Standard, 2 Deluxe, 2 Suite)

### 6.4 Additional Services Management (Admin Only)
- Full CRUD for hotel services (e.g., Breakfast, Spa, Parking)
- **Flexible pricing model** — each service supports either per-night charging or flat-rate charging
- Real-time search filtering for services by name
- Services dynamically appear as checkboxes during reservation creation

### 6.5 User Management (Admin Only)
- Full CRUD for system users with auto-incrementing IDs
- Manage name, username, password, and role (ADMIN / RECEPTIONIST / GUEST)
- Edit and delete existing users from a `TableView` with inline form population

### 6.6 Checkout & Billing
- **Active bookings view** — filtered table showing only "Active" reservations
- One-click checkout: sets status to "Completed" and releases the room back to "Available"
- **Checkout history view** — separate filtered table showing all completed reservations
- Automatic total cost calculation including all attached services

### 6.7 Analytics & Reporting Engine (Admin Only)
- **Date-range filtering** with `DatePicker` controls for custom report periods
- **4 report categories in a tabbed interface:**

| Report Tab | Metrics Generated |
|---|---|
| **Rooms** | Most reserved room (with category), highest revenue room, reservation counts by category |
| **Services** | Total service requests, most requested service, estimated revenue per service, highest revenue service |
| **Users** | Receptionist performance (reservations count + revenue per receptionist), top receptionist, guest statistics (reservations + revenue per guest), top guest by count, top guest by revenue |
| **Financials** | Total revenue for period, average revenue per booking, detailed reservation-level line items |

### 6.8 Guest Self-Service Portal
- Personal stay history view filtered to the logged-in guest's bookings
- **1-5 Star Rating System** — guests can rate completed stays via an inline dialog; rating is persisted to the data file
- Book rooms directly as a guest (guest name auto-filled and locked)
- Separate Guest Dashboard UI with profile view, booking form, service request interface, and reservation history

### 6.9 Data Persistence & Import/Export
- **Auto-save on exit** — `Application.stop()` override persists all data automatically
- **Auto-load on startup** — rooms, services, users, and bookings loaded from CSV files on launch, with fallback to defaults if files don't exist
- **CSV Export** — export bookings to a user-selected file location via `FileChooser`
- **CSV Import** — import booking data from external CSV files
- **Dual persistence architecture** — main app uses CSV format; model layer also implements binary Java serialization (`.dat` files) via the `File_IO<T>` interface
- Graceful error handling: missing data files trigger default data initialization rather than crashes

### 6.10 Real-Time Dashboard
- **6 KPI cards** for Admin/Receptionist: Active Guests, Total Revenue, Most Reserved Room, Highest Revenue Room, Total Service Requests, Top Service
- Computed dynamically from live data using Java Streams aggregation
- Guest dashboard shows current reservation info, check-out date, and recent activity timeline

---

## 7. Data Model Summary

```
User (abstract)
├── Guest           — has reservationHistory: ArrayList<Reservation>
└── Receptionist    — can create/cancel/checkout reservations

Room                — has roomNumber, price, category (Room_Category), availability status
Room_Category       — has categoryId, name, description

Reservation         — composes Guest, Receptionist, Room, List<AdditionalService>
                    — has dates, totalPrice, status (enum), rating

AdditionalService   — has id, name, price, requestsCount

Admin               — orchestrator: manages all entities, generates reports, has background monitoring thread

File_IO<T>          — generic interface for save/load persistence
UserRole            — enum: Admin, Guest, Receptionist
ReservationStatus   — enum: Active, Canceled, Checked_out
```

---

## 8. UI/UX Implementation Details

| UI Element | Technology / Approach |
|---|---|
| **Layout System** | `BorderPane` (sidebar + content), `VBox`, `HBox`, `GridPane` |
| **Data Tables** | `TableView` with `PropertyValueFactory` bindings and `FilteredList` for live search |
| **Forms** | `TextField`, `PasswordField`, `ComboBox`, `DatePicker`, `Spinner`, `CheckBox` |
| **Navigation** | Sidebar buttons with hover effects (dynamic CSS style changes on `MouseEntered`/`MouseExited`) |
| **Feedback** | JavaFX `Alert` dialogs (ERROR, WARNING, INFORMATION), inline `Label` feedback |
| **Visual Design** | Card-based dashboard layout, drop shadows, rounded corners, color-coded status indicators, CSS inline styling |
| **Responsiveness** | 1200×800 resolution main app, 1000×700 role-specific dashboards |

---

## 9. Professional & Measurable Outcomes

> Use these bullet points as raw material for the CV entry. They are written to highlight impact, scope, and technical depth.

- **Architected and developed a full-stack desktop Hotel Management System** in Java/JavaFX (~3,800+ LOC across 15 source files), implementing a complete reservation lifecycle from booking through checkout
- **Designed and implemented a Role-Based Access Control (RBAC) system** with 3 distinct user roles (Admin, Receptionist, Guest), each with tailored UI dashboards and permission-scoped functionality
- **Built 5 fully functional CRUD modules** (Rooms, Reservations, Users, Services, Billing) with real-time search/filter capabilities using JavaFX `FilteredList` and `ObservableList` data bindings
- **Engineered a comprehensive analytics engine** generating 4 categories of reports (Room, Service, User Performance, Financial) with configurable date-range filtering using Java Streams API aggregation (`groupingBy`, `summingDouble`, `counting`)
- **Implemented dual data persistence architecture** supporting both CSV text-based storage (for human readability and import/export) and Java binary serialization (for type-safe object persistence), with automatic save-on-exit and load-on-startup
- **Applied all 4 OOP pillars** — Abstraction (abstract `User` class, `File_IO<T>` generic interface), Inheritance (User → Guest/Receptionist hierarchy), Polymorphism (overridden `displayInfo()` and interface implementations), Encapsulation (private fields with controlled accessors)
- **Leveraged advanced Java features** including Generics (`File_IO<T>`), Lambda expressions, Streams API, Multithreading (daemon threads for background monitoring), Enums, Java Serialization with `serialVersionUID`, and the Collections Framework (`HashMap` for O(1) lookups)
- **Built a dynamic billing system** with support for per-night and flat-rate service pricing models, automatic cost calculation, and one-click checkout with room status synchronization
- **Implemented a guest feedback system** with a 1-5 star rating mechanism for completed stays, persisted across sessions
- **Developed CSV import/export functionality** with `FileChooser` dialogs, enabling data portability and backup capabilities
- **Managed room inventory** of 10+ rooms across 3 categories (Standard @ $100/night, Deluxe @ $200/night, Suite @ $500/night) with real-time availability tracking and color-coded status visualization


