<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>All movies | ReelDesk</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/views/partials/nav.jspf" %>
<main class="container page-shell">
    <c:if test="${not empty sessionScope.flashMessage}">
        <div class="alert alert-success alert-dismissible fade show" role="status">
            <c:out value="${sessionScope.flashMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
        <c:remove var="flashMessage" scope="session"/>
    </c:if>
    <section class="section-heading section-heading-top">
        <div>
            <p class="eyebrow">YOUR LIBRARY · <c:out value="${totalMovies}"/> MOVIES</p>
            <h1>Movie collection</h1>
        </div>
        <a class="btn btn-accent" href="${pageContext.request.contextPath}/movies?action=new">＋ Add a movie</a>
    </section>
    <form class="search-form search-form-wide" action="${pageContext.request.contextPath}/movies" method="get">
        <input type="hidden" name="action" value="list">
        <label class="visually-hidden" for="movie-search">Search movies by name</label>
        <input id="movie-search" class="form-control search-input" type="search" name="q"
               value="<c:out value='${query}'/>" placeholder="Search by movie name">
        <button class="btn btn-search" type="submit">Search</button>
    </form>
    <%@ include file="/WEB-INF/views/partials/movie-grid.jspf" %>
</main>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
