# Project Report: Smart Expense Tracker

## 1. Introduction & Project Overview
The "Smart Expense Tracker" is a full-stack Java desktop application designed for personal finance management. It provides users with a comprehensive platform to track their expenses, monitor their budgets, and analyze their spending habits through an intuitive and modern dark-themed user interface. The project emphasizes secure data handling, clean architecture, and offline capability.

## 2. Technology Stack
- **Frontend / UI:** Java Swing (with a custom modern dark theme, animated hover buttons, and custom components)
- **Backend / Logic:** Core Java (JDK 11+)
- **Database:** SQLite (embedded relational database)
- **Database Connectivity:** JDBC (Java Database Connectivity)
- **Architecture Pattern:** Model-View-Controller (MVC) / DAO Pattern

## 3. System Architecture
The application follows a layered architecture to ensure separation of concerns, scalability, and maintainability.

- **UI Layer (Presentation):** Built using Java Swing. Comprises various panels (Dashboard, Add Expense, Reports, etc.) and custom UI components. It interacts exclusively with the Service Layer.
- **Service Layer (Business Logic):** Contains classes like `AuthService` and `ExpenseService`. It handles input validation, business rules, and communicates between the UI and DAO layers.
- **DAO Layer (Data Access Object):** Contains classes like `UserDAO` and `ExpenseDAO`. It handles all direct database interactions using parameterized SQL queries.
- **Data Layer:** The offline SQLite database (`expense_tracker.db`) that persists user and expense data.

Additionally, a **Singleton Session Manager** (`SessionManager`) is utilized to maintain the globally logged-in user state across different views.

## 4. Key Features
- **User Authentication:** Secure user registration, login, and logout functionality.
- **Expense CRUD Operations:** Users can easily Add, Read, Update, and Delete individual expenses.
- **Categorization:** Expenses can be organized into predefined categories (Food, Travel, Shopping, Bills, Others).
- **Interactive Dashboard:** Displays Key Performance Indicators (KPIs), a breakdown of recent transactions, and category-wise spending.
- **Analytics & Reporting:** Visual analytical tools including custom-built Pie Charts and Bar Charts (using Java2D, without external charting libraries).
- **Smart Suggestions & Budget Alerts:** Provides actionable insights based on spending patterns and alerts the user if their monthly budget is exceeded.
- **Search & Filtering:** Advanced filtering capabilities to find expenses by keyword, specific category, or date range.
- **Data Export:** Functionality to export the filtered expense list into a CSV format for external use (`CSVExporter`).

## 5. Security Implementation
The project incorporates several security measures to protect user data:
- **Password Hashing:** User passwords are encrypted using SHA-256 algorithm combined with a random 16-byte salt, ensuring passwords are never stored in plain text.
- **SQL Injection Prevention:** All database transactions and queries utilize JDBC `PreparedStatement`, mitigating the risk of SQL injection attacks.
- **Data Integrity:** Database constraints (like `UNIQUE` for email addresses) ensure data uniqueness and integrity at the database level.
- **Input Validation:** Rigorous validation is performed in the Service layer before data is committed to the database.

## 6. Database Schema
The relational database utilizes two primary tables with a one-to-many relationship:

**Table: `users`**
- `id` (Primary Key, Auto-increment)
- `name` (Text)
- `email` (Text, Unique)
- `password` (Text, Hashed)
- `monthly_budget` (Real, Default 0)
- `created_at` (Timestamp)

**Table: `expenses`**
- `id` (Primary Key, Auto-increment)
- `user_id` (Foreign Key referencing `users(id)`)
- `amount` (Real)
- `category` (Text)
- `date` (Text, Format: YYYY-MM-DD)
- `note` (Text)
- `created_at` (Timestamp)

## 7. User Interface Design
The application features a modern, premium dark theme. 
- **Color Palette:** Deep purple/navy backgrounds (`#0a0a19`, `#181838`) with prominent accent colors (Purple `#7c5ce8`, Blue `#3b82f6`) and semantic feedback colors (Success Green, Danger Red).
- **Typography:** Clean, modern font selections (Segoe UI) prioritize readability and a sleek look.
- **Components:** Custom `RoundedButton` and `RoundedPanel` implementations provide a softer, dynamic feel with micro-animations on hover states.
