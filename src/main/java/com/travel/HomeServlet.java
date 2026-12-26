package com.travel;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String user = null;
        try {
            if (req.getCookies() != null)
                for (Cookie c : req.getCookies())
                    if (c.getName().equals("auth")) user = Security.verify(c.getValue());
        } catch (Exception e) {
            log("Bad cookie", e);
        }
        if (user == null) {
            res.sendRedirect("index.html");
            return;
        }
        String safe = user.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        res.setContentType("text/html;charset=UTF-8");
        res.getWriter().write("""
            <!DOCTYPE html><html lang="en"><head><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>Your trips</title><link rel="stylesheet" href="style.css"></head><body><main class="wide">
            <h1>Welcome, %s</h1><p>Where would you like to go next?</p>
            <ul><li><b>Goa</b><span>4 nights of beaches, from ₹18,500</span></li>
            <li><b>Manali</b><span>5 nights in the mountains, from ₹22,000</span></li>
            <li><b>Kerala backwaters</b><span>3 nights on a houseboat, from ₹16,800</span></li></ul>
            <form method="post" action="logout"><button>Log out</button></form></main></body></html>
            """.formatted(safe));
    }
}
