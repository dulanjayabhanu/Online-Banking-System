package lk.jiat.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.authentication.mechanism.http.AuthenticationParameters;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.exception.PendingUserAccessViolationException;
import lk.jiat.app.core.model.entity.PendingUser;
import lk.jiat.app.core.model.enums.PendingUserStatus;
import lk.jiat.app.core.model.enums.UserType;
import lk.jiat.app.core.service.PendingUserSession;
import lk.jiat.app.core.service.UserSession;
import lk.jiat.app.core.util.EncryptionManager;

import java.io.IOException;

@WebServlet("/user_login")
public class UserLogin extends HttpServlet {

    @Inject
    private SecurityContext securityContext;

    @EJB
    private UserSession userSession;

    @EJB
    private PendingUserSession pendingUserSession;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String nic = request.getParameter("nic");
        String password = request.getParameter("password");
        // encrypt the user password
        String encryptedPassword = EncryptionManager.encrypt(password);

        PendingUser pendingUser = pendingUserSession.findPendingUserByNic(nic);
        PendingUserStatus pendingUserStatus = null;

        if(pendingUser != null){
            pendingUserStatus = pendingUser.getPendingUserStatus();

            if(pendingUserStatus.equals(PendingUserStatus.PENDING)){
                // PendingUser not approved yet
                throw new PendingUserAccessViolationException(PendingUserStatus.PENDING.name());

            }else if(pendingUserStatus.equals(PendingUserStatus.REJECTED)){
                // PendingUser is rejected
                throw new PendingUserAccessViolationException(PendingUserStatus.REJECTED.name());
            }
        }

        if(pendingUser == null || pendingUserStatus.equals(PendingUserStatus.APPROVED)){
            AuthenticationParameters parameters = AuthenticationParameters
                    .withParams()
                    .credential(new UsernamePasswordCredential(nic, encryptedPassword));

            AuthenticationStatus status = securityContext.authenticate(request, response, parameters);

            String redirectionPath = "/login.jsp";

            if(status == AuthenticationStatus.SUCCESS){
                // authentication process success and begin the application vice user handling
                UserType userType = userSession.getUserTypeByNic(nic);

                // check if the UserType found or not
                if(userType != null){
                    // UserType found and store the user nic in the user session object
                    request.getSession().setAttribute("userNic", nic);

                    if(userType.name().equals(UserType.ADMIN.name())){
                        redirectionPath = "/admin/index.jsp";

                    }else if(userType.name().equals(UserType.USER.name())){
                        redirectionPath = "/user/index.jsp";
                    }

                }else{
                    // UserType not found destroy the session object
                    request.getSession().invalidate();
                }
            }

            response.sendRedirect(request.getContextPath() + redirectionPath);
        }
    }
}
