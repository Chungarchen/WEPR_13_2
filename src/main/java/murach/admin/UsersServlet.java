package murach.admin;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import murach.business.User;
import murach.data.UserDB;

@WebServlet("/userAdmin")   // URL mapping
public class UsersServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        String url = "/index.jsp";

        // Lấy action từ request
        String action = request.getParameter("action");
        if (action == null) {
            action = "display_users";  // mặc định
        }

        if (action.equals("display_users")) {
            // lấy tất cả user
            List<User> users = UserDB.selectUsers();
            request.setAttribute("users", users);
            url = "/index.jsp";

        } else if (action.equals("display_user")) {
            // lấy user theo email
            String email = request.getParameter("email");
            User user = UserDB.selectUser(email);
            session.setAttribute("user", user);
            url = "/user.jsp";

        } else if (action.equals("update_user")) {
            // cập nhật user
            User user = (User) session.getAttribute("user");
            if (user != null) {
                user.setFirstName(request.getParameter("firstName"));
                user.setLastName(request.getParameter("lastName"));

                UserDB.update(user);

                // reload list
                List<User> users = UserDB.selectUsers();
                request.setAttribute("users", users);
                url = "/index.jsp";
            }

        } else if (action.equals("delete_user")) {
            // xóa user
            String email = request.getParameter("email");
            User user = UserDB.selectUser(email);
            if (user != null) {
                UserDB.delete(user);
            }

            // reload list
            List<User> users = UserDB.selectUsers();
            request.setAttribute("users", users);
            url = "/index.jsp";
        }

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
