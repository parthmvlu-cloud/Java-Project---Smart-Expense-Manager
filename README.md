# 💰 Smart Expense Tracker

A feature-rich desktop expense management application built with **Java Swing**.  
Track, manage, and analyse your daily expenses through a modern dark-themed GUI.

---

## 📸 Screenshots

> Add your screenshots here

---

## ✨ Features

- ➕ Add expenses with Title, Amount, Category, Date, Payment Method & Notes
- ✏️ Edit any existing expense by clicking its table row
- 🗑️ Delete expenses with a confirmation prompt
- 🔍 Search by Keyword, Category, or Date
- 💰 View total spent, entry count, and average per entry in real time
- 📊 Monthly Report — spending breakdown by month and category
- ✅ Input validation with clear error messages
- 🎨 Modern dark theme with indigo / emerald / amber accents

---

## 🏗️ Project Structure
```
SmartExpenseTracker/
└── src/
    └── SmartExpenseTracker.java
```

All classes are in a single file for simplicity:

| Class / Interface | Role |
|---|---|
| `Reportable` | Interface — defines the `generateReport()` contract |
| `Expense` | Data model — stores one expense entry (encapsulation) |
| `ExpenseManager` | Business logic — CRUD operations on `ArrayList<Expense>` |
| `SmartExpenseTracker` | Main GUI class — extends `JFrame`, builds all panels |

---

## 🎨 Layouts Used

| Layout | Where | Why |
|---|---|---|
| `BorderLayout` | Main frame, center panel | Divides screen into NORTH / WEST / CENTER / SOUTH |
| `GridLayout(8,2)` | Input form | Aligns labels and fields into equal-width columns |
| `FlowLayout` | Button rows, search bar | Buttons flow naturally without stretching |
| `BoxLayout(Y_AXIS)` | Left sidebar, stat cards | Stacks components vertically with spacing control |

---

## 🔷 OOP Concepts

| Concept | Where |
|---|---|
| Encapsulation | `Expense` — all fields `private`, accessed via getters/setters |
| Interface | `Reportable` — implemented by `Expense` |
| Inheritance | `SmartExpenseTracker extends JFrame` |
| Polymorphism | `@Override` on `generateReport()`, `paintComponent()`, cell renderer |
| Abstraction | `ExpenseManager` hides ArrayList logic from the GUI |

---

## 🚀 How to Run

**Requirements:** Java 8 or above
```bash
# Compile
javac SmartExpenseTracker.java

# Run
java SmartExpenseTracker
```

---

## 🔮 Future Scope

- CSV / PDF export
- SQLite database via JDBC for persistent storage
- Budget limit alerts per category
- JFreeChart bar/pie chart for visual analytics
- Dark / Light theme toggle

---

## 📚 Tech Stack

- **Language:** Java
- **GUI Framework:** Java Swing (javax.swing)
- **Data Storage:** ArrayList (in-memory)
- **Date Handling:** java.time.LocalDate

---

## 👨‍💻 Author

**Parth R. Kunkunkar** — SYIT  
Project submitted for Java Programming practical examination.
