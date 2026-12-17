
package ex4;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/SignupServlet")
public class SignupServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");

        try {
            User user = new User(username, password, email);
            UserDAO dao = new UserDAO();

            boolean result = dao.register(user);

            if (result) {
                out.println("<h2>Signup Successful!</h2>");
                out.println("<p>Your account has been created successfully.</p>");
                out.println("<a href='login.html'>Login Now</a>");
            } else {
                out.println("<h2>Signup Failed!</h2>");
                out.println("<p>Username already exists.</p>");
                out.println("<a href='signup.html'>Try Again</a>");
            }

        } catch (Exception e) {
            e.printStackTrace();

            out.println("<h2>Signup Failed!</h2>");
            out.println("<p>Database Error: " + e.getMessage() + "</p>");
            out.println("<a href='signup.html'>Try Again</a>");
        }

        out.println("<hr>");
        out.println("Register Number : 721225ADDA58");
        out.println("<br>Server Date Time: " + new java.util.Date());
    }
}
