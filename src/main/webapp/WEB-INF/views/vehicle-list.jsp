<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Vehicles | Vehicle Management</title>
    <link rel="stylesheet" href="<c:url value='/css/style.css'/>">
</head>
<body>
    <%@ include file="header.jspf" %>
    <main class="container">
        <div class="page-heading">
            <div>
                <h1><c:choose>
                    <c:when test="${sessionScope.currentUser.admin}">Admin dashboard</c:when>
                    <c:otherwise>User dashboard</c:otherwise>
                </c:choose></h1>
                <p>Welcome, <c:out value="${sessionScope.currentUser.name}"/>. <c:choose>
                    <c:when test="${sessionScope.currentUser.admin}">Review submitted vehicles and assign registration appointments (IST).</c:when>
                    <c:otherwise>Submit vehicles and track your own registration appointment (IST).</c:otherwise>
                </c:choose></p>
            </div>
        </div>

        <section class="stats-grid" aria-label="Vehicle summary">
            <article class="stat">
                <span>Total vehicles</span>
                <strong><c:out value="${total}"/></strong>
            </article>
            <article class="stat">
                <span>Pending</span>
                <strong><c:out value="${pending}"/></strong>
            </article>
            <article class="stat">
                <span>Approved</span>
                <strong><c:out value="${approved}"/></strong>
            </article>
            <article class="stat">
                <span>Completed</span>
                <strong><c:out value="${completed}"/></strong>
            </article>
            <article class="stat">
                <span>Rejected</span>
                <strong><c:out value="${rejected}"/></strong>
            </article>
        </section>

        <c:if test="${not empty success}">
            <div class="alert success" role="status"><c:out value="${success}"/></div>
        </c:if>

        <section class="panel">
            <div class="panel-heading">
                <div>
                    <h2>Registration requests</h2>
                    <p><c:out value="${shown}"/> of <c:out value="${total}"/> vehicles</p>
                </div>
            </div>
            <form class="toolbar" action="<c:url value='/vehicles/list'/>" method="get">
                <div class="field search-field">
                    <label for="search">Search vehicles</label>
                    <input type="search" id="search" name="search" placeholder="Number, brand or model"
                           value="<c:out value='${search}'/>">
                </div>
                <div class="field type-field">
                    <label for="type">Vehicle type</label>
                    <select id="type" name="type">
                        <option value="">All types</option>
                        <c:forEach var="typeOption" items="${types}">
                            <option value="<c:out value='${typeOption}'/>"
                                    <c:if test="${selectedType eq typeOption}">selected</c:if>>
                                <c:out value="${typeOption}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="field type-field">
                    <label for="status">Status</label>
                    <select id="status" name="status">
                        <option value="">All statuses</option>
                        <option <c:if test="${selectedStatus eq 'Pending'}">selected</c:if>>Pending</option>
                        <option <c:if test="${selectedStatus eq 'Approved'}">selected</c:if>>Approved</option>
                        <option <c:if test="${selectedStatus eq 'Rejected'}">selected</c:if>>Rejected</option>
                        <option <c:if test="${selectedStatus eq 'Completed'}">selected</c:if>>Completed</option>
                    </select>
                </div>
                <button class="button primary" type="submit">Search</button>
                <a class="button secondary" href="<c:url value='/vehicles/list'/>">Reset</a>
            </form>

            <c:choose>
                <c:when test="${empty vehicles}">
                    <div class="empty-state">
                        <h3><c:choose><c:when test="${total eq 0}">No vehicles yet</c:when><c:otherwise>No matching vehicles</c:otherwise></c:choose></h3>
                        <c:choose>
                            <c:when test="${total eq 0}">
                                <c:choose>
                                    <c:when test="${sessionScope.currentUser.admin}">
                                        <p>New requests will appear here when users submit vehicles.</p>
                                    </c:when>
                                    <c:otherwise><p>Submit your first vehicle registration request.</p>
                                        <a class="button primary" href="<c:url value='/vehicles/new'/>">Submit vehicle</a>
                                    </c:otherwise>
                                </c:choose>
                            </c:when>
                            <c:otherwise>
                                <p>Try a different keyword or clear the filter.</p>
                                <a class="button secondary" href="<c:url value='/vehicles/list'/>">Clear filters</a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-scroll">
                        <table>
                            <thead>
                                <tr>
                                    <th scope="col">Vehicle number</th>
                                    <th scope="col">Brand</th>
                                    <th scope="col">Model</th>
                                    <th scope="col">Type</th>
                                    <c:if test="${sessionScope.currentUser.admin}"><th scope="col">Submitted by</th></c:if>
                                    <th scope="col">Status</th>
                                    <th scope="col">Registration date</th>
                                    <th scope="col">Time (IST)</th>
                                    <c:choose>
                                        <c:when test="${sessionScope.currentUser.admin}"><th scope="col">Actions</th></c:when>
                                        <c:otherwise><th scope="col">Next step</th></c:otherwise>
                                    </c:choose>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="vehicle" items="${vehicles}">
                                    <c:url var="editUrl" value="/vehicles/edit">
                                        <c:param name="id" value="${vehicle.id}"/>
                                    </c:url>
                                    <c:url var="reviewUrl" value="/vehicles/review">
                                        <c:param name="id" value="${vehicle.id}"/>
                                    </c:url>
                                    <tr>
                                        <td><span class="plate"><c:out value="${vehicle.vehicleNumber}"/></span></td>
                                        <td><c:out value="${vehicle.brand}"/></td>
                                        <td><c:out value="${vehicle.model}"/></td>
                                        <td><span class="type-label"><c:out value="${vehicle.type}"/></span></td>
                                        <c:if test="${sessionScope.currentUser.admin}"><td><c:out value="${vehicle.ownerName}" default="Legacy / unassigned"/><c:if test="${not empty vehicle.userId}"> (#<c:out value="${vehicle.userId}"/>)</c:if></td></c:if>
                                        <td><span class="status status-${vehicle.status}"><c:out value="${vehicle.status}"/></span></td>
                                        <td class="date"><c:out value="${vehicle.registrationDate}" default="—"/></td>
                                        <td class="date"><c:out value="${vehicle.registrationTimeDisplay}" default="—"/></td>
                                        <c:if test="${sessionScope.currentUser.admin}">
                                        <td>
                                            <div class="actions">
                                                <a class="button small primary" href="<c:out value='${reviewUrl}'/>"><c:choose><c:when test="${vehicle.status eq 'Completed'}">View</c:when><c:otherwise>Review / Schedule</c:otherwise></c:choose></a>
                                                <a class="button small secondary" href="<c:out value='${editUrl}'/>">Edit</a>
                                                <form method="post" action="<c:url value='/vehicles/delete'/>"
                                                      onsubmit="return confirm('Delete this vehicle record? This cannot be undone.');">
                                                    <input type="hidden" name="id" value="<c:out value='${vehicle.id}'/>">
                                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                                                    <button class="button small danger" type="submit">Delete</button>
                                                </form>
                                            </div>
                                        </td>
                                        </c:if>
                                        <c:if test="${not sessionScope.currentUser.admin}">
                                            <td class="next-step">
                                                <c:choose>
                                                    <c:when test="${vehicle.status eq 'Completed'}"><strong class="collection-note">Collect your RC and documents.</strong></c:when>
                                                    <c:when test="${vehicle.status eq 'Rejected'}"><span class="rejected-note">Registration rejected.</span></c:when>
                                                    <c:when test="${vehicle.status eq 'Approved'}">Attend your scheduled appointment.</c:when>
                                                    <c:otherwise>Awaiting admin approval.</c:otherwise>
                                                </c:choose>
                                            </td>
                                        </c:if>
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
