import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

public class LibraryServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/college", "root", "your_password");

            // ---- Part A: LOGIN ----
            if ("login".equals(action)) {
                if (username.equals("admin") && password.equals("1234")) {
                    out.println("<h2>Welcome " + username + " to Library Portal!</h2>");
                    out.println("<a href='login.html'>Back</a>");
                } else {
                    out.println("<h3>Invalid credentials! Try again.</h3>");
                    out.println("<a href='login.html'>Back</a>");
                }
            }

            // ---- Part B: VIEW EMPLOYEES ----
            else if ("viewEmployees".equals(action)) {
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery("SELECT * FROM employee");

                out.println("<h2>Employee Records</h2>");
                out.println("<table border='1'><tr><th>ID</th><th>Name</th><th>Salary</th></tr>");
                while (rs.next()) {
                    out.println("<tr><td>" + rs.getInt("empid") + "</td><td>"
                            + rs.getString("name") + "</td><td>"
                            + rs.getDouble("salary") + "</td></tr>");
                }
                out.println("</table>");
                out.println("<a href='login.html'>Back</a>");
            }

            // ---- Part C: ATTENDANCE SUBMISSION ----
            else if ("attendance".equals(action)) {
                out.println("<h2>Submit Attendance</h2>");
                out.println("<form action='LibraryServlet' method='get'>");
                out.println("Student ID: <input type='text' name='student_id' required><br><br>");
                out.println("Date: <input type='date' name='date' required><br><br>");
                out.println("Status: <select name='status'><option value='Present'>Present</option><option value='Absent'>Absent</option></select><br><br>");
                out.println("<input type='hidden' name='action' value='saveAttendance'>");
                out.println("<input type='submit' value='Save Attendance'>");
                out.println("</form>");
            }

            con.close();
        } catch (Exception e) {
            out.println("<h3>Error: " + e.getMessage() + "</h3>");
        }
    }

    // handle GET for attendance save
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        if ("saveAttendance".equals(action)) {
            String student_id = request.getParameter("student_id");
            String date = request.getParameter("date");
            String status = request.getParameter("status");

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                Connection con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/college", "root", "your_password");

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO attendance (student_id, date, status) VALUES (?, ?, ?)");
                ps.setString(1, student_id);
                ps.setString(2, date);
                ps.setString(3, status);

                int i = ps.executeUpdate();
                if (i > 0) {
                    out.println("<h3>Attendance Saved Successfully!</h3>");
                } else {
                    out.println("<h3>Failed to Save Attendance!</h3>");
                }

                con.close();
            } catch (Exception e) {
                out.println("Error: " + e.getMessage());
            }
        }
        out.println("<br><a href='login.html'>Back</a>");
    }
}
