<%--
  Created by IntelliJ IDEA.
  User: dulanjaya
  Date: 7/10/2025
  Time: 10:00 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin DashBoard - Banking System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.6/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-4Q6Gf2aSP4eDXB8Miphtr37CMZZQ5oXLH2yaXMJ2w8e2ZtHTl7GptT4jmndRuHDT" crossorigin="anonymous">
</head>
<body>
<div class="container-fluid">
    <div class="row d-flex justify-content-center align-items-center" style="height: 100vh;">
        <div class="col-12 col-sm-12 col-md-6 col-lg-6 dg-primary d-flex flex-column align-items-center justify-content-center p-3">
            <h3>Admin Dashboard</h3>
            <h6>Main Actions</h6>
            <div class="col-12 d-grid gap-2 mt-3">
                <a href="${pageContext.request.contextPath}/admin/pendingUsers.jsp" class="btn btn-primary" role="button" aria-disabled="true">Manage Pending Users</a>
                <a href="admin_logout" class="btn btn-light" role="button" aria-disabled="true">Logout</a>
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
