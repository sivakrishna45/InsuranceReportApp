<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Report Application</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"/>
</head>
<body>
<div class="container mt-4">
    <h3>Report Application</h3>

    <!-- Post to /search; modelAttribute must match the controller -->
    <form:form action="${pageContext.request.contextPath}/search" method="POST" modelAttribute="search">
        <div class="row g-3">

            <div class="col-md-3">
                <label class="form-label">Plan Name</label>
                <form:select path="planName" cssClass="form-select">
                    <form:option value="">-Select-</form:option>
                    <form:options items="${planNames}"/>
                </form:select>
            </div>

            <div class="col-md-3">
                <label class="form-label">Plan Status</label>
                <form:select path="planStatus" cssClass="form-select">
                    <form:option value="">-Select-</form:option>
                    <form:options items="${planStatuses}"/>
                </form:select>
            </div>

            <div class="col-md-3">
                <label class="form-label">Gender</label>
                <form:select path="gender" cssClass="form-select">
                    <form:option value="">-Select-</form:option>
                    <form:options items="${genders}"/>
                </form:select>
            </div>

            <div class="col-md-3">
                <label class="form-label">Start Date</label>
                <form:input path="planStartDate" type="date" cssClass="form-control"/>
            </div>

            <div class="col-md-3">
                <label class="form-label">End Date</label>
                <form:input path="planEndDate" type="date" cssClass="form-control"/>
            </div>

            <div class="col-12">
                <button class="btn btn-primary">Search</button>
            </div>
        </div>
    </form:form>

    <hr/>

    <!-- Results table -->
    <c:if test="${not empty results}">
        <div class="table-responsive">
            <table class="table table-striped table-sm">
                <thead>
                <tr>
                    <th>ID</th><th>Name</th><th>Gender</th><th>Email</th>
                    <th>Plan</th><th>Status</th><th>Start</th><th>End</th><th>Benefit</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${results}" var="r">
                    <tr>
                        <td>${r.citizenId}</td>
                        <td>${r.citizenName}</td>
                        <td>${r.gender}</td>
                        <td>${r.emailId}</td>
                        <td>${r.planName}</td>
                        <td>${r.planStatus}</td>
                        <td>${r.planStartDate}</td>
                        <td>${r.planEndDate}</td>
                        <td>${r.benefitAmount}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </c:if>

    <!-- Export links keep current filters -->
    <div class="mt-2">
        <c:url var="excelUrl" value="/excel">
            <c:param name="planName" value="${search.planName}" />
            <c:param name="planStatus" value="${search.planStatus}" />
            <c:param name="gender" value="${search.gender}" />
            <c:param name="startDate" value="${search.planStartDate}" />
            <c:param name="endDate" value="${search.planEndDate}" />
        </c:url>

        <c:url var="pdfUrl" value="/pdf">
            <c:param name="planName" value="${search.planName}" />
            <c:param name="planStatus" value="${search.planStatus}" />
            <c:param name="gender" value="${search.gender}" />
            <c:param name="startDate" value="${search.planStartDate}" />
            <c:param name="endDate" value="${search.planEndDate}" />
        </c:url>

        Export:
        <a href="${excelUrl}">Excel</a> ·
        <a href="${pdfUrl}">PDF</a>
    </div>
</div>
</body>
</html>
