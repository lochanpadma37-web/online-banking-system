package com.banking.online_banking.servlet;

import com.banking.online_banking.dao.UserDAO;
import com.banking.online_banking.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controller Servlet responsible for user authentication and session initialization.
 * <p>
 * Delegates credential verification to {@link UserDAO} using parameterized SQL queries
 * and establishes an {@link HttpSession} upon successful authentication to protect
 * downstream banking routes.
 * </p>
 *
 * @author Padma Lochan Mahanta
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    /** Data Access Object handling user credential verification against MySQL. */
    private final UserDAO userDAO = new UserDAO();

    /**
     * Processes HTTP POST login requests and initializes an authenticated user session.
     *
     * @param request  the {@link HttpServletRequest} containing username and password parameters
     * @param response the {@link HttpServletResponse} used to redirect to the dashboard or login error view
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException      if an I/O error occurs during redirection
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Extract login credentials from the HTTP POST request
        String user = request.getParameter("username");
        String pass = request.getParameter("password");

        // 2. Reject empty or null credential submissions before querying the database
        if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            response.sendRedirect("login.jsp?error=Username and password are required");
            return;
        }

        // 3. Authenticate user credentials via parameterized DAO lookup
        User authUser = userDAO.authenticate(user.trim(), pass);

        if (authUser != null) {
            // 4. Create an active HttpSession and store the authenticated User object
            HttpSession session = request.getSession(true);
            session.setAttribute("user", authUser);
            response.sendRedirect("dashboard.jsp");
        } else {
            // 5. Redirect back to login view with error feedback on authentication failure
            response.sendRedirect("login.jsp?error=Invalid credentials");
        }
    }
}