
package ex4;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private void footer(PrintWriter out) {
        out.println("<hr><p>Register Number : 721225ADDA58 | Server Date Time: "
                + new java.util.Date() + "</p>");
    }

    private String safe(String s) {
        if (s == null) return "";

        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession();

        Integer attempts = (Integer) session.getAttribute("failedAttempts");

        if (attempts == null) {
            attempts = 0;
        }

        out.println("<html><head><title>Login</title></head><body>");

        // Check account lock
        if (attempts >= 3) {
            out.println("<h2>Account Locked</h2>");
            out.println("<p>Three incorrect login attempts reached.</p>");
            footer(out);
            out.println("</body></html>");
            return;
        }

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        UserDAO dao = new UserDAO();

        // Corrected: login() returns a User object
        User user = dao.login(username, password);

        if (user != null) {

            session.removeAttribute("failedAttempts");
            session.setAttribute("username", user.getUsername());

            response.sendRedirect("WelcomeServlet");
            return;

        } else {

            attempts++;
            session.setAttribute("failedAttempts", attempts);

            out.println("<h2>Login Failed</h2>");

            if (attempts >= 3) {
                out.println("<p>Account locked after 3 failed attempts.</p>");
            } else {

                out.println("<p>Invalid username or password.</p>");

                out.println("<p>Remaining attempts: "
                        + (3 - attempts) + "</p>");

                out.println("<form action='LoginServlet' method='post'>");

                out.println("Username: <input type='text' name='username' value='"
                        + safe(username) + "' required><br><br>");

                out.println("Password: <input type='password' name='password' required><br><br>");

                out.println("<input type='submit' value='Login'>");

                out.println("</form>");
            }
        }

        out.println("<br><a href='signup.html'>Sign Up</a>");

        footer(out);

        out.println("</body></html>");
    }
}
