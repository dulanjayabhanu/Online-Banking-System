package lk.jiat.app.web.servlet;

import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.service.UserPreLogoutNotifySession;

import java.io.IOException;

@DeclareRoles({"SUPER_ADMIN", "ADMIN", "USER"})
@RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
@WebServlet({"/user/user_logout", "/admin/admin_logout"})
public class UserLogout extends HttpServlet {
    @EJB
    private UserPreLogoutNotifySession userPreLogoutNotifySession;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getSession().setAttribute("userNic", null);
        request.getSession().invalidate();

        // log the user logout attempt in the logger
        userPreLogoutNotifySession.logUserLogoutAttempt();

        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }
}
