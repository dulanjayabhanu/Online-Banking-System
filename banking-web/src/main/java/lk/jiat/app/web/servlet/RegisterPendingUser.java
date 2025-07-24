package lk.jiat.app.web.servlet;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.model.entity.PendingUser;
import lk.jiat.app.core.service.PendingUserSession;
import lk.jiat.app.core.util.EncryptionManager;

import java.io.IOException;

@WebServlet("/register_pending_user")
public class RegisterPendingUser extends HttpServlet {
    @EJB
    private PendingUserSession pendingUserSession;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String nic = request.getParameter("nic");
        String addressLine1 = request.getParameter("addressLine1");
        String addressLine2 = request.getParameter("addressLine2");
        String cityId = request.getParameter("cityId");
        String contact = request.getParameter("contact");
        String initialDepositAmount = request.getParameter("initialDepositAmount");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        String destination = "register.jsp";

        if(firstName != null &&
                lastName != null &&
                nic != null &&
                addressLine1 != null &&
                addressLine2 != null &&
                cityId != null &&
                contact != null &&
                initialDepositAmount != null &&
                email != null &&
                password != null){

            // encrypt the password
            String encryptedPassword = EncryptionManager.encrypt(password);

            PendingUser pendingUser = pendingUserSession.validatePendingUser(firstName,
                    lastName,
                    nic,
                    addressLine1,
                    addressLine2,
                    cityId,
                    contact,
                    initialDepositAmount,
                    email,
                    encryptedPassword);

            if(pendingUser != null){
                // user details valid
                pendingUserSession.registerPendingUser(pendingUser);
                destination = "login.jsp";
            }
        }

        response.sendRedirect(request.getContextPath() + "/" + destination);
    }
}
