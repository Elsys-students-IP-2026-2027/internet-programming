
/*
 * Servlet Filter: Logs incoming requests and responses, and adds a header to the response.

 * HttpSession: Tracks a user’s session and counts page visits.

 * Cookies: Uses cookies to store the user’s name and display it across requests.

 * */
package org.example.servlet;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class UserServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws  IOException {

        String userName = request.getParameter("username");
        HttpSession session = request.getSession();
        Integer visitCount = (Integer) session.getAttribute("visitCount");
        visitCount = (visitCount == null) ? 1 : visitCount + 1;
        session.setAttribute("visitCount", visitCount);

        Cookie userCookie = new Cookie("userName", userName);
        userCookie.setMaxAge(60 * 60 * 24);
        response.addCookie(userCookie);

        response.setContentType("text/html");
        response.getWriter().println("<h1>Hello, " + userName + "</h1>");
        response.getWriter().println("<p>Site has been visited " + visitCount + " times.</p>");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String userName = "Guest";
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("userName".equals(cookie.getName())) {
                    userName = cookie.getValue();
                    break;
                }
            }
        }

        response.setContentType("text/html");
        response.getWriter().println("<h1>Welcome back, " + userName + "!</h1>");
    }
}
