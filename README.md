# RIBBONS

**Rental Inventory for Bridal Boutiques' Order Navigation System**
A console-based rental management system for Lolita Rental Bridal Boutique.

## Tech Stack

- Java 21 (Maven)
- MariaDB / MySQL (XAMPP)
- JDBC, jBCrypt

## Setup

1. Start **Apache** and **MySQL** in XAMPP.
2. In phpMyAdmin, create a database named `ribbons_db`.
3. Import `database/ribbons_db.sql`.
4. Open the project in IntelliJ and run `App.java`.

Default login: **admin / admin123** (change it after the first login)

## Features

**Admin**
- Manage Users, Customers, Categories, Sizes, Events, Event Categories, Items
- All Staff features
- Reports (revenue, payments, rental and item status, top rented items)

**Staff**
- Manage Customers and Items
- Create, pick up, and cancel Rentals
- Record Payments (Cash / GCash)
- Process Returns (late fee, damage fee)
- Item Recommendations by event
- Print Receipt

## Rental Flow

Create Rental → Pay Deposit and Rental Fee → Pick-up → Return → Pay Fees / Refund Deposit

## Project Structure

```
src/main/java/com/joysistvi/ribbons/
├── App.java       entry point and menus
├── config/        database connection
├── model/         data classes and enums
├── repository/    SQL queries (JDBC)
├── service/       validation and business rules
└── view/          console screens
```

## Team (B426 Group 4)

- Kim
- Junric
- Joshua
- Ced