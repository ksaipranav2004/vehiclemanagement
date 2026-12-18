<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Registered users | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container">
        <div class="page-heading">
            <div>
                <h1>Registered users</h1>
                <p>View accounts registered to the user portal.</p>
            </div>
        </div>
        <section class="panel">
            <c:choose>
                <c:when test="${empty users}">
                    <div class="empty-state"><h3>No users registered</h3></div>
                </c:when>
                <c:otherwise>
                    <div class="table-scroll">
                        <table>
                            <thead><tr><th scope="col">ID</th><th scope="col">Name</th><th scope="col">Username</th><th scope="col">Role</th></tr></thead>
                            <tbody>
                                <c:forEach var="account" items="${users}">
                                    <tr>
                                        <td><c:out value="${account.id}"/></td>
                                        <td><c:out value="${account.name}"/></td>
                                        <td><c:out value="${account.username}"/></td>
                                        <td><span class="type-label"><c:out value="${account.role}"/></span></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</body>
</html>
