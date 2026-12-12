document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".delete-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            if (!window.confirm("Delete this movie from your collection? This action cannot be undone.")) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll(".movie-form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            const name = form.querySelector('[name="name"]');
            const rating = form.querySelector('[name="rating"]');
            const releaseYear = form.querySelector('[name="releaseYear"]');
            const description = form.querySelector('[name="description"]');
            if (!name.value.trim()) {
                event.preventDefault();
                name.focus();
            } else if (rating && (Number(rating.value) < 0 || Number(rating.value) > 10)) {
                event.preventDefault();
                rating.focus();
            } else if (releaseYear && (Number(releaseYear.value) < 1888 || Number(releaseYear.value) > new Date().getFullYear() + 5)) {
                event.preventDefault();
                releaseYear.focus();
            } else if (description.value.length > 1000) {
                event.preventDefault();
                description.focus();
            }
        });
    });
});
