<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ReelDesk | Movie dashboard</title>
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
    <section class="hero-panel">
        <div>
            <p class="eyebrow">YOUR PRIVATE SCREENING ROOM</p>
            <h1>Every story,<br><span>in one collection.</span></h1>
            <p class="hero-copy">Keep your movie library organized, searchable, and always ready for the next watch.</p>
            <a class="btn btn-accent" href="${pageContext.request.contextPath}/movies?action=new">＋ Add a movie</a>
        </div>
        <div class="hero-mark" aria-hidden="true">RD<span>01</span></div>
    </section>

    <section class="stats-row" aria-label="Collection statistics">
        <article class="stat-card">
            <span class="stat-label">IN YOUR LIBRARY</span>
            <strong><c:out value="${totalMovies}"/></strong>
            <span class="stat-caption">movies tracked</span>
        </article>
        <article class="stat-card stat-card-muted">
            <span class="stat-label">RECENTLY ADDED</span>
            <strong><c:out value="${recentMovies.size()}"/></strong>
            <span class="stat-caption">latest entries</span>
        </article>
    </section>

    <section class="section-heading">
        <div>
            <p class="eyebrow">THE COLLECTION</p>
            <h2>All movies</h2>
        </div>
        <form class="search-form" action="${pageContext.request.contextPath}/movies" method="get">
            <input type="hidden" name="action" value="list">
            <label class="visually-hidden" for="movie-search">Search movies by name</label>
            <input id="movie-search" class="form-control search-input" type="search" name="q"
                   value="<c:out value='${query}'/>" placeholder="Search your library">
            <button class="btn btn-search" type="submit">Search</button>
        </form>
    </section>
    <%@ include file="/WEB-INF/views/partials/movie-grid.jspf" %>
</main>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
