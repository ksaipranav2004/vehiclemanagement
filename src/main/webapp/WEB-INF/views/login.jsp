<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="auth-container">
        <section class="panel auth-panel">
            <h1>Sign in</h1>
            <p class="auth-intro">Sign in to access your admin or user dashboard.</p>
            <c:if test="${not empty success}">
                <div class="alert success" role="status"><c:out value="${success}"/></div>
            </c:if>
            <c:if test="${not empty error}">
                <div class="alert error" role="alert"><c:out value="${error}"/></div>
            </c:if>
            <form class="auth-form" method="post" action="<c:url value='/login'/>">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <div class="field">
                    <label for="username">Username</label>
                    <input id="username" name="username" type="text" maxlength="30" required
                           autocomplete="username" value="<c:out value='${username}'/>">
                </div>
                <div class="field">
                    <label for="password">Password</label>
                    <input id="password" name="password" type="password" maxlength="128" required
                           autocomplete="current-password">
                </div>
                <button class="button primary full-width" type="submit">Sign in</button>
            </form>
            <p class="auth-footer">New user? <a href="<c:url value='/register'/>">Create an account</a></p>
        </section>
    </main>
</body>
</html>
