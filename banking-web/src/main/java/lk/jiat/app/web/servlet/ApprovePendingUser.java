package lk.jiat.app.web.servlet;

import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.model.entity.PendingUser;
import lk.jiat.app.core.model.enums.PendingUserStatus;
import lk.jiat.app.core.service.PendingUserSession;
import lk.jiat.app.core.service.UserApprovalManageService;

import java.io.IOException;
import java.util.Base64;

@DeclareRoles({"SUPER_ADMIN", "ADMIN"})
@RolesAllowed({"SUPER_ADMIN", "ADMIN"})
@WebServlet("/admin/approve_pending_user")
public class ApprovePendingUser extends HttpServlet {
    @EJB
    private PendingUserSession pendingUserSession;

    @EJB
    private UserApprovalManageService userApprovalManageService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String encodedNic = request.getParameter("nic");
        String encodedActionType = request.getParameter("actionType");

        // check if the nic parameter available or not
        if(encodedNic != null &&
                !encodedNic.isBlank() &&
                encodedActionType != null &&
                !encodedActionType.isBlank()
        ){
            // nic found and decode the nic
            byte[] nicAsBytes = Base64.getDecoder().decode(encodedNic);
            String decodedNic = new String(nicAsBytes);

            PendingUser pendingUser = pendingUserSession.findPendingUserByNic(decodedNic);

            // check if the PendingUser available or not
            if(pendingUser != null){
                // PendingUser available
                byte[] actionTypeAsBytes = Base64.getDecoder().decode(encodedActionType);
                String decodedActionType = new String(actionTypeAsBytes);

                if(decodedActionType.equals(PendingUserStatus.APPROVED.name())){
                    // choose Approval action type
                    userApprovalManageService.approveUser(pendingUser);

                }else if(decodedActionType.equals(PendingUserStatus.REJECTED.name())){
                    // choose Rejection action type
                    userApprovalManageService.rejectUser(pendingUser);
                }
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/pendingUsers.jsp");
    }
}
