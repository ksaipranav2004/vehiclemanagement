<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Request error | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container narrow">
        <section class="panel error-panel">
            <h1>Unable to complete request</h1>
            <p><c:out value="${error}" default="Please return to the vehicle list and try again."/></p>
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a class="button primary" href="<c:url value='/vehicles/list'/>">Back to vehicle records</a>
                </c:when>
                <c:otherwise><a class="button primary" href="<c:url value='/login'/>">Back to sign in</a></c:otherwise>
            </c:choose>
        </section>
    </main>
</body>
</html>
