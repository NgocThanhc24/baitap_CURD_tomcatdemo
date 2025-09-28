package servlet;

import dao.UserDAO;
import model.User;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/users")
public class UserServlet extends HttpServlet {
    
    private UserDAO userDAO = new UserDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "list";
        }
        
        switch (action) {
            case "form":
                System.out.println("Hiển thị form thêm user");
                showNewForm(request, response);
                break;
            case "list":
                System.out.println("Hiển thị danh sách user");
                listUsers(request, response);
                break;
            case "edit":
                System.out.println("Hiển thị form sửa user");
                showEditForm(request, response);
                break;
            case "delete":
                System.out.println("Xử lý xóa user");
                deleteUser(request, response);
                break;
            default:
                System.out.println("Hiển thị form thêm user");
                showNewForm(request, response);
                break;
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "insert";
        }
        
        switch (action) {
            case "insert":
                System.out.println("Xử lý thêm user");
                insertUser(request, response);
                break;
            case "update":
                System.out.println("Xử lý cập nhật user");
                updateUser(request, response);
                break;
            default:
                System.out.println("Xử lý thêm user");
                insertUser(request, response);
                break;
        }
    }
    
    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Add User</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Add New User</h1>");
            out.println("<form method='post' action='users?action=insert'>");
            out.println("Name: <input type='text' name='name' required><br><br>");
            out.println("Password: <input type='password' name='password' required><br><br>");
            out.println("Email: <input type='email' name='email'><br><br>");
            out.println("Country: <select name='country'>");
            out.println("<option value='VietNam'>VietNam</option>");
            out.println("<option value='US'>US</option>");
            out.println("<option value='Lao'>Lao</option>");
            out.println("<option value='Singapore'>Singapore</option>");
            out.println("</select><br><br>");
            out.println("<input type='submit' value='Save'>");
            out.println("</form>");
            out.println("<br><a href='users?action=list'>View Users</a>");
            out.println("</body>");
            out.println("</html>");
        }
    }
    
    private void insertUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String country = request.getParameter("country");
        
        User user = new User(name, password, email, country);
        userDAO.insertUser(user);
        
        response.setContentType("text/html;charset=UTF-8");
        
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>Success</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<script>");
            out.println("alert('Record successfully saved!');");
            out.println("window.location.href = 'users?action=list';");
            out.println("</script>");
            out.println("</body>");
            out.println("</html>");
        }
    }
    
    private void listUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<User> users = userDAO.selectAllUsers();
        
        response.setContentType("text/html;charset=UTF-8");
        
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<title>User List</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>User List</h1>");
            out.println("<a href='users?action=form'>Add New User</a><br><br>");
            
            if (users.isEmpty()) {
                out.println("<p>No users found.</p>");
            } else {
                out.println("<table border='1'>");
                out.println("<tr><th>ID</th><th>Name</th><th>Password</th><th>Email</th><th>Country</th><th>Actions</th></tr>");
                
                for (User user : users) {
                    out.println("<tr>");
                    out.println("<td>" + user.getId() + "</td>");
                    out.println("<td>" + (user.getName() != null ? user.getName() : "") + "</td>");
                    out.println("<td>" + (user.getPassword() != null ? user.getPassword() : "") + "</td>");
                    out.println("<td>" + (user.getEmail() != null ? user.getEmail() : "") + "</td>");
                    out.println("<td>" + (user.getCountry() != null ? user.getCountry() : "") + "</td>");
                    out.println("<td>");
                    out.println("<a href='users?action=edit&id=" + user.getId() + "'>Edit</a> | ");
                    out.println("<a href='users?action=delete&id=" + user.getId() + "' onclick='return confirm(\"Are you sure?\")'>Delete</a>");
                    out.println("</td>");
                    out.println("</tr>");
                }
                
                out.println("</table>");
            }
            
            out.println("</body>");
            out.println("</html>");
        }
    }
    
    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        User user = userDAO.selectUser(id);
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<html><head><title>Edit User</title></head><body>");
        out.println("<h1>Edit User</h1>");
        
        if (user != null) {
            out.println("<form method='post' action='users?action=update'>");
            out.println("<input type='hidden' name='id' value='" + user.getId() + "'>");
            out.println("Name: <input type='text' name='name' value='" + user.getName() + "' required><br><br>");
            out.println("Password: <input type='password' name='password' value='" + user.getPassword() + "' required><br><br>");
            out.println("Email: <input type='email' name='email' value='" + user.getEmail() + "'><br><br>");
            out.println("Country: <select name='country'>");
            
            String[] countries = {"VietNam", "US", "Lao", "Singapore"};
            for (String country : countries) {
                String selected = country.equals(user.getCountry()) ? " selected" : "";
                out.println("<option value='" + country + "'" + selected + ">" + country + "</option>");
            }
            
            out.println("</select><br><br>");
            out.println("<input type='submit' value='Update'>");
            out.println("</form>");
        } else {
            out.println("<p>User not found!</p>");
        }
        
        out.println("<br><a href='users?action=list'>Back to List</a>");
        out.println("</body></html>");
    }
    
    private void updateUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        
        int id = Integer.parseInt(request.getParameter("id"));
        String name = request.getParameter("name");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String country = request.getParameter("country");
        
        User user = new User(id, name, password, email, country);
        boolean updated = userDAO.updateUser(user);
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<html><head><title>Update Result</title></head><body>");
        out.println("<script>");
        if (updated) {
            out.println("alert('User updated successfully!');");
        } else {
            out.println("alert('Error updating user!');");
        }
        out.println("window.location.href = 'users?action=list';");
        out.println("</script>");
        out.println("</body></html>");
    }
    
    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = Integer.parseInt(request.getParameter("id"));
        boolean deleted = userDAO.deleteUser(id);
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<html><head><title>Delete Result</title></head><body>");
        out.println("<script>");
        if (deleted) {
            out.println("alert('User deleted successfully!');");
        } else {
            out.println("alert('Error deleting user!');");
        }
        out.println("window.location.href = 'users?action=list';");
        out.println("</script>");
        out.println("</body></html>");
    }
}
