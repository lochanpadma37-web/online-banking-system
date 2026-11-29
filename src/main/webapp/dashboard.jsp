<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.banking.online_banking.model.User" %>
<%@ page import="com.banking.online_banking.model.Account" %>
<%@ page import="com.banking.online_banking.dao.AccountDAO" %>
<%@ page import="java.sql.*" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    AccountDAO accountDAO = new AccountDAO();
    Account account = accountDAO.getAccountByUserId(user.getId());
    String error = request.getParameter("error");
    String msg = request.getParameter("msg");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Online Banking</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/style.css">
</head>
<body>

<div class="container">
    <div class="navbar">
        <h2>Welcome, <%= user.getUsername() %>!</h2>
        <a href="login.jsp" class="btn-logout">Logout</a>
    </div>

    <div class="content">
        <% if (error != null) { %>
            <div class="alert-error"><%= error %></div>
        <% } %>
        <% if (msg != null) { %>
            <div class="alert-success"><%= msg %></div>
        <% } %>

        <div class="balance-card">
            <div>
                <div class="balance-label">Available Balance</div>
                <div class="balance-amount">$<%= account != null ? account.getBalance() : "0.00" %></div>
            </div>
            <div class="acc-badge">
                Account: <%= account != null ? account.getAccountNumber() : "N/A" %>
            </div>
        </div>

        <h3 class="section-title">Send Money (Fund Transfer)</h3>
        <form action="transfer" method="post">
            <input type="hidden" name="fromAccount" value="<%= account != null ? account.getAccountNumber() : "" %>">

            <div class="form-group">
                <label>Recipient Account Number</label>
                <input type="text" name="toAccount" placeholder="e.g. ACC1029384756" required>
            </div>

            <div class="form-group">
                <label>Amount ($)</label>
                <input type="number" step="0.01" name="amount" placeholder="0.00" required>
            </div>

            <button type="submit" class="btn-primary">Transfer Funds</button>
        </form>

        <div class="ledger-wrapper">
            <h3 class="section-title">Recent Transaction Mini-Statement</h3>
            <table class="ledger-table">
                <thead>
                    <tr>
                        <th>Type</th>
                        <th>Amount</th>
                        <th>Details</th>
                        <th>Timestamp</th>
                    </tr>
                </thead>
                <tbody>
                    <%
                        String currentAccId = (account != null) ? account.getId() : null;
                        if (currentAccId != null) {
                            String sql = "SELECT type, amount, description, timestamp FROM transactions " +
                                         "WHERE source_account_id = ? OR target_account_id = ? " +
                                         "ORDER BY timestamp DESC LIMIT 5";
                            try {
                                Class.forName("com.mysql.cj.jdbc.Driver");
                                try (Connection histConn = DriverManager.getConnection(
                                        "jdbc:mysql://localhost:3306/banking_db", "root", "@Lordhanuman1");
                                     PreparedStatement ps = histConn.prepareStatement(sql)) {
                                    ps.setString(1, currentAccId);
                                    ps.setString(2, currentAccId);
                                    try (ResultSet rs = ps.executeQuery()) {
                                        boolean hasRows = false;
                                        while (rs.next()) {
                                            hasRows = true;
                    %>
                    <tr>
                        <td><span class="badge-transfer"><%= rs.getString("type") %></span></td>
                        <td><strong>$<%= rs.getBigDecimal("amount") %></strong></td>
                        <td><%= rs.getString("description") %></td>
                        <td><%= rs.getTimestamp("timestamp") %></td>
                    </tr>
                    <%
                                        }
                                        if (!hasRows) {
                    %>
                    <tr>
                        <td colspan="4" style="text-align:center; color:#64748b;">No recent transactions recorded.</td>
                    </tr>
                    <%
                                        }
                                    }
                                }
                            } catch (Exception ex) {
                    %>
                    <tr>
                        <td colspan="4" style="color:#dc2626;">Error loading transactions: <%= ex.getMessage() %></td>
                    </tr>
                    <%
                            }
                        }
                    %>
                </tbody>
            </table>
        </div>
    </div>
</div>

</body>
</html>