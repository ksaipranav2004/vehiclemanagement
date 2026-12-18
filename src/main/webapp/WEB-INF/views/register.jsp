<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Register | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="auth-container">
        <section class="panel auth-panel">
            <h1>Create your account</h1>
            <p class="auth-intro">Register as a user to browse vehicle records.</p>
            <c:if test="${not empty error}">
                <div class="alert error" role="alert"><c:out value="${error}"/></div>
            </c:if>
            <form class="auth-form" method="post" action="<c:url value='/register'/>">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <div class="field">
                    <label for="name">Full name</label>
                    <input id="name" name="name" type="text" maxlength="80" required
                           autocomplete="name" value="<c:out value='${name}'/>">
                </div>
                <div class="field">
                    <label for="username">Username</label>
                    <input id="username" name="username" type="text" minlength="3" maxlength="30"
                           pattern="[A-Za-z0-9_]{3,30}" required autocomplete="username"
                           value="<c:out value='${username}'/>">
                    <small>3–30 letters, numbers or underscores.</small>
                </div>
                <div class="field">
                    <label for="password">Password</label>
                    <input id="password" name="password" type="password" minlength="8" maxlength="128"
                           required autocomplete="new-password">
                    <small>At least 8 characters.</small>
                </div>
                <div class="field">
                    <label for="confirmPassword">Confirm password</label>
                    <input id="confirmPassword" name="confirmPassword" type="password"
                           minlength="8" maxlength="128" required autocomplete="new-password">
                </div>
                <button class="button primary full-width" type="submit">Create account</button>
            </form>
            <p class="auth-footer">Already registered? <a href="<c:url value='/login'/>">Sign in</a></p>
        </section>
    </main>
</body>
</html>
