# E-Commerce Shopping Cart Application

## 📋 Project Overview
A complete **Desktop E-Commerce Shopping Cart** application built with **Java Swing + MySQL + JDBC**.

### Features:
- **User Authentication** — Login & Register (Customer/Admin roles)
- **Product Browsing** — View all products, search by name, filter by category
- **Shopping Cart** — Add to cart, update quantity, remove items
- **Checkout & Orders** — Place orders with transaction support, view order history
- **Admin Dashboard** — Add/Edit/Delete products, manage order statuses
- **Database Integration** — Full MySQL backend with JDBC

---

## 🛠️ Technologies Used
| Technology | Purpose |
|------------|---------|
| **Java 17+** | Core programming language |
| **Swing** | Desktop GUI framework |
| **JDBC** | Database connectivity |
| **MySQL** | Relational database |
| **MVC Pattern** | Architecture (Model-DAO-UI) |

---

## 📂 Project Structure
```
ECommerceApp/
├── sql/
│   └── setup.sql              ← Database setup script
├── src/main/java/com/ecommerce/
│   ├── model/                 ← Data classes (Encapsulation, OOP)
│   │   ├── User.java
│   │   ├── Product.java
│   │   ├── CartItem.java
│   │   ├── Order.java
│   │   ├── OrderItem.java
│   │   └── Category.java
│   ├── dao/                   ← Database operations (JDBC, SQL)
│   │   ├── UserDAO.java
│   │   ├── ProductDAO.java
│   │   ├── CartDAO.java
│   │   └── OrderDAO.java
│   ├── ui/                    ← GUI screens (Swing)
│   │   ├── LoginScreen.java   ← Entry point (main method)
│   │   ├── RegisterScreen.java
│   │   ├── CustomerDashboard.java
│   │   └── AdminDashboard.java
│   └── util/                  ← Utilities
│       └── DBConnection.java  ← Singleton DB connection
└── README.md
```

---

## 🚀 Setup Instructions

### Prerequisites:
1. **JDK 17+** installed
2. **MySQL 8.0+** installed and running
3. **IntelliJ IDEA** (recommended) or Eclipse
4. **MySQL Connector/J** (JDBC driver)

### Step 1: Setup Database
1. Open MySQL terminal or MySQL Workbench
2. Run the SQL setup script:
   ```
   source /path/to/ECommerceApp/sql/setup.sql
   ```
   This creates the database, tables, and sample data.

### Step 2: Configure Database Connection
1. Open `src/main/java/com/ecommerce/util/DBConnection.java`
2. Update the password:
   ```java
   private static final String PASSWORD = "your_mysql_password";
   ```

### Step 3: Add MySQL Connector
1. Download `mysql-connector-java-8.0.x.jar` from:
   https://dev.mysql.com/downloads/connector/j/
2. In IntelliJ: File → Project Structure → Libraries → Add → Select the JAR

### Step 4: Run the Application
1. Open the project in IntelliJ
2. Navigate to `com.ecommerce.ui.LoginScreen`
3. Run the `main` method

### Default Login Credentials:
| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Customer | rahul | test123 |

---

## 🎯 Java Concepts Used (For Interview)

### OOP Pillars:
- **Encapsulation** — Private fields + getters/setters in all Model classes
- **Inheritance** — JFrame extended by all UI screens
- **Polymorphism** — Method overriding (toString), Comparable in Product
- **Abstraction** — DAO pattern abstracts database operations from UI

### Core Java:
- **Collections** — ArrayList for storing products, cart items, orders
- **Generics** — List<Product>, List<CartItem>, etc.
- **Exception Handling** — try-catch-finally in all database operations
- **Static** — DBConnection utility (Singleton pattern)
- **Final** — Constants in DBConnection
- **Strings** — String.format for price formatting, SQL queries

### Advanced:
- **JDBC** — PreparedStatement, ResultSet, Transaction management
- **Transactions** — Order placement uses commit/rollback
- **Design Patterns** — Singleton (DBConnection), DAO pattern, MVC architecture
- **Swing** — JFrame, JTable, JTabbedPane, JOptionPane, Event listeners
- **SQL** — JOIN queries, ENUM types, Foreign keys, AUTO_INCREMENT

---

## 📝 Interview Questions You Can Answer:

1. **"Explain your project architecture"**
   → MVC pattern: Model (data classes), DAO (database), UI (Swing screens)

2. **"How do you connect to the database?"**
   → JDBC with Singleton pattern — Class.forName, DriverManager, PreparedStatement

3. **"How does checkout work?"**
   → Uses database TRANSACTION — creates order, adds items, updates stock, clears cart. If any step fails, everything rolls back.

4. **"How do you handle security?"**
   → PreparedStatement prevents SQL injection. Role-based access (Admin/Customer). Password validation.

5. **"What OOP concepts did you use?"**
   → All 4 pillars: Encapsulation (model classes), Inheritance (JFrame), Polymorphism (toString override), Abstraction (DAO pattern)

6. **"What design patterns did you use?"**
   → Singleton (DBConnection), DAO (data access), MVC (model-view-controller)

---

## 📌 Future Enhancements (mention in interview):
- Password hashing with BCrypt
- Product images
- Payment gateway integration
- Email notifications
- Pagination for large product lists
- Export orders to PDF
- Unit testing with JUnit
