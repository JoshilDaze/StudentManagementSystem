# 🎓 SIAS — Student Information & Administration System

> A scalable, modular, OOP-driven desktop application for managing 1,000+ student records.  
> Built with **Java Swing · MySQL · MVC Architecture**

---

## ✨ Features

| Feature | Details |
|---|---|
| **Dashboard** | Live stat cards (total, active, graduated, avg CGPA) + animated department bar chart |
| **Instant Search** | Real-time full-text search across ID, name, email, phone, department, status |
| **Advanced Filter** | Filter by department, status, and year of study (combinable with search) |
| **Add / Edit Student** | Validated modal form with photo upload, auto-generated Student ID |
| **Student Profile** | Read-only profile card with avatar, status badge, and all fields |
| **Delete with Confirm** | Cascading delete with audit trail |
| **Export CSV** | BOM-encoded UTF-8 CSV compatible with Excel & Google Sheets |
| **Export HTML** | Styled HTML report with stat summary and full table |
| **Export Text** | Plain-text summary report |
| **Audit Log** | All add / edit / delete operations logged to the `audit_log` DB table |
| **Connection Pool** | 10-connection MySQL pool with validation |
| **Splash Screen** | Animated startup splash with progress bar |

---

## 🏗 Architecture (MVC)

```
com.sias/
├── Main.java                       ← Entry point, splash, SwingWorker boot
│
├── model/
│   ├── Student.java                ← Domain entity (JavaBean)
│   ├── DatabaseConnection.java     ← Connection pool (Singleton)
│   └── StudentDAO.java             ← All SQL (CRUD + search + stats)
│
├── controller/
│   └── StudentController.java      ← Business logic & validation
│
├── view/
│   ├── MainFrame.java              ← App shell (sidebar + CardLayout)
│   ├── DashboardPanel.java         ← Stats cards + bar chart
│   ├── StudentListPanel.java       ← Main table with search/filter/CRUD
│   ├── StudentFormDialog.java      ← Add / Edit modal dialog
│   ├── StudentDetailDialog.java    ← Read-only profile card
│   ├── ReportsPanel.java           ← Report generation UI
│   └── SplashScreen.java           ← Startup splash window
│
└── util/
    ├── UITheme.java                ← All colours, fonts, reusable factories
    ├── StudentTableModel.java      ← Typed AbstractTableModel
    └── ReportGenerator.java        ← CSV / HTML / Text report output
```

---

## ⚙️ Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 17 or later |
| MySQL | 8.0 or later |
| MySQL Connector/J | 8.x JAR |
| Apache Ant *(optional)* | 1.10+ |

---

## 🚀 Setup & Run

### 1. Clone / Download
```bash
git clone https://github.com/your-repo/SIAS.git
cd SIAS
```

### 2. Database Setup
```bash
mysql -u root -p < database/schema.sql
```
This creates `sias_db` with all tables and seed departments.

### 3. Configure Database Credentials
Edit `src/com/sias/model/DatabaseConnection.java`:
```java
private static final String HOST     = "localhost";
private static final String DATABASE = "sias_db";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";  // ← change this
```

### 4. Add MySQL Connector JAR
Download `mysql-connector-java-8.x.x.jar` from [MySQL downloads](https://dev.mysql.com/downloads/connector/j/) and place it in the `lib/` folder:
```
SIAS/
└── lib/
    └── mysql-connector-java-8.x.x.jar
```

### 5a. Build & Run with Ant
```bash
ant run
```

### 5b. Build & Run Manually
```bash
# Compile
javac --enable-preview -source 17 \
      -cp "lib/*" \
      -d build/classes \
      $(find src -name "*.java")

# Run
java --enable-preview \
     -cp "build/classes:lib/*" \
     com.sias.Main
```

### 5c. Package as JAR
```bash
ant jar
java --enable-preview -jar dist/SIAS.jar
```

---

## 🖥 Screenshots (UI Overview)

```
┌─────────────────────────────────────────────────────────────────┐
│  🎓 SIAS   Student Information & Administration System   [clock] │  ← TopBar
├──────────┬──────────────────────────────────────────────────────┤
│  📊 Dashboard   │  ┌──────┐ ┌───────┐ ┌──────────┐ ┌────────┐  │
│  👨‍🎓 Students  │  │  247 │ │  192  │ │    38    │ │  3.41  │  │  ← Stats Cards
│  📄 Reports    │  │Total │ │Active │ │Graduated │ │Avg CGPA│  │
│                 │  └──────┘ └───────┘ └──────────┘ └────────┘  │
│  ─────────────  │                                               │
│                 │  [Department Bar Chart]                        │
│  SIAS v1.0      │                                               │
└──────────┴──────────────────────────────────────────────────────┘

Students Panel:
┌──────────────────────────────────────────────────────────────────┐
│ 👨‍🎓 Student Records                          [➕ Add Student]    │
│ 🔍 Search...   Dept:[All▾]  Status:[All▾]  Year:[All▾]  247 rec │
├────┬───────────┬──────────────┬─────────────┬────┬──────┬───────┤
│ #  │ StudentID │   Full Name  │  Department │ Yr │ CGPA │Status │
├────┼───────────┼──────────────┼─────────────┼────┼──────┼───────┤
│  1 │ SID00001  │ Alice Kumar  │ Comp. Sci.  │  3 │ 3.85 │Active │
│  2 │ SID00002  │ Bob Sharma   │ Mech. Eng.  │  2 │ 3.12 │Active │
└────┴───────────┴──────────────┴─────────────┴────┴──────┴───────┘
│ [✏️ Edit]  [🗑 Delete]  [👁 View]  [🔄 Refresh]  [📊 CSV] [🌐 HTML] │
```

---

## 🔑 Key Design Decisions

| Principle | Implementation |
|---|---|
| **MVC** | Model (Student, StudentDAO), View (Swing panels), Controller (StudentController) |
| **DRY** | `UITheme` centralises all UI factories; `StudentFormDialog` reused for Add & Edit |
| **OOP** | `StudentDAO` encapsulates all SQL; Controller handles all validation |
| **Single Responsibility** | Each class has one job; DAO ≠ Controller ≠ View |
| **Connection Pool** | 10-connection pool with validation; no connection leaks |
| **Typed Table Model** | `StudentTableModel extends AbstractTableModel` for type-safe access |
| **SwingWorker** | DB ops off the EDT; splash/loading screens stay responsive |
| **Audit Trail** | Every insert/update/delete logged to `audit_log` table |

---

## 📦 Adding Dependencies

If using Maven instead of Ant:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.3.0</version>
</dependency>
```

---

## 📝 License
MIT License © 2024 — Free for educational and commercial use.
