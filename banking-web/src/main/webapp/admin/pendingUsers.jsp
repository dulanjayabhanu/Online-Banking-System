<%@ page import="javax.naming.InitialContext" %>
<%@ page import="javax.naming.NamingException" %>
<%@ page import="lk.jiat.app.core.service.PendingUserSession" %>
<%@ page import="lk.jiat.app.core.model.entity.PendingUser" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Base64" %>
<%@ page import="lk.jiat.app.core.model.enums.PendingUserStatus" %><%--
  Created by IntelliJ IDEA.
  User: dulanjaya
  Date: 7/10/2025
  Time: 10:15 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    try{
        InitialContext context = new InitialContext();
        PendingUserSession pendingUserSession = (PendingUserSession) context.lookup("java:global/banking-ear/banking-user-module/PendingUserSessionBean");

        // get all PendingUser objects that are not approved
        List<PendingUser> pendingUsers = pendingUserSession.getNotApprovedPendingUsers();
        pageContext.setAttribute("pendingUsers", pendingUsers);

    }catch(NamingException e){
        throw new RuntimeException(e);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Pending Users - Admin Dashboard - Banking System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-4Q6Gf2aSP4eDXB8Miphtr37CMZZQ5oXLH2yaXMJ2w8e2ZtHTl7GptT4jmndRuHDT" crossorigin="anonymous">
</head>
<body>
<div class="container-fluid">
    <div class="row">
        <div class="col-12 d-flex flex-row justify-content-between p-3 align-items-center bg-light border border-1">
            <h3>Pending Users</h3>
            <a class="btn btn-light" href="${pageContext.request.contextPath}/admin/" role="button">Go Back</a>
        </div>
        <div class="col-12">
            <div class="row p-3">
                <c:forEach var="pendingUser" items="${pendingUsers}">
                    <div class="card mt-3">
                        <div class="card-header">
                            ID : ${pendingUser.id}
                        </div>
                        <div class="card-body">
                            <table>
                                <tbody>
                                <tr>
                                    <td>First Name : </td>
                                    <td>${pendingUser.firstName}</td>
                                    <td>Last Name : </td>
                                    <td>${pendingUser.lastName}</td>
                                </tr>
                                <tr>
                                    <td>NIC : </td>
                                    <td>${pendingUser.nic}</td>
                                </tr>
                                <tr>
                                    <td>Address Line1 : </td>
                                    <td>${pendingUser.addressLine1}</td>
                                    <td>Address Line2 : </td>
                                    <td>${pendingUser.addressLine2}</td>
                                </tr>
                                <tr>
                                    <td>City : </td>
                                    <td>${pendingUser.city.name}</td>
                                </tr>
                                <tr>
                                    <td>Contact : </td>
                                    <td>${pendingUser.contact}</td>
                                </tr>
                                <tr>
                                    <td>Initial Deposit (LKR) : </td>
                                    <td>${pendingUser.initialDeposit}</td>
                                </tr>
                                <tr>
                                    <td>Email : </td>
                                    <td>${pendingUser.email}</td>
                                </tr>
                                <tr>
                                    <td>Password : </td>
                                    <td><i>User provide a valid password</i></td>
                                </tr>
                                <tr>
                                    <td>Status : </td>
                                    <td>${pendingUser.pendingUserStatus.name()}</td>
                                </tr>
                                </tbody>
                            </table>
                            <div class="d-grid gap-2 d-md-block mt-2">
                                <c:if test="${pendingUser.pendingUserStatus.name() ne 'REJECTED'}">
                                    <%
                                        PendingUser pendingUser = (PendingUser) pageContext.getAttribute("pendingUser");
                                        String encodedNic = Base64.getEncoder().encodeToString(pendingUser.getNic().getBytes());

                                        pageContext.setAttribute("encodedNic", encodedNic);

                                        String encodedApprovalActionType = Base64.getEncoder().encodeToString(PendingUserStatus.APPROVED.name().getBytes());
                                        String encodedRejectionActionType = Base64.getEncoder().encodeToString(PendingUserStatus.REJECTED.name().getBytes());

                                        pageContext.setAttribute("encodedActionTypes", new String[]{encodedApprovalActionType, encodedRejectionActionType});
                                    %>
                                    <a href="approve_pending_user?nic=${encodedNic}&actionType=${encodedActionTypes[0]}" class="btn btn-primary btn-sm">Give Approve</a>
                                    <a href="approve_pending_user?nic=${encodedNic}&actionType=${encodedActionTypes[1]}" class="btn btn-danger btn-sm">Reject User</a>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/js/bootstrap.bundle.min.js" integrity="sha384-j1CDi7MgGQ12Z7Qab0qlWQ/Qqz24Gc6BM0thvEMVjHnfYGF0rmFCozFSxQBxwHKO" crossorigin="anonymous"></script>
</body>
</html>
