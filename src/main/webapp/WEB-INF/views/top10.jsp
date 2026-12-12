<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Top 10 movies | ReelDesk</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/views/partials/nav.jspf" %>
<main class="container page-shell">
    <section class="section-heading section-heading-top">
        <div>
            <p class="eyebrow">THE HIGHEST-RATED IN YOUR LIBRARY</p>
            <h1>Top 10 movies</h1>
        </div>
        <span class="top10-total"><c:out value="${totalMovies}"/> total movies</span>
    </section>
    <p class="form-intro">Ranked by IMDb rating, highest first.</p>
    <%@ include file="/WEB-INF/views/partials/movie-grid.jspf" %>
</main>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
