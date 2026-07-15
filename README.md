# 💰 Smart Expense Tracker

A **full-stack Java desktop application** for personal finance management with a modern dark-themed UI.

---

## 🚀 How to Run (Step by Step)

### Prerequisites
- **JDK 11 or higher** installed (JDK 26 is configured by default in build.ps1)
- **Internet connection** (for first-time SQLite driver download)
- **Windows OS** (scripts are .bat/.ps1)

### Steps
```
1. Double-click  build.bat       ← downloads SQLite JDBC + compiles all Java
2. Double-click  run.bat         ← launches the application
```

The SQLite database (`expense_tracker.db`) is created automatically on first run.

---

## 📁 Project Structure

```
java 3 project/
├── src/com/expense/
│   ├── main/          Main.java          ← App entry point
│   ├── model/         User.java          ← Data models
│   │                  Expense.java
│   ├── db/            DatabaseManager.java  ← SQLite connection
│   ├── dao/           UserDAO.java          ← Database queries
│   │                  ExpenseDAO.java
│   ├── service/       AuthService.java      ← Business logic
│   │                  ExpenseService.java
│   ├── util/          PasswordUtil.java     ← SHA-256 password hashing
│   │                  SessionManager.java   ← Login session state
│   │                  CSVExporter.java      ← Export to CSV
│   └── ui/
│       ├── UITheme.java             ← Color palette & fonts
│       ├── LoginScreen.java         ← Login UI
│       ├── SignupScreen.java        ← Registration UI
│       ├── MainWindow.java          ← Sidebar + CardLayout shell
│       ├── components/
│       │   ├── RoundedButton.java   ← Animated hover button
│       │   ├── RoundedPanel.java    ← Card container
│       │   └── StatsCard.java       ← KPI metric widget
│       └── panels/
│           ├── DashboardPanel.java  ← Overview + stats
│           ├── AddExpensePanel.java ← Add/Edit form
│           ├── ExpenseListPanel.java← Searchable table
│           └── ReportsPanel.java   ← Pie + Bar charts
├── lib/               sqlite-jdbc-*.jar   ← Auto-downloaded
├── out/               Compiled .class files
├── build.ps1          PowerShell build script
├── build.bat          One-click build
└── run.bat            One-click run
```

---

## 🏗️ Architecture

```
UI Layer  →  Service Layer  →  DAO Layer  →  SQLite DB
(Swing)      (AuthService,     (UserDAO,      (expense_tracker.db)
             ExpenseService)    ExpenseDAO)
```

- **MVC Pattern**: UI panels interact only with Services, never directly with DAOs
- **Singleton Session**: `SessionManager` holds the logged-in user globally
- **DAO Pattern**: Each entity has its own DAO with parameterized prepared statements

---

## 🔐 Security

| Feature | Implementation |
|---------|---------------|
| Password Hashing | SHA-256 + random 16-byte salt |
| No SQL Injection | All queries use `PreparedStatement` |
| Duplicate Email | Prevented at DB level (`UNIQUE` constraint) |
| Input Validation | Done in `AuthService` and `ExpenseService` |

---

## ✨ Features

| Feature | Details |
|---------|---------|
| **Authentication** | Signup / Login / Logout with hashed passwords |
| **Expense CRUD** | Add, Edit, Delete with validation |
| **Categories** | Food 🍕 Travel ✈ Shopping 🛒 Bills 💡 Others 📦 |
| **Dashboard** | 4 KPI cards + recent transactions + category breakdown |
| **Smart Suggestions** | Insight text based on spending patterns |
| **Budget Alerts** | Warning when monthly budget is exceeded |
| **Search & Filter** | By keyword, category, and date range |
| **Analytics** | Custom Pie Chart + Bar Chart (Java2D, no external libs) |
| **CSV Export** | Export filtered expense list |
| **Dark Theme** | Deep purple/navy palette with Segoe UI fonts |

---

## 🗄️ Database Schema

```sql
CREATE TABLE users (
  id             INTEGER PRIMARY KEY AUTOINCREMENT,
  name           TEXT    NOT NULL,
  email          TEXT    UNIQUE NOT NULL,
  password       TEXT    NOT NULL,   -- SHA-256 + salt
  monthly_budget REAL    DEFAULT 0,
  created_at     TEXT    DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE expenses (
  id         INTEGER PRIMARY KEY AUTOINCREMENT,
  user_id    INTEGER NOT NULL,
  amount     REAL    NOT NULL,
  category   TEXT    NOT NULL,
  date       TEXT    NOT NULL,       -- YYYY-MM-DD
  note       TEXT,
  created_at TEXT    DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## 🧪 Sample Data (paste in SQLite shell to test)

```sql
-- Test user: email=test@test.com, password=password123
INSERT INTO users (name, email, password, monthly_budget) VALUES
('Radha Demo', 'test@test.com', 'abc123:placeholder', 5000);

INSERT INTO expenses (user_id, amount, category, date, note) VALUES
(1, 450.00, 'Food',     '2026-04-15', 'Dinner at restaurant'),
(1, 1200.00,'Shopping', '2026-04-12', 'New shoes'),
(1, 850.00, 'Bills',    '2026-04-01', 'Electricity bill'),
(1, 320.00, 'Travel',   '2026-04-10', 'Auto rickshaw fares'),
(1, 560.00, 'Food',     '2026-04-18', 'Groceries');
```
> Note: Create an account via the app signup form instead. This data uses a placeholder hash.

---

## 🎨 UI Color Palette

| Element | Color |
|---------|-------|
| Background | `#0a0a19` |
| Cards | `#181838` |
| Accent Purple | `#7c5ce8` |
| Accent Blue | `#3b82f6` |
| Success Green | `#34d399` |
| Danger Red | `#f85149` |
| Text Primary | `#f0f4ff` |

---

*Built with Java Swing + SQLite JDBC · No Spring Boot required · Runs on JDK 11+*
