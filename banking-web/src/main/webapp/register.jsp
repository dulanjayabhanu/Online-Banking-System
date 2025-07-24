<%--
  Created by IntelliJ IDEA.
  User: dulanjaya
  Date: 7/8/2025
  Time: 8:49 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page import="javax.naming.InitialContext" %>
<%@ page import="javax.naming.NamingException" %>
<%@ page import="lk.jiat.app.core.service.PendingUserUtilityManageSession" %>
<%@ page import="java.text.DecimalFormat" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="c" uri="jakarta.tags.core" %>

<%
    try{
        InitialContext context = new InitialContext();
        PendingUserUtilityManageSession pendingUserUtilityManageSession = (PendingUserUtilityManageSession) context.lookup("lk.jiat.app.core.service.PendingUserUtilityManageSession");

        // get the initial deposit amount
        pageContext.setAttribute("initialDepositAmount", Integer.parseInt(pendingUserUtilityManageSession.getInitialDepositAmount()));

        String formattedInitialDepositAmount =  new DecimalFormat("###,###.##").format(Double.parseDouble(pendingUserUtilityManageSession.getInitialDepositAmount()));
        pageContext.setAttribute("formattedInitialDepositAmount", formattedInitialDepositAmount);

        // get cities
        pageContext.setAttribute("cities", pendingUserUtilityManageSession.getAddressCities());
    }catch(NamingException e){
        throw new RuntimeException(e);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Account Open Request Form - Banking System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-4Q6Gf2aSP4eDXB8Miphtr37CMZZQ5oXLH2yaXMJ2w8e2ZtHTl7GptT4jmndRuHDT" crossorigin="anonymous">
</head>
<body>
<div class="container-fluid">
    <div class="row d-flex justify-content-center align-items-center p-4">
        <div class="col-12 col-sm-12 col-md-6 col-lg-6 card">
            <div class="card-body">
                <h4 class="text-center">Account Open Request Form</h4>
                <form action="register_pending_user" method="post">
                    <div class="col-12 mt-4">
                        <div class="row">
                            <div class="col-12 col-md-6 col-lg-6">
                                <span class="form-label">First Name</span>
                                <input type="text" class="form-control" name="firstName" />
                            </div>
                            <div class="col-12 col-md-6 col-lg-6">
                                <span class="form-label">Last Name</span>
                                <input type="text" class="form-control" name="lastName"/>
                            </div>
                        </div>
                    </div>
                    <div class="mt-2">
                        <span class="form-label">NIC</span>
                        <input type="text" class="form-control" name="nic"/>
                    </div>
                    <div class="col-12 mt-3">
                        <div class="row">
                            <div class="col-12 col-md-6 col-lg-6">
                                <span class="form-label">Address Line 1</span>
                                <input type="text" class="form-control" name="addressLine1" />
                            </div>
                            <div class="col-12 col-md-6 col-lg-6">
                                <span class="form-label">Address Line 2</span>
                                <input type="text" class="form-control" name="addressLine2"/>
                            </div>
                        </div>
                    </div>
                    <div class="mt-2">
                        <span class="form-label">City</span>
                        <select class="form-select" aria-label="Default select example" name="cityId">
                            <option value="0" selected>Select City</option>
                            <c:forEach var="city" items="${cities}">
                                <option value="${city.id}">${city.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mt-2">
                        <span class="form-label">Contact</span>
                        <input type="tel" class="form-control" name="contact"/>
                    </div>
                    <div class="mt-2">
                        <span class="form-label">Initial Deposit</span>
                        <div class="input-group mb-3">
                            <span class="input-group-text">LKR</span>
                            <input type="number" min="${initialDepositAmount}" value="${initialDepositAmount}" name="initialDepositAmount" class="form-control" aria-label="Amount (to the nearest dollar)">
                            <span class="input-group-text">.00</span>
                        </div>
                        <div class="form-text">
                            Minimum required: LKR ${formattedInitialDepositAmount}
                        </div>
                    </div>
                    <div class="mt-2">
                        <span class="form-label">Email address</span>
                        <input type="email" class="form-control" name="email"/>
                    </div>
                    <div class="mt-2">
                        <span class="form-label">Password</span>
                        <input type="password" class="form-control" name="password" aria-describedby="passwordHelpBlock"/>
                        <div class="form-text">
                            Your password must be 8 characters long, contain letters(A-a) and numbers, special characters and must not contain spaces, or emoji.
                        </div>
                    </div>
                    <div class="mt-3 d-grid">
                        <button type="submit" class="btn btn-primary">Continue</button>
                    </div>
                </form>

                <div class="mt-4 d-flex justify-content-center">
                    <a href="login.jsp" class="link-secondary link-offset-2 link-offset-3-hover link-underline link-underline-opacity-0 link-underline-opacity-75-hover">
                        Already have an Account? LogIn
                    </a>
                </div>
            </div>
        </div>
        <div class="col-12 text-center mt-3">
            <span class="text-muted">Developed By Dulanjaya Bhanu - Banking System - All Rights Reserved</span>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/js/bootstrap.bundle.min.js" integrity="sha384-j1CDi7MgGQ12Z7Qab0qlWQ/Qqz24Gc6BM0thvEMVjHnfYGF0rmFCozFSxQBxwHKO" crossorigin="anonymous"></script>
</body>
</html>
