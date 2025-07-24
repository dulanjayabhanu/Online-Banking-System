<%--
  Created by IntelliJ IDEA.
  User: dulanjaya
  Date: 7/12/2025
  Time: 7:08 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page import="javax.naming.InitialContext" %>
<%@ page import="java.rmi.Naming" %>
<%@ page import="javax.naming.NamingException" %>
<%@ page import="lk.jiat.app.core.service.UserSession" %>
<%@ page import="lk.jiat.app.core.service.AccountManageSession" %>
<%@ page import="lk.jiat.app.core.model.entity.Account" %>
<%@ page import="java.util.List" %>
<%@ page import="lk.jiat.app.core.model.enums.FundTransferType" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="lk.jiat.app.core.util.EnvironmentVariableManager" %>
<%@ page import="java.text.DecimalFormat" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    try{
        // get the http session object
        HttpSession httpSession = request.getSession();

        // check if the user logged or not
        if(httpSession.getAttribute("userNic") != null){
            // user already login
            String nic = (String) httpSession.getAttribute("userNic");

            // lookup the AccountManageSession object
            InitialContext context = new InitialContext();
            AccountManageSession accountManageSession = (AccountManageSession) context.lookup("java:global/banking-ear/banking-account-module/AccountManageSessionBean");
            List<String> accountNumbers = accountManageSession.getAccountNumbersByUser(nic);

            // put the account numbers to the page context
            pageContext.setAttribute("accountNumbers", accountNumbers);

            // get all the fund transfer types
            FundTransferType[] fundTransferTypes = new FundTransferType[]{
                    FundTransferType.SCHEDULE,
                    FundTransferType.IMMEDIATE
            };

            // put fundTransferTypes to page context
            pageContext.setAttribute("fundTransferTypes", fundTransferTypes);

            // get mix and max fund transfer amounts
            String formattedMinTransferAmount = new DecimalFormat("###,###.##").format(Double.parseDouble(EnvironmentVariableManager.getProperty("account.transaction.minTransferAmount")));
            String formattedMaxTransferAmount = new DecimalFormat("###,###.##").format(Double.parseDouble(EnvironmentVariableManager.getProperty("account.transaction.maxTransferAmount")));

            // put formatted min and max transfer amount to page context
            pageContext.setAttribute("formattedMinTransferAmount", formattedMinTransferAmount);
            pageContext.setAttribute("formattedMaxTransferAmount", formattedMaxTransferAmount);

            // put min and max transfer amount to page context
            pageContext.setAttribute("minTransferAmount", Integer.parseInt(EnvironmentVariableManager.getProperty("account.transaction.minTransferAmount")));
            pageContext.setAttribute("maxTransferAmount", Integer.parseInt(EnvironmentVariableManager.getProperty("account.transaction.maxTransferAmount")));

            // get the maximum schedule day count
            String maxScheduleDays = EnvironmentVariableManager.getProperty("account.transaction.maxScheduleDays");
            //put the maxScheduleDay count to page context
            pageContext.setAttribute("maxScheduleDays", maxScheduleDays);
        }else{
            // user not login
            response.sendRedirect(request.getContextPath() + "/login.jsp");
        }
    }catch(NamingException e){
        throw new RuntimeException(e);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>New Fund Transfer - Banking System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-4Q6Gf2aSP4eDXB8Miphtr37CMZZQ5oXLH2yaXMJ2w8e2ZtHTl7GptT4jmndRuHDT" crossorigin="anonymous">
</head>
<body>
<div class="container-fluid">
    <div class="row">
        <div class="col-12 d-flex flex-row justify-content-between p-3 align-items-center bg-light border border-1">
            <h3>New Fund Transfer</h3>
            <a class="btn btn-light" href="${pageContext.request.contextPath}/user/index.jsp" role="button">Go Back</a>
        </div>
        <div class="col-12">
            <div class="row d-flex justify-content-center align-items-center p-4">
                <div class="col-12 col-sm-12 col-md-6 col-lg-6 card">
                    <div class="card-body">
                        <form action="transfer_new_fund" method="post">
                            <div class="col-12 mt-4">
                                <div class="row">
                                    <div class="col-12 col-md-6 col-lg-6">
                                        <span class="form-label">Your Account Number</span>
                                        <select class="form-select" aria-label="Default select example" name="sendAccountNumber">
                                            <c:forEach var="accountNumber" items="${accountNumbers}">
                                                <option value="${accountNumber}">${accountNumber}</option>
                                            </c:forEach>
                                        </select>
                                    </div>
                                    <div class="col-12 col-md-6 col-lg-6">
                                        <span class="form-label">Receiving Account Number</span>
                                        <input type="number" class="form-control" minlength="11" maxlength="11" min="10000000000" max="99999999999" name="receiveAccountNumber"/>
                                    </div>
                                </div>
                            </div>
                            <div class="mt-2">
                                <span class="form-label">Transfer Amount</span>
                                <div class="input-group mb-3">
                                    <span class="input-group-text">LKR</span>
                                    <input type="number" min="${minTransferAmount}" max="${maxTransferAmount}" value="${minTransferAmount}" name="transferAmount" class="form-control" aria-label="Amount (to the nearest dollar)">
                                    <span class="input-group-text">.00</span>
                                </div>
                                <div class="form-text">
                                    Minimum Required: LKR ${formattedMinTransferAmount}, Maximum Limit : LKR ${formattedMaxTransferAmount} per day
                                </div>
                            </div>
                            <div class="mt-2">
                                <span class="form-label">Transaction Type</span>
                                <div class="col-12">
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="transferMode" id="immediate-transfer" checked value="${fundTransferTypes[1]}">
                                        <label class="form-check-label" for="immediate-transfer">Immediate Transfer</label>
                                    </div>
                                    <div class="form-check form-check-inline">
                                        <input class="form-check-input" type="radio" name="transferMode" id="schedule-transfer" value="${fundTransferTypes[0]}">
                                        <label class="form-check-label" for="schedule-transfer">Scheduled Transfer</label>
                                    </div>
                                </div>
                            </div>
                            <div class="col-12 mt-3" style="display: none" id="schedule-date-time-section">
                                <div class="row">
                                    <div class="col-12">
                                        <span class="form-label">Schedule Date & Time</span>
                                        <input type="datetime-local" class="form-control" id="schedule-date-time" name="scheduleDateTime" />
                                        <div class="form-text">
                                            <sup>&ast;</sup>Note: You can schedule fund transfers up to ${maxScheduleDays} days in advance. Please select a date and time within this range
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div class="mt-3 d-grid">
                                <button type="submit" class="btn btn-primary">Submit</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/js/bootstrap.bundle.min.js" integrity="sha384-j1CDi7MgGQ12Z7Qab0qlWQ/Qqz24Gc6BM0thvEMVjHnfYGF0rmFCozFSxQBxwHKO" crossorigin="anonymous"></script>
<script>
    document.getElementById("immediate-transfer").addEventListener("click", event =>{
        toggleScheduleDateTimeComponent();
    });

    document.getElementById("schedule-transfer").addEventListener("click", event =>{
        toggleScheduleDateTimeComponent();
    });

    function toggleScheduleDateTimeComponent(){
        const immediateTransfer = document.getElementById("immediate-transfer");
        const scheduleTransfer = document.getElementById("schedule-transfer");
        const scheduleDateTimeSection = document.getElementById("schedule-date-time-section");
        const scheduleDateTime = document.getElementById("schedule-date-time");

        if(immediateTransfer.checked && !scheduleTransfer.checked){
            // switched to the immediate transfer option
            scheduleDateTimeSection.style.display = "none";
            scheduleDateTime.disabled = true;

        }else if(!immediateTransfer.checked && scheduleTransfer.checked){
            // switched to the schedule transfer option
            scheduleDateTimeSection.style.display = "block";
            scheduleDateTime.disabled = false;
        }
    }
</script>
</body>
</html>

