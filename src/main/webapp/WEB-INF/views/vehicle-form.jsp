<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:choose>
    <c:when test="${editing}">
        <c:set var="pageTitle" value="Edit vehicle"/>
        <c:url var="formAction" value="/vehicles/update"/>
    </c:when>
    <c:otherwise>
        <c:set var="pageTitle" value="Submit vehicle request"/>
        <c:url var="formAction" value="/vehicles/create"/>
    </c:otherwise>
</c:choose>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${pageTitle}"/> | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container narrow">
        <a class="back-link" href="<c:url value='/vehicles/list'/>">← Back to vehicle records</a>
        <div class="page-heading">
            <div>
                <h1><c:out value="${pageTitle}"/></h1>
                <p><c:choose><c:when test="${editing}">Edit vehicle details. Registration scheduling is separate.</c:when><c:otherwise>Enter vehicle details. Only the admin can assign the registration date and time.</c:otherwise></c:choose></p>
            </div>
        </div>

        <c:if test="${not empty error}">
            <div class="alert error" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <section class="panel form-panel">
            <h2>Vehicle information</h2>
            <form class="vehicle-form" action="<c:out value='${formAction}'/>" method="post">
                <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                <c:if test="${editing}">
                    <input type="hidden" name="id" value="<c:out value='${vehicle.id}'/>">
                </c:if>

                <div class="form-grid">
                    <div class="field full">
                        <label for="vehicleNumber">Vehicle number</label>
                        <input id="vehicleNumber" name="vehicleNumber" type="text" required
                               maxlength="30" pattern="[A-Za-z0-9 \-]{3,30}" placeholder="TG09AB1234"
                               value="<c:out value='${vehicle.vehicleNumber}'/>" autocomplete="off">
                        <small>Letters and numbers; spaces and hyphens are removed when saved.</small>
                    </div>
                    <div class="field">
                        <label for="brand">Brand</label>
                        <input id="brand" name="brand" type="text" maxlength="60" required
                               placeholder="Honda" value="<c:out value='${vehicle.brand}'/>">
                    </div>
                    <div class="field">
                        <label for="model">Model</label>
                        <input id="model" name="model" type="text" maxlength="60" required
                               placeholder="City" value="<c:out value='${vehicle.model}'/>">
                    </div>
                    <div class="field">
                        <label for="type">Vehicle type</label>
                        <select id="type" name="type" required>
                            <option value="">Select a type</option>
                            <c:forEach var="typeOption" items="${types}">
                                <option value="<c:out value='${typeOption}'/>"
                                        <c:if test="${vehicle.type eq typeOption}">selected</c:if>>
                                    <c:out value="${typeOption}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="form-footer">
                    <a class="button secondary" href="<c:url value='/vehicles/list'/>">Cancel</a>
                    <button class="button primary" type="submit">
                        <c:choose>
                            <c:when test="${editing}">Save changes</c:when>
                            <c:otherwise>Submit request</c:otherwise>
                        </c:choose>
                    </button>
                </div>
            </form>
        </section>
    </main>
</body>
</html>
