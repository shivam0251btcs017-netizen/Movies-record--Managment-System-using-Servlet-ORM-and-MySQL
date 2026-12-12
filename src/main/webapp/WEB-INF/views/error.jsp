<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Something went wrong | ReelDesk</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/views/partials/nav.jspf" %>
<main class="container page-shell form-shell">
    <p class="eyebrow">A MOMENTARY INTERRUPTION</p>
    <h1>We couldn't complete that.</h1>
    <p class="form-intro"><c:out value="${errorMessage}"/></p>
    <a class="btn btn-accent" href="${pageContext.request.contextPath}/movies">Back to movies</a>
</main>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
