# Online Banking System (Java EE)

A full-stack web-based banking application built using **Java Servlets, JSP, JDBC, and MySQL** on **Apache Tomcat**. It supports user registration, session-protected authentication, real-time balance tracking, ACID-compliant fund transfers, and an embedded browser mini-statement.

---

## Key Technical Highlights
- **ACID Transaction Management:** Manual JDBC transaction boundaries (`conn.setAutoCommit(false)`, `conn.commit()`, `conn.rollback()`) ensure atomic debit and credit operations with zero partial updates.
- **Currency Precision:** Strictly uses `java.math.BigDecimal` for all monetary balances and transfers to prevent IEEE 754 floating-point rounding errors.
- **SQL Injection Defense:** All database queries use parameterized `PreparedStatement` bindings.
- **Session Security:** Uses `HttpSession` state tracking to block unauthenticated access to account dashboards and transfer endpoints.
- **Live Mini-Statement:** Queries recent `TRANSFER` ledger entries directly onto the user dashboard.

---

## Project Structure
```text
online-banking-system/
├── src/main/java/          # Servlet controllers, DAO classes, and JDBC utilities
├── src/main/webapp/        # Responsive JSP views (login, register, dashboard) & CSS
├── schema.sql              # MySQL database and table initialization script
├── TESTING.md              # Executed QA test cases and verification matrix
└── README.md               # Setup, configuration, and deployment guide