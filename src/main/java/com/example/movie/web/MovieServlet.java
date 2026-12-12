package com.example.movie.web;

import com.example.movie.Movie;
import com.example.movie.dao.MovieDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Year;

@WebServlet("/movies")
public class MovieServlet extends HttpServlet {
    private static final String VIEWS = "/WEB-INF/views/";
    private final MovieDAO movieDAO = new MovieDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("new".equals(action)) {
                request.getRequestDispatcher(VIEWS + "add.jsp").forward(request, response);
            } else if ("edit".equals(action)) {
                showEditForm(request, response);
            } else if ("list".equals(action)) {
                showMovies(request, response, false);
            } else if ("top10".equals(action)) {
                showTopRated(request, response);
            } else {
                showMovies(request, response, true);
            }
        } catch (RuntimeException exception) {
            log("Unable to load movie data.", exception);
            showFailure(request, response, "The movie data could not be loaded.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("create".equals(action)) {
                saveNewMovie(request, response);
            } else if ("update".equals(action)) {
                updateMovie(request, response);
            } else if ("delete".equals(action)) {
                deleteMovie(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown movie action.");
            }
        } catch (RuntimeException exception) {
            log("Unable to save movie data.", exception);
            showFailure(request, response, "The movie could not be saved. Please try again.");
        }
    }

    private void showMovies(HttpServletRequest request, HttpServletResponse response, boolean dashboard)
            throws ServletException, IOException {
        String query = request.getParameter("q");
        request.setAttribute("movies", movieDAO.findAll(query));
        request.setAttribute("query", query == null ? "" : query.trim());
        request.setAttribute("totalMovies", movieDAO.count());
        request.setAttribute("recentMovies", movieDAO.findRecent(5));
        request.setAttribute("dashboard", dashboard);
        request.getRequestDispatcher(VIEWS + (dashboard ? "home.jsp" : "movies.jsp"))
                .forward(request, response);
    }

    private void showTopRated(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("movies", movieDAO.findTopRated());
        request.setAttribute("totalMovies", movieDAO.count());
        request.setAttribute("query", "");
        request.getRequestDispatcher(VIEWS + "top10.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseId(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A valid movie ID is required.");
            return;
        }

        Movie movie = movieDAO.findById(id);
        if (movie == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Movie not found.");
            return;
        }

        request.setAttribute("movie", movie);
        request.getRequestDispatcher(VIEWS + "edit.jsp").forward(request, response);
    }

    private void saveNewMovie(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = trim(request.getParameter("name"));
        String genre = trim(request.getParameter("genre"));
        String ratingValue = trim(request.getParameter("rating"));
        String director = trim(request.getParameter("director"));
        String releaseYearValue = trim(request.getParameter("releaseYear"));
        String description = trim(request.getParameter("description"));
        BigDecimal rating = parseRating(ratingValue);
        Integer releaseYear = parseYear(releaseYearValue);
        if (!validate(request, name, genre, rating, director, releaseYear, description)) {
            request.setAttribute("movie", new MovieForm(null, name, genre, ratingValue,
                    director, releaseYearValue, description));
            request.getRequestDispatcher(VIEWS + "add.jsp").forward(request, response);
            return;
        }

        movieDAO.create(new Movie(name, genre, rating, director, releaseYear, description));
        redirectWithMessage(request, response, "Movie added successfully.");
    }

    private void updateMovie(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long id = parseId(request.getParameter("id"));
        String name = trim(request.getParameter("name"));
        String genre = trim(request.getParameter("genre"));
        String ratingValue = trim(request.getParameter("rating"));
        String director = trim(request.getParameter("director"));
        String releaseYearValue = trim(request.getParameter("releaseYear"));
        String description = trim(request.getParameter("description"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A valid movie ID is required.");
            return;
        }
        BigDecimal rating = parseRating(ratingValue);
        Integer releaseYear = parseYear(releaseYearValue);
        if (!validate(request, name, genre, rating, director, releaseYear, description)) {
            request.setAttribute("movie", new MovieForm(id, name, genre, ratingValue,
                    director, releaseYearValue, description));
            request.getRequestDispatcher(VIEWS + "edit.jsp").forward(request, response);
            return;
        }
        if (!movieDAO.update(id, name, genre, rating, director, releaseYear, description)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Movie not found.");
            return;
        }

        redirectWithMessage(request, response, "Movie updated successfully.");
    }

    private void deleteMovie(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Long id = parseId(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "A valid movie ID is required.");
            return;
        }
        if (!movieDAO.delete(id)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Movie not found.");
            return;
        }
        redirectWithMessage(request, response, "Movie deleted successfully.");
    }

    private boolean validate(HttpServletRequest request, String name, String genre, BigDecimal rating,
                             String director, Integer releaseYear, String description) {
        if (name.isBlank()) {
            request.setAttribute("validationError", "Movie name is required.");
            return false;
        }
        if (name.length() > 150) {
            request.setAttribute("validationError", "Movie name must be 150 characters or fewer.");
            return false;
        }
        if (genre.isBlank() || genre.length() > 80) {
            request.setAttribute("validationError", "Enter a genre with at most 80 characters.");
            return false;
        }
        if (rating == null || rating.compareTo(BigDecimal.ZERO) < 0
                || rating.compareTo(BigDecimal.TEN) > 0
                || rating.stripTrailingZeros().scale() > 1) {
            request.setAttribute("validationError", "IMDb rating must be from 0 to 10 with at most one decimal place.");
            return false;
        }
        if (director.isBlank() || director.length() > 200) {
            request.setAttribute("validationError", "Enter a director with at most 200 characters.");
            return false;
        }
        if (releaseYear == null || releaseYear < 1888 || releaseYear > Year.now().getValue() + 5) {
            request.setAttribute("validationError", "Enter a valid release year.");
            return false;
        }
        if (description.length() > 1000) {
            request.setAttribute("validationError", "Description must be 1000 characters or fewer.");
            return false;
        }
        return true;
    }

    private BigDecimal parseRating(String value) {
        if (value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Integer parseYear(String value) {
        if (value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void showFailure(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher(VIEWS + "error.jsp").forward(request, response);
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response, String message)
            throws IOException {
        request.getSession().setAttribute("flashMessage", message);
        response.sendRedirect(request.getContextPath() + "/movies");
    }

    private Long parseId(String value) {
        if (value == null) {
            return null;
        }
        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static final class MovieForm {
        private final Long id;
        private final String name;
        private final String genre;
        private final String rating;
        private final String director;
        private final String releaseYear;
        private final String description;

        public MovieForm(Long id, String name, String genre, String rating,
                         String director, String releaseYear, String description) {
            this.id = id;
            this.name = name;
            this.genre = genre;
            this.rating = rating;
            this.director = director;
            this.releaseYear = releaseYear;
            this.description = description;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getGenre() {
            return genre;
        }

        public String getRating() {
            return rating;
        }

        public String getDirector() {
            return director;
        }

        public String getReleaseYear() {
            return releaseYear;
        }

        public String getDescription() {
            return description;
        }
    }
}
