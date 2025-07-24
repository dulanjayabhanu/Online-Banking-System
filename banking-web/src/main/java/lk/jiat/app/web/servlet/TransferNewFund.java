package lk.jiat.app.web.servlet;

import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lk.jiat.app.core.model.entity.FundTransfer;
import lk.jiat.app.core.model.enums.FundTransferType;
import lk.jiat.app.core.service.FundTransferManageSession;
import lk.jiat.app.core.service.FundTransferRecordSession;
import lk.jiat.app.core.service.FundTransferTimerSession;

import java.io.IOException;

@DeclareRoles({"SUPER_ADMIN", "ADMIN", "USER"})
@RolesAllowed({"SUPER_ADMIN", "ADMIN", "USER"})
@WebServlet("/user/transfer_new_fund")
public class TransferNewFund extends HttpServlet {
    @EJB
    private FundTransferManageSession fundTransferManageSession;

    @EJB
    private FundTransferTimerSession fundTransferTimerSession;

    @EJB
    private FundTransferRecordSession fundTransferRecordSession;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String destination = "/user/index.jsp";

        String sendAccountNumber = request.getParameter("sendAccountNumber");
        String receiveAccountNumber = request.getParameter("receiveAccountNumber");
        String transferMode = request.getParameter("transferMode");
        String scheduleDateTime = request.getParameter("scheduleDateTime");
        String transferAmount = request.getParameter("transferAmount");

        // check if the user is logged or not
        if(request.getSession().getAttribute("userNic") != null){
            // logged user available
            String userNic = (String) request.getSession().getAttribute("userNic");

            FundTransfer fundTransfer = fundTransferManageSession.validateAndGetFundTransfer(
                    userNic,
                    sendAccountNumber,
                    receiveAccountNumber,
                    transferMode,
                    scheduleDateTime,
                    transferAmount
            );

            // check if the fund transaction credentials valid or not
            if(fundTransfer != null){
                // fund transaction credentials valid
                FundTransferType fundTransferType = fundTransfer.getTransferType();

                if(fundTransferType.equals(FundTransferType.SCHEDULE)){
                    fundTransferRecordSession.finalizeFundTransferRecord(fundTransfer, false);
                    fundTransferTimerSession.doTask(userNic, fundTransfer);

                }else if(fundTransferType.equals(FundTransferType.IMMEDIATE)){
                    fundTransferRecordSession.finalizeFundTransferRecord(fundTransfer, true);
                }

                destination = "/user/index.jsp";
            }
        }else{
            destination = "/login.jsp";
        }

        response.sendRedirect(request.getContextPath() + destination);
    }
}
