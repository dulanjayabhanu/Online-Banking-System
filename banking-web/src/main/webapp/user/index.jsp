<%--
  Created by IntelliJ IDEA.
  User: dulanjaya
  Date: 7/12/2025
  Time: 9:11 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page import="javax.naming.InitialContext" %>
<%@ page import="javax.naming.NamingException" %>
<%@ page import="lk.jiat.app.core.service.UserSession" %>
<%@ page import="lk.jiat.app.core.model.entity.User" %>
<%@ page import="lk.jiat.app.core.dto.UserDTO" %>
<%@ page import="lk.jiat.app.core.service.FundTransferManageSession" %>
<%@ page import="lk.jiat.app.core.dto.FundTransferDTO" %>
<%@ page import="java.util.List" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    try{
        InitialContext context = new InitialContext();
        // lookup the UserSession object and FundTransferManageSession
        UserSession userSession = (UserSession) context.lookup("lk.jiat.app.core.service.UserSession#lk.jiat.app.core.service.UserSession");
        FundTransferManageSession fundTransferManageSession = (FundTransferManageSession) context.lookup("java:global/banking-ear/banking-account-module/FundTransferManageSessionBean");

        // get the HttpSession object
        HttpSession httpSession = request.getSession();

        // get the user NIC from the HttpSession object
        String nic = (String) httpSession.getAttribute("userNic");

        // check if the user login or not
        if(nic != null){
            // user found
            User user = userSession.getUserByNic(nic);
            String fullName = user.getFirstName() + " " + user.getLastName();
            String address = user.getAddressLine1() + ", " + user.getAddressLine2() + ", " + user.getCity().getName();

            // construct the UserDTO object
            UserDTO userDTO = new UserDTO(fullName,
                    user.getNic(),
                    address,
                    user.getContact(),
                    user.getEmail());

            // put the UserDTO to PageScope
            pageContext.setAttribute("userDTO", userDTO);

            // put the Account List for user to PageContext
            pageContext.setAttribute("accounts", user.getAccounts());

            // get all the FundTransferDTOs for this user
            List<FundTransferDTO> fundTransferDTOs = fundTransferManageSession.getUserViceFundTransfers(nic);

            // put the FundTransferDTOs to page context
            pageContext.setAttribute("fundTransferDTOs", fundTransferDTOs);
        }else{
            // user not found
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
    <title>User Home - Banking System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-4Q6Gf2aSP4eDXB8Miphtr37CMZZQ5oXLH2yaXMJ2w8e2ZtHTl7GptT4jmndRuHDT" crossorigin="anonymous">
</head>
<body>
<div class="container-fluid">
    <div class="row">
        <div class="col-12 d-flex flex-row justify-content-between p-3 align-items-center bg-light border border-1">
            <h5>Banking System</h5>
            <a class="btn btn-light" href="user_logout" role="button">Logout</a>
        </div>
        <div class="col-12">
            <div class="row">
                <%-- user detail section start --%>
                <div class="col-12 col-sm-12 col-md-12 col-lg-3 col-xl-3 d-none d-sm-none d-md-none d-lg-flex d-xl-flex border-end border-1">
                    <div class="col-12 d-flex flex-column justify-content-start ps-3 pt-3 pe-2 pb-2">
                        <div class="col-12">
                            <h5 class="ps-0">User Details</h5>
                        </div>
                        <div class="col-12 pt-2">
                            <table>
                                <tbody>
                                <tr>
                                    <td>Full Name : </td>
                                    <td>${userDTO.fullName}</td>
                                </tr>
                                <tr>
                                    <td>NIC : </td>
                                    <td>${userDTO.nic}</td>
                                </tr>
                                <tr>
                                    <td>Address : </td>
                                    <td>${userDTO.address}</td>
                                </tr>
                                <tr>
                                    <td>Contact : </td>
                                    <td>${userDTO.contact}</td>
                                </tr>
                                <tr>
                                    <td>Email : </td>
                                    <td>${userDTO.email}</td>
                                </tr>
                                </tbody>
                            </table>
                        </div>
                        <div class="col-12 pt-3">
                            <h5 class="ps-0">Fund Transfer</h5>
                        </div>
                        <div class="col-12 pt-2 d-grid">
                            <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/user/fundTransfer.jsp" role="button">Make a New Transfer</a>
                        </div>
                    </div>
                </div>
                <%-- user detail section end --%>
                <%-- auction section start --%>
                <div class="col-12 col-sm-12 col-md-12 col-lg-9 col-xl-9">
                    <div class="row ps-3 pt-3 pe-2 pb-2">
                        <div class="col-12">
                            <h5 class="ps-0">Your Accounts</h5>
                        </div>
                        <div class="col-12">
                            <div class="row">
                                <%-- account card loading area start --%>
                                <c:forEach var="account" items="${accounts}">
                                    <div class="col-12 pt-3">
                                        <div class="card w-100">
                                            <div class="card-body">
                                                <table>
                                                    <tbody>
                                                    <tr>
                                                        <td>Account No : </td>
                                                        <td>
                                                            <span class="mb-2 text-body-secondary">${account.accountNumber}</span>
                                                        </td>
                                                    </tr>
                                                    <tr>
                                                        <td>Current Balance (LKR) : </td>
                                                        <td>
                                                            <span class="card-text">${account.balance}</span>
                                                        </td>
                                                    </tr>
                                                    <tr>
                                                        <td>Interest Rate (%) : </td>
                                                        <td>
                                                            <span class="card-text">${account.interestRate}</span>
                                                        </td>
                                                    </tr>
                                                    <tr>
                                                        <td>Account type : </td>
                                                        <td>
                                                            <span class="card-text">${account.accountType.name()}</span>
                                                        </td>
                                                    </tr>
                                                    <tr>
                                                        <td>Account Status : </td>
                                                        <td>
                                                            <span class="card-text">${account.accountStatus.name()}</span>
                                                        </td>
                                                    </tr>
                                                    </tbody>
                                                </table>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                                <%-- account card loading area end --%>
                            </div>
                        </div>
                        <div class="col-12 pt-3">
                            <h5 class="ps-0">Fund Transfer History</h5>
                        </div>
                        <div class="col-12">
                            <div class="row">
                                <div class="col-12">
                                    <table class="table table-bordered table-hover">
                                        <tbody>
                                        <tr>
                                            <th class="h6">#.</th>
                                            <th class="h6">Transfer Date</th>
                                            <th class="h6">Send Account No.</th>
                                            <th class="h6">Receive Account No.</th>
                                            <th class="h6">Transfer Amount (LKR)</th>
                                            <th class="h6">Transfer Type</th>
                                            <th class="h6">Transfer Status</th>
                                        </tr>
                                        <%! int iterator = 1; %>
                                        <c:forEach var="fundTransferDTO" items="${fundTransferDTOs}">
                                            <tr>
                                                <td><%= iterator < 10 ? ("0" + iterator) : iterator %></td>
                                                <td>${fundTransferDTO.transferDate}</td>
                                                <td>${fundTransferDTO.sendAccountNumber}</td>
                                                <td>${fundTransferDTO.receiveAccountNumber}</td>
                                                <td>${fundTransferDTO.transferAmount}</td>
                                                <td>${fundTransferDTO.transferType}</td>
                                                <td>${fundTransferDTO.transferStatus}</td>
                                            </tr>
                                            <% iterator++; %>
                                        </c:forEach>
                                        <% iterator = 1; %>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <%-- auction section end --%>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/js/bootstrap.bundle.min.js" integrity="sha384-j1CDi7MgGQ12Z7Qab0qlWQ/Qqz24Gc6BM0thvEMVjHnfYGF0rmFCozFSxQBxwHKO" crossorigin="anonymous"></script>
</body>
</html>
