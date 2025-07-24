package lk.jiat.app.web.filter;

import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.model.entity.User;
import lk.jiat.app.core.model.enums.UserType;
import lk.jiat.app.core.service.UserSession;

import java.io.IOException;

@WebFilter({"/register.jsp", "/login.jsp", "/index.jsp"})
public class LoggedUserFilter implements Filter {
    @EJB
    private UserSession userSession;

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws ServletException, IOException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // get the userNic from httpSession object
        String userNic = (String) request.getSession().getAttribute("userNic");

        // check if the user already logged or not
        if(userNic == null){
            // user not logged in and give access to the request
            filterChain.doFilter(request, response);

        }else{
            // user already logged in and redirect to the index
            User user = userSession.getUserByNic(userNic);
            UserType userType = user.getUserType();

            String destination = "";

            if(userType.name().equals(UserType.ADMIN.name())){
                destination = "/admin/index.jsp";

            }else if(userType.name().equals(UserType.USER.name())){
                destination = "/user/index.jsp";
            }

            response.sendRedirect(request.getContextPath() + destination);
        }
    }
}
