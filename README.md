# 🏨 Grand Hotel Management System

**Author: Arnav Bansal**

A full-featured Hotel Management desktop application built with **JavaFX 21**, **Maven**, and **SQLite (JDBC)**.

---

## ✅ Features

| Feature | Details |
|---|---|
| **Room Management** | Add rooms, view all / available, colour-coded status |
| **Customer Management** | Register customers, live search |
| **Booking System** | Book rooms with date pickers, live cost preview, prevent double-booking |
| **Checkout** | One-click checkout with popup invoice |
| **Billing / Invoices** | Full invoice history, receipt preview, print to .txt, export to CSV |
| **Persistent Storage** | SQLite database via JDBC — survives restarts |
| **Dashboard** | Live stats: total/available/occupied rooms, customers, active & total bookings |
| **Dark Mode** | Toggle between light and dark themes via sidebar |
| **Welcome Popup** | Greets "Arnav Bansal" on every application start |

---

## 🚀 Quick Start

### Requirements

- **Java 17+** (Java 21 recommended)
- **Maven 3.8+**

### Run the application

```bash
cd hotel-management
mvn clean install
mvn javafx:run
```

### Build a standalone JAR

```bash
mvn package
java -jar target/hotel-management-1.0.0.jar
```

---

## 🗂 Project Structure

```
hotel-management/
├── pom.xml
└── src/main/
    ├── java/
    │   ├── module-info.java
    │   └── com/hotel/
    │       ├── MainApp.java
    │       ├── model/
    │       │   ├── Room.java
    │       │   ├── Customer.java
    │       │   ├── Booking.java
    │       │   └── Invoice.java
    │       ├── dao/
    │       │   ├── DatabaseManager.java
    │       │   ├── RoomDAO.java
    │       │   ├── CustomerDAO.java
    │       │   └── BookingDAO.java
    │       ├── service/
    │       │   ├── RoomService.java
    │       │   ├── CustomerService.java
    │       │   └── BookingService.java
    │       └── controller/
    │           ├── MainController.java
    │           ├── DashboardController.java
    │           ├── RoomsController.java
    │           ├── CustomersController.java
    │           ├── BookingsController.java
    │           └── BillingController.java
    └── resources/com/hotel/
        ├── fxml/
        │   ├── MainView.fxml
        │   ├── DashboardView.fxml
        │   ├── RoomsView.fxml
        │   ├── CustomersView.fxml
        │   ├── BookingsView.fxml
        │   └── BillingView.fxml
        └── css/
            ├── styles.css   ← Light theme (Teal accent)
            └── dark.css     ← Dark mode overrides
```

---

## 🎨 UI Changes vs Original

| What changed | Details |
|---|---|
| **Colour theme** | Replaced original theme with **Teal (#0d9488)** primary + slate sidebar |
| **Button style** | Rounded corners (8px radius), drop shadows, hover/pressed feedback |
| **Dark mode** | Redesigned dark palette with deep navy backgrounds and teal-400 accents |
| **Dashboard** | Brand-new stat cards with colour-coded backgrounds and large number display |
| **Label rename** | "Add Customer" → **"Register Customer"** |
| **Welcome popup** | Greets "Arnav Bansal" on startup |
| **Spacing/layout** | Increased padding and gaps throughout; form fields grouped in GridPane |
| **Typography** | Segoe UI / Helvetica Neue stack; page titles at 22px, card values at 36px |

---

## 🗄 Database

`hotel_management.db` is created automatically on first run.
Tables: `rooms`, `customers`, `bookings`, `invoices`
10 rooms seeded by default (Single, Double, Deluxe, Suite).

---

## 🧾 Billing

- 18% GST on all invoices
- Receipt saved as `Invoice_<id>_<customer>.txt` to home folder
- Full CSV export of all invoices
