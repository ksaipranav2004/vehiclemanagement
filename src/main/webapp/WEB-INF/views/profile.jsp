<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My profile | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container narrow">
        <div class="page-heading"><div><h1>My profile</h1><p>Your registered account information.</p></div></div>
        <section class="panel profile-panel">
            <dl class="profile-list">
                <div><dt>Full name</dt><dd><c:out value="${sessionScope.currentUser.name}"/></dd></div>
                <div><dt>Username</dt><dd><c:out value="${sessionScope.currentUser.username}"/></dd></div>
                <div><dt>Account role</dt><dd><span class="type-label"><c:out value="${sessionScope.currentUser.role}"/></span></dd></div>
            </dl>
            <a class="button primary" href="<c:url value='/vehicles/list'/>">View vehicles</a>
        </section>
    </main>
</body>
</html>
