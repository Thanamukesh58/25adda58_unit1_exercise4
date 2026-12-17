
package ex4;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        out.println("<html><head><title>Logout</title></head><body>");

        out.println("<h2>You have logged out successfully!</h2>");

        out.println("<a href='login.html'>Login Again</a>");

        out.println("<hr><p>Register Number : 721225ADDA58 | Server Date Time: "
                + new java.util.Date() + "</p>");

        out.println("</body></html>");
    }
}
