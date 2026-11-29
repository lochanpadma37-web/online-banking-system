package com.banking.online_banking.servlet;

import com.banking.online_banking.dao.AccountDAO;
import com.banking.online_banking.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * Controller Servlet responsible for handling authenticated peer-to-peer fund transfers.
 * <p>
 * Enforces session-based access control, strict server-side input validation,
 * self-transfer prevention, and exact currency parsing using {@link BigDecimal}
 * before delegating atomic ACID persistence to {@link AccountDAO}.
 * </p>
 *
 * @author Padma Lochan Mahanta
 */
@WebServlet("/transfer")
public class TransferServlet extends HttpServlet {

    /** Data Access Object handling transactional JDBC fund transfers. */
    private final AccountDAO accountDAO = new AccountDAO();

    /**
     * Processes HTTP POST requests for transferring funds between two accounts.
     *
     * @param request  the {@link HttpServletRequest} containing source account, target account, and amount
     * @param response the {@link HttpServletResponse} used to redirect with status or error feedback
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs during redirection
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Session Guard: Ensure only authenticated users with an active HttpSession can initiate transfers
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        // 2. Extract and sanitize incoming transfer parameters
        String fromAccount = request.getParameter("fromAccount");
        String toAccount = request.getParameter("toAccount");
        String amountStr = request.getParameter("amount");

        if (fromAccount != null) fromAccount = fromAccount.trim();
        if (toAccount != null) toAccount = toAccount.trim();

        // 3. Validate presence of all required input fields
        if (fromAccount == null || fromAccount.isEmpty() ||
                toAccount == null || toAccount.isEmpty() ||
                amountStr == null || amountStr.isEmpty()) {
            response.sendRedirect("dashboard.jsp?error=Transfer failed: Missing required fields");
            return;
        }

        // 4. Business Rule Validation: Prevent circular transfers to the same account
        if (fromAccount.equalsIgnoreCase(toAccount)) {
            response.sendRedirect("dashboard.jsp?error=Cannot transfer funds to the same account");
            return;
        }

        try {
            // 5. Currency Precision: Parse amount using BigDecimal to avoid floating-point rounding drift
            BigDecimal amount = new BigDecimal(amountStr.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                response.sendRedirect("dashboard.jsp?error=Transfer amount must be greater than zero");
                return;
            }

            // 6. Delegate atomic debit, credit, and ledger logging to the DAO layer
            boolean success = accountDAO.transferFunds(fromAccount, toAccount, amount);
            if (success) {
                response.sendRedirect("dashboard.jsp?msg=Transfer successful!");
            } else {
                response.sendRedirect("dashboard.jsp?error=Transfer failed or insufficient funds");
            }

        } catch (NumberFormatException e) {
            // Handle non-numeric currency input gracefully
            response.sendRedirect("dashboard.jsp?error=Invalid amount format");
        }
    }
}