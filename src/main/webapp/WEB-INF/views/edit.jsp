<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Edit movie | ReelDesk</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/views/partials/nav.jspf" %>
<main class="container page-shell form-shell">
    <p class="eyebrow">UPDATE YOUR COLLECTION</p>
    <h1>Edit movie</h1>
    <p class="form-intro">Movie ID <span class="id-pill"><c:out value="${movie.id}"/></span></p>
    <c:if test="${not empty validationError}">
        <div class="alert alert-danger" role="alert"><c:out value="${validationError}"/></div>
    </c:if>
    <form action="${pageContext.request.contextPath}/movies" method="post" class="movie-form">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="<c:out value='${movie.id}'/>">
        <div class="form-grid">
        <div class="mb-4">
            <label for="name" class="form-label">Movie name <span class="required-mark">*</span></label>
            <input id="name" name="name" class="form-control form-control-dark" maxlength="150"
                   value="<c:out value='${movie.name}'/>" required autofocus>
        </div>
        <div class="mb-4">
            <label for="genre" class="form-label">Genre <span class="required-mark">*</span></label>
            <input id="genre" name="genre" class="form-control form-control-dark" maxlength="80"
                   value="<c:out value='${movie.genre}'/>" required>
        </div>
        <div class="mb-4">
            <label for="rating" class="form-label">IMDb rating <span class="required-mark">*</span></label>
            <input id="rating" name="rating" type="number" min="0" max="10" step="0.1"
                   class="form-control form-control-dark" value="<c:out value='${movie.rating}'/>" required>
        </div>
        <div class="mb-4">
            <label for="director" class="form-label">Director <span class="required-mark">*</span></label>
            <input id="director" name="director" class="form-control form-control-dark" maxlength="200"
                   value="<c:out value='${movie.director}'/>" required>
        </div>
        <div class="mb-4">
            <label for="releaseYear" class="form-label">Release year <span class="required-mark">*</span></label>
            <input id="releaseYear" name="releaseYear" type="number" min="1888"
                   class="form-control form-control-dark" value="<c:out value='${movie.releaseYear}'/>" required>
        </div>
        <div class="mb-4">
            <label for="description" class="form-label">Description <span class="optional-mark">OPTIONAL</span></label>
            <textarea id="description" name="description" class="form-control form-control-dark" rows="5"
                      maxlength="1000"><c:out value="${movie.description}"/></textarea>
        </div>
        </div>
        <div class="form-actions">
            <button class="btn btn-accent" type="submit">Save changes</button>
            <a class="btn btn-quiet" href="${pageContext.request.contextPath}/movies">Cancel</a>
        </div>
    </form>
</main>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>
