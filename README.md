# Smart Blood Donor & Emergency Blood Request System

A professional Java SE desktop application for managing blood donors and emergency blood requests, built with Swing, JDBC, MySQL, MVC architecture, and the DAO pattern.

---

## Features

| Module | Functionality |
|---|---|
| **Authentication** | Login, Registration, Role-Based Access (Admin / User) |
| **Donor Management** | Add, Edit, Delete, Search by Blood Group, Keyword Search |
| **Blood Requests** | Create Emergency Request, View Requests, Update Status |
| **Admin Dashboard** | Manage All Users, Donors, and Requests |

---

## Prerequisites

| Requirement | Details |
|---|---|
| **Java JDK** | 17 or newer (`java --version` to check) |
| **MySQL Server** | 8.0 or newer, running locally |
| **MySQL Connector/J** | Download from https://dev.mysql.com/downloads/connector/j/ |

---

## Project Structure

```
Smart Blood Donor & Emergency Blood Request System/
├── schema.sql                  ← Run this in MySQL first
├── build.bat                   ← Windows compile + run script
├── lib/
│   └── mysql-connector-j-x.x.x.jar   ← Place the JAR here
├── out/                        ← Compiled classes (auto-created)
└── src/
    ├── database/
    │   └── DatabaseConnection.java    ← JDBC singleton
    ├── model/
    │   ├── User.java
    │   ├── Donor.java
    │   └── BloodRequest.java
    ├── dao/
    │   ├── DAOException.java
    │   ├── UserDAO.java
    │   ├── DonorDAO.java
    │   └── BloodRequestDAO.java
    ├── service/
    │   ├── ServiceException.java
    │   ├── UserService.java
    │   ├── DonorService.java
    │   └── BloodRequestService.java
    ├── ui/
    │   ├── UIConstants.java           ← Design system
    │   ├── LoginFrame.java
    │   ├── RegisterFrame.java
    │   ├── MainFrame.java
    │   ├── DashboardPanel.java
    │   ├── DonorManagementPanel.java
    │   ├── BloodRequestPanel.java
    │   └── AdminUsersPanel.java
    └── main/
        └── App.java                   ← Entry point
```

---

## Setup Instructions

### Forgot MySQL Root Password?

Right-click **`reset_mysql_root_password.bat`** and choose **Run as administrator**.
It will reset the local MySQL `root` password and update `db.properties` for
this project. Press Enter when it asks for a password to use `admin123`.

### Step 1 — Import the Database

Open **MySQL Workbench** or your MySQL client and run:

```sql
source C:\path\to\project\schema.sql;
```

Or from the terminal:

```bash
mysql -u root -p < schema.sql
```

This creates the `blood_donor_system` database with all tables and a default admin account.

### Step 2 — Configure the DB Connection

You can configure database credentials in one of three ways:

1. Set environment variables (recommended):

```bat
setx BLOOD_DB_URL "jdbc:mysql://localhost:3306/blood_donor_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
setx BLOOD_DB_USER "root"
setx BLOOD_DB_PASSWORD "your_mysql_password"
```

2. Edit the included `db.properties` file in the project root:

```properties
BLOOD_DB_URL=jdbc:mysql://localhost:3306/blood_donor_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
BLOOD_DB_USER=root
BLOOD_DB_PASSWORD=your_mysql_password
```

Replace `your_mysql_password` with the password you use when logging in to
MySQL Workbench. If your root account really has no password, leave the value
empty after `BLOOD_DB_PASSWORD=`.

3. Edit `src/database/DatabaseConnection.java` directly if needed.

If the app cannot connect during startup, it will now prompt you for MySQL URL, username, and password.

Then restart your terminal or IDE so the new environment variables take effect.

### Step 3 — Add the MySQL Connector JAR

1. Download **mysql-connector-j-x.x.x.jar** from:  
   https://dev.mysql.com/downloads/connector/j/
2. Create a `lib/` folder in the project root.
3. Place the downloaded `.jar` file inside `lib/`.

### Step 4 — Build & Run

Double-click **`build.bat`**. It will:

- check Java and the MySQL connector JAR,
- ask for your MySQL password if `db.properties` is not configured,
- import `schema.sql` automatically when `mysql.exe` is available,
- compile the Java files,
- launch the app.

Or run from the terminal:

```bat
build.bat
```

---

## Default Login Credentials

| Role | Username | Password |
|---|---|---|
| **Admin** | `admin` | `admin123` |

> ⚠️ Change the admin password after first login.

---

## Architecture Overview

```
UI Layer (Swing JFrame/JPanels)
        ↓
Service Layer (Business Logic + Validation)
        ↓
DAO Layer (PreparedStatement + JDBC)
        ↓
MySQL Database
```

- **Model** – Plain Java Beans (User, Donor, BloodRequest)
- **DAO** – All SQL via `PreparedStatement` (SQL-injection proof)
- **Service** – Validates inputs, enforces business rules
- **UI** – Custom-painted Swing components with dark crimson theme

---

## Blood Group Compatibility Reference

| Patient Group | Can Receive From |
|---|---|
| A+ | A+, A-, O+, O- |
| B+ | B+, B-, O+, O- |
| O+ | O+, O- |
| AB+ | All groups (**Universal Recipient**) |
| O- | O- only (**Universal Donor**) |

//administrator login
User name:admin/Ayub
Password:admin123/@ahossain

//regular user login
User name:ahossain
Password:ahossain