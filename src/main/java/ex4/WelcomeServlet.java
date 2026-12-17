
package ex4;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/WelcomeServlet")
public class WelcomeServlet extends HttpServlet {

    private String safe(String s) {
        if (s == null) return "";

        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private void footer(PrintWriter out) {
        out.println("<hr><p>Register Number : 721225ADDA58 | Server Date Time: "
                + new java.util.Date() + "</p>");
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);

        // Check login session
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("login.html");
            return;
        }

        String loggedUsername = (String) session.getAttribute("username");

        UserDAO dao = new UserDAO();

        // Delete user
        String deleteId = request.getParameter("delete");

        if (deleteId != null) {
            try {
                int id = Integer.parseInt(deleteId);

                User target = dao.findByUsername(loggedUsername);

                // Prevent deleting the currently logged-in account
                if (target != null && target.getId() != id) {
                    dao.deleteUser(id);
                }

                response.sendRedirect("WelcomeServlet");
                return;

            } catch (NumberFormatException e) {
                response.sendRedirect("WelcomeServlet");
                return;
            }
        }

        // Find logged-in user's email
        User loggedUser = dao.findByUsername(loggedUsername);

        // Search users by email domain
        String domain = request.getParameter("domain");

        List<User> users;

        if (domain != null && !domain.trim().isEmpty()) {
            users = dao.searchByEmailDomain(domain.trim());
        } else {
            users = dao.getAllUsers();
        }

        out.println("<html><head><title>Blood Bank Dashboard</title></head><body>");

        out.println("<h2>Blood Bank - Welcome Dashboard</h2>");

        out.println("<h3>Welcome, " + safe(loggedUsername) + "!</h3>");

        if (loggedUser != null) {
            out.println("<p>Your Email: "
                    + safe(loggedUser.getEmail()) + "</p>");
        }

        out.println("<h3>Registered Donors</h3>");

        // Search form
        out.println("<form action='WelcomeServlet' method='get'>");

        out.println("Search by Email Domain: ");

        out.println("<input type='text' name='domain' "
                + "placeholder='gmail.com' value='"
                + safe(domain) + "'>");

        out.println("<input type='submit' value='Search'>");

        out.println("</form>");

        out.println("<br>");

        out.println("<table border='1' cellpadding='6'>");

        out.println("<tr>");
        out.println("<th>ID</th>");
        out.println("<th>Username</th>");
        out.println("<th>Email</th>");
        out.println("<th>Action</th>");
        out.println("</tr>");

        for (User u : users) {

            out.println("<tr>");

            out.println("<td>" + u.getId() + "</td>");

            out.println("<td>" + safe(u.getUsername()) + "</td>");

            out.println("<td>" + safe(u.getEmail()) + "</td>");

            if (!u.getUsername().equals(loggedUsername)) {

                out.println("<td><a href='WelcomeServlet?delete="
                        + u.getId() + "' onclick=\"return confirm('Delete this user?')\">Delete</a></td>");

            } else {

                out.println("<td>Logged-in User</td>");
            }

            out.println("</tr>");
        }

        out.println("</table>");

        out.println("<br><a href='WelcomeServlet'>Show All Users</a>");

        out.println("<br><br><a href='LogoutServlet'>Logout</a>");

        footer(out);

        out.println("</body></html>");
    }
}
