<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Review registration request | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
<%@ include file="header.jspf" %>
<main class="container narrow">
    <a class="back-link" href="<c:url value='/vehicles/list'/>">← Back to requests</a>
    <div class="page-heading"><div><h1>Review registration request</h1><p>Assign a registration appointment, reject the request, or mark registration completed.</p></div></div>
    <c:if test="${not empty error}"><div class="alert error" role="alert"><c:out value="${error}"/></div></c:if>
    <section class="panel form-panel">
        <dl class="profile-list">
            <div><dt>Submitted by</dt><dd><c:out value="${vehicle.ownerName}" default="Legacy / unassigned"/></dd></div>
            <div><dt>Vehicle number</dt><dd><c:out value="${vehicle.vehicleNumber}"/></dd></div>
            <div><dt>Brand / Model / Type</dt><dd><c:out value="${vehicle.brand}"/> / <c:out value="${vehicle.model}"/> / <c:out value="${vehicle.type}"/></dd></div>
            <div><dt>Current status</dt><dd><span class="status status-${vehicle.status}"><c:out value="${vehicle.status}"/></span></dd></div>
        </dl>
        <c:choose>
        <c:when test="${vehicle.status eq 'Completed'}">
            <div class="alert success">Registration completed. The user has been notified on their dashboard to collect the RC and documents.</div>
            <p>Registration appointment: <c:out value="${vehicle.registrationDate}"/> at <c:out value="${vehicle.registrationTimeDisplay}"/> IST.</p>
        </c:when>
        <c:otherwise>
        <h2>Registration appointment</h2>
        <form class="vehicle-form" method="post" action="<c:url value='/vehicles/schedule'/>">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="id" value="<c:out value='${vehicle.id}'/>">
            <div class="form-grid">
                <div class="field">
                    <label for="registrationDate">Registration date</label>
                    <input id="registrationDate" name="registrationDate" type="date" required max="9999-12-31" value="<c:out value='${vehicle.registrationDate}'/>">
                </div>
                <div class="field">
                    <label for="registrationTime12">Registration time (IST)</label>
                    <div class="time-fields">
                        <input id="registrationTime12" name="registrationTime12" type="text" required
                               placeholder="10:30" maxlength="5" pattern="(0?[1-9]|1[0-2]):[0-5][0-9]"
                               value="<c:out value='${vehicle.registrationTime12}'/>">
                        <select name="period" aria-label="AM or PM" required>
                            <option value="">AM / PM</option>
                            <option value="AM" <c:if test="${vehicle.registrationPeriod eq 'AM'}">selected</c:if>>AM</option>
                            <option value="PM" <c:if test="${vehicle.registrationPeriod eq 'PM'}">selected</c:if>>PM</option>
                        </select>
                    </div>
                    <small>Enter hours and minutes in 12-hour format.</small>
                </div>
            </div>
            <p class="schedule-note">Approving saves the appointment. Rejecting clears any existing appointment. After registration is finished, mark the approved request as completed.</p>
            <div class="form-footer">
                <a class="button secondary" href="<c:url value='/vehicles/list'/>">Cancel</a>
                <button class="button danger" name="status" value="Rejected" type="submit" formnovalidate>Reject</button>
                <button class="button primary" name="status" value="Approved" type="submit">Approve &amp; schedule</button>
                <c:if test="${vehicle.status eq 'Approved'}">
                    <button class="button complete" name="status" value="Completed" type="submit" formnovalidate
                            onclick="return confirm('Confirm registration is completed and RC and documents are ready for collection?');">Mark completed</button>
                </c:if>
            </div>
        </form>
        </c:otherwise>
        </c:choose>
    </section>
</main>
</body>
</html>
