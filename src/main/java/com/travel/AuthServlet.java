package com.travel;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

@WebServlet(urlPatterns = {"/signup", "/login", "/logout"})
public class AuthServlet extends HttpServlet {

    private Connection db() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(System.getenv("DB_URL"),
                System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            switch (req.getServletPath()) {
                case "/signup" -> signup(req, res);
                case "/login" -> login(req, res);
                default -> {
                    setCookie(req, res, "", 0);
                    res.sendRedirect("index.html");
                }
            }
        } catch (Exception e) {
            log("Request failed", e);
            res.sendError(500, "Something went wrong. Please try again.");
        }
    }

    private void signup(HttpServletRequest req, HttpServletResponse res) throws Exception {
        String email = value(req, "email"), user = value(req, "username"),
               password = value(req, "password"), mobile = value(req, "mobile"), dob = value(req, "dob");
        if (!email.contains("@") || user.isBlank() || password.length() < 8
                || !mobile.matches("[0-9]{10}") || dob.isBlank()) {
            res.sendRedirect("signup.html?error=invalid");
            return;
        }
        String sql = "INSERT INTO users (email, username, password_hash, mobile, dob) VALUES (?,?,?,?,?)";
        try (Connection c = db(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, user);
            ps.setString(3, Security.hash(password));
            ps.setString(4, mobile);
            ps.setDate(5, Date.valueOf(LocalDate.parse(dob)));
            ps.executeUpdate();
            res.sendRedirect("index.html?created=1");
        } catch (SQLIntegrityConstraintViolationException e) {
            res.sendRedirect("signup.html?error=exists");
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse res) throws Exception {
        String user = value(req, "username");
        try (Connection c = db();
             PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM users WHERE username = ?")) {
            ps.setString(1, user);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && Security.matches(value(req, "password"), rs.getString(1))) {
                    setCookie(req, res, Security.token(user), 3600);
                    res.sendRedirect("home");
                    return;
                }
            }
        }
        res.sendRedirect("index.html?error=1");
    }

    private static String value(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    private static void setCookie(HttpServletRequest req, HttpServletResponse res, String v, int age) {
        Cookie cookie = new Cookie("auth", v);
        cookie.setHttpOnly(true);
        cookie.setSecure(req.isSecure());
        cookie.setAttribute("SameSite", "Strict");
        cookie.setPath("/");
        cookie.setMaxAge(age);
        res.addCookie(cookie);
    }
}
