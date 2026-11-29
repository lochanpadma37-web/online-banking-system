package com.banking.online_banking.servlet;

import com.banking.online_banking.dao.AccountDAO;
import com.banking.online_banking.dao.UserDAO;
import com.banking.online_banking.model.Account;
import com.banking.online_banking.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;

/**
 * Controller Servlet responsible for onboarding new bank customers.
 * <p>
 * Validates registration inputs, persists user identity records via {@link UserDAO},
 * generates a unique account number, and initializes a default savings account
 * with exact {@link BigDecimal} opening balance precision via {@link AccountDAO}.
 * </p>
 *
 * @author Padma Lochan Mahanta
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    /** Data Access Object for persisting user credentials and profile data. */
    private final UserDAO userDAO = new UserDAO();

    /** Data Access Object for creating and initializing bank account records. */
    private final AccountDAO accountDAO = new AccountDAO();

    /**
     * Processes HTTP POST registration requests and provisions a linked savings account.
     *
     * @param request  the {@link HttpServletRequest} containing username, email, and password parameters
     * @param response the {@link HttpServletResponse} used to redirect with registration outcome feedback
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs during redirection
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Extract registration parameters from the HTTP POST request
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // 2. Server-Side Input Validation: Reject null or blank registration fields
        if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            response.sendRedirect("register.jsp?error=All registration fields are required");
            return;
        }

        // 3. Provision a globally unique UUID for the new customer profile
        String userId = UUID.randomUUID().toString();
        User user = new User(userId, username.trim(), email.trim(), password, "ROLE_CUSTOMER");

        // 4. Persist the user record in MySQL via parameterized DAO insert
        boolean userCreated = userDAO.registerUser(user);

        if (userCreated) {
            // 5. Generate a unique 13-character account number (e.g., ACC1170932435)
            String accNum = "ACC" + (1000000000L + new Random().nextInt(900000000));

            // 6. Initialize linked SAVINGS account with exact BigDecimal $1000.00 opening balance
            Account account = new Account(
                    UUID.randomUUID().toString(),
                    accNum,
                    new BigDecimal("1000.00"),
                    "SAVINGS",
                    userId
            );
            accountDAO.createAccount(account);

            response.sendRedirect("login.jsp?msg=Registration successful! Please login.");
        } else {
            // 7. Handle duplicate username or email constraint violations cleanly
            response.sendRedirect("register.jsp?error=Registration failed. Username or email taken.");
        }
    }
}