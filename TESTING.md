# Quality Assurance & Test Execution Report

**Project:** Online Banking System (`Java EE / Servlets / JDBC / MySQL`)  
**QA & Verification Lead:** Priyanshu  
**Test Environment:** Embedded Apache Tomcat, JDK 11+, MySQL 8.0, Localhost (`8080`)

---

## 1. Functional & Security Test Matrix

| Test ID | Module | Test Scenario | Input / Action | Expected Outcome | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Authentication | New User Registration | Submit valid username, email, and password on `register.jsp` | Password hashed with `jBCrypt`; user record and `$1000.00` account created | **PASS** |
| **TC-02** | Authentication | Valid User Login | Enter registered credentials on `login.jsp` | Session initialized; redirected to `dashboard.jsp` with live balance | **PASS** |
| **TC-03** | Authentication | Invalid Password Rejection | Enter incorrect password for existing username | Authentication rejected; error alert displayed without leaking DB details | **PASS** |
| **TC-04** | Access Control | Unauthenticated Dashboard Access | Request `/dashboard.jsp` directly without active session | Immediate `302` redirect to `login.jsp` | **PASS** |
| **TC-05** | Fund Transfer | Valid Peer-to-Peer Transfer | Transfer `$100.00` from valid sender to valid recipient `ACC...` | Sender debited `$100.00`, recipient credited `$100.00`, ledger updated | **PASS** |
| **TC-06** | Fund Transfer | Insufficient Balance Guard | Attempt transfer exceeding current available balance | Transaction aborted; balance unchanged; insufficient funds error shown | **PASS** |
| **TC-07** | Fund Transfer | Invalid Recipient Account | Transfer funds to non-existent account number | Rollback triggered; sender balance unaffected; recipient error displayed | **PASS** |
| **TC-08** | Security | SQL Injection Prevention | Submit `' OR '1'='1` in login and transfer fields | `PreparedStatement` treats payload as literal string; no unauthorized access | **PASS** |
| **TC-09** | Persistence | Mini-Statement Sync | Refresh `dashboard.jsp` after completing a fund transfer | Latest debit/credit record appears immediately in Mini-Statement table | **PASS** |

---

## 2. ACID Transaction Verification

To verify atomicity and isolation during peer-to-peer transfers (`TransferServlet` / `AccountDAO`):
1. **Before Transfer:** Sender (`ACC1494481117`) held `$1000.00`; Recipient held `$1000.00`.
2. **Execution:** Initiated a `$100.00` transfer within a single JDBC transaction (`conn.setAutoCommit(false)`).
3. **Database Verification (`MySQL`):**
   ```sql
   SELECT account_number, balance FROM accounts;
   SELECT sender_account, receiver_account, amount, timestamp FROM transactions ORDER BY timestamp DESC LIMIT 5;
