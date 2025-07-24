<%@ page import="lk.jiat.app.core.model.enums.PendingUserStatus" %><%--
  Created by IntelliJ IDEA.
  User: dulanjaya
  Date: 7/16/2025
  Time: 2:08 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page isErrorPage="true" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    boolean isUserStillPending = false;
    boolean isUserRejected = false;

    // check if the exception object available
    if(exception != null){
        // exception available and the exception message
        String pendingUserStatus = exception.getMessage();

        // validate the message type
        if(pendingUserStatus.equals(PendingUserStatus.PENDING.name())){
            // Exception is throws due to user approval process is not completed yet
            isUserStillPending = true;

        }else if(pendingUserStatus.equals(PendingUserStatus.REJECTED.name())){
            // Exception is throws due to user has been rejected
            isUserRejected = true;
        }
    }

    // put the user validation dependencies to page context
    pageContext.setAttribute("isUserStillPending", isUserStillPending);
    pageContext.setAttribute("isUserRejected", isUserRejected);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Access Denied - Banking System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-4Q6Gf2aSP4eDXB8Miphtr37CMZZQ5oXLH2yaXMJ2w8e2ZtHTl7GptT4jmndRuHDT" crossorigin="anonymous">
</head>
<body>
<div class="container-fluid">
    <div class="row d-flex justify-content-center align-items-center" style="height: 100vh;">
        <div class="col-12 col-sm-12 col-md-6 col-lg-6 dg-primary d-flex flex-column align-items-center justify-content-center p-3">
            <c:choose>
                <c:when test="${isUserStillPending}">
                    <h4 class="text-center">Your account request is still under review</h4>
                    <span class="text-center">Please wait while we verify your information. You’ll be notified once your account is approved by our administrators.</span>
                </c:when>
                <c:when test="${isUserRejected}">
                    <h4 class="text-center">Your account request has been rejected</h4>
                    <span class="text-center">Unfortunately, your request to open a bank account has been denied. For more details, please contact our support team or visit your nearest branch.</span>
                </c:when>
                <c:otherwise>
                </c:otherwise>
            </c:choose>
            <div class="col-12 d-grid gap-2 mt-3">
                <a href="${pageContext.request.contextPath}/index.jsp" class="btn btn-primary" role="button" aria-disabled="true">Go Home</a>
            </div>
        </div>
        <div class="col-12 text-center mt-3">
            <span class="text-muted">Banking System - All Rights Reserved</span>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/js/bootstrap.bundle.min.js" integrity="sha384-j1CDi7MgGQ12Z7Qab0qlWQ/Qqz24Gc6BM0thvEMVjHnfYGF0rmFCozFSxQBxwHKO" crossorigin="anonymous"></script>
</body>
</html>