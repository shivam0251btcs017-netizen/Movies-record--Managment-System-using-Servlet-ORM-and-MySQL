package com.example;

import com.example.movie.persistence.DatabaseSettings;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    private static final MovieRecord[] SAMPLE_MOVIES = {
            new MovieRecord(1, "Inception", "Sci-Fi", new BigDecimal("8.8"), "Christopher Nolan", 2010),
            new MovieRecord(2, "Interstellar", "Sci-Fi", new BigDecimal("8.7"), "Christopher Nolan", 2014),
            new MovieRecord(3, "The Dark Knight", "Action", new BigDecimal("9.0"), "Christopher Nolan", 2008),
            new MovieRecord(4, "Avatar", "Fantasy", new BigDecimal("7.9"), "James Cameron", 2009),
            new MovieRecord(5, "Titanic", "Romance", new BigDecimal("7.9"), "James Cameron", 1997),
            new MovieRecord(6, "Avengers Endgame", "Action", new BigDecimal("8.4"), "Anthony Russo and Joe Russo", 2019),
            new MovieRecord(7, "Iron Man", "Action", new BigDecimal("7.9"), "Jon Favreau", 2008),
            new MovieRecord(8, "Joker", "Drama", new BigDecimal("8.4"), "Todd Phillips", 2019),
            new MovieRecord(9, "Dangal", "Drama", new BigDecimal("8.3"), "Nitesh Tiwari", 2016),
            new MovieRecord(10, "3 Idiots", "Comedy", new BigDecimal("8.4"), "Rajkumar Hirani", 2009),
            new MovieRecord(11, "PK", "Comedy", new BigDecimal("8.1"), "Rajkumar Hirani", 2014),
            new MovieRecord(12, "Drishyam", "Thriller", new BigDecimal("8.2"), "Nishikant Kamat", 2015),
            new MovieRecord(13, "KGF", "Action", new BigDecimal("8.2"), "Prashanth Neel", 2018),
            new MovieRecord(14, "RRR", "Action", new BigDecimal("7.8"), "S. S. Rajamouli", 2022),
            new MovieRecord(15, "Baahubali", "Fantasy", new BigDecimal("8.0"), "S. S. Rajamouli", 2015),
            new MovieRecord(16, "Shershaah", "Biography", new BigDecimal("8.3"), "Vishnuvardhan", 2021),
            new MovieRecord(17, "Chhichhore", "Comedy", new BigDecimal("8.3"), "Nitesh Tiwari", 2019),
            new MovieRecord(18, "War", "Action", new BigDecimal("6.5"), "Siddharth Anand", 2019),
            new MovieRecord(19, "Pathaan", "Action", new BigDecimal("5.8"), "Siddharth Anand", 2023),
            new MovieRecord(20, "12th Fail", "Drama", new BigDecimal("8.7"), "Vidhu Vinod Chopra", 2023)
    };

    private Main() {
    }

    public static void main(String[] args) {
        try (Connection connection = DatabaseSettings.openConnection();
             Scanner scanner = new Scanner(System.in)) {
            System.out.println("Connected to MySQL database movie_list.");
            runMenu(connection, scanner);
        } catch (IllegalStateException | SQLException exception) {
            throw new IllegalStateException("Movie Hub could not connect to MySQL.", exception);
        }
    }

    private static void runMenu(Connection connection, Scanner scanner) {
        int choice;
        do {
            printMenu();
            choice = readInt(scanner, "Choose an option (1-9): ", 1, 9);
            try {
                switch (choice) {
                    case 1 -> createMovieTable(connection);
                    case 2 -> insertSampleMovies(connection);
                    case 3 -> addMovie(connection, scanner);
                    case 4 -> displayAllMovies(connection);
                    case 5 -> searchMovie(connection, scanner);
                    case 6 -> updateMovie(connection, scanner);
                    case 7 -> deleteMovie(connection, scanner);
                    case 8 -> displayTopTen(connection);
                    case 9 -> System.out.println("Goodbye from Movie Hub.");
                    default -> throw new IllegalStateException("Unexpected menu choice: " + choice);
                }
            } catch (SQLException exception) {
                System.err.println("Movie operation failed: " + exception.getMessage());
            }
            System.out.println();
        } while (choice != 9);
    }

    private static void printMenu() {
        System.out.println("==================================");
        System.out.println("             MOVIE HUB            ");
        System.out.println("==================================");
        System.out.println("1. Create movie table");
        System.out.println("2. Insert sample movie records");
        System.out.println("3. Add a movie");
        System.out.println("4. Display all movies");
        System.out.println("5. Search for a movie by ID");
        System.out.println("6. Update a movie");
        System.out.println("7. Delete a movie by ID");
        System.out.println("8. Display Top 10 by IMDb rating");
        System.out.println("9. Exit");
    }

    private static void createMovieTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS movies (" +
                "id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                "movie_name VARCHAR(150) NOT NULL, " +
                "genre VARCHAR(80) NOT NULL, " +
                "rating DECIMAL(3,1) NOT NULL, " +
                "director VARCHAR(200) NOT NULL, " +
                "release_year INT NOT NULL, " +
                "description VARCHAR(1000) NULL)";
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(sql);
        }
        System.out.println("The movies table is ready in movie_list.");
    }

    private static void insertSampleMovies(Connection connection) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM movies")) {
            result.next();
            if (result.getLong(1) != 0) {
                System.out.println("Sample records were not inserted because movies already contains data.");
                return;
            }
        }

        String sql = "INSERT INTO movies (id, movie_name, genre, rating, director, release_year) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        boolean originalAutoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);
        try (PreparedStatement insert = connection.prepareStatement(sql)) {
            for (MovieRecord movie : SAMPLE_MOVIES) {
                insert.setLong(1, movie.id());
                insert.setString(2, movie.name());
                insert.setString(3, movie.genre());
                insert.setBigDecimal(4, movie.rating());
                insert.setString(5, movie.director());
                insert.setInt(6, movie.releaseYear());
                insert.addBatch();
            }
            insert.executeBatch();
            connection.commit();
            System.out.println("Inserted " + SAMPLE_MOVIES.length + " sample movies.");
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }

    private static void addMovie(Connection connection, Scanner scanner) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        MovieRecord movie = readMovieDetails(scanner);
        String sql = "INSERT INTO movies (movie_name, genre, rating, director, release_year) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement insert = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindMovie(insert, movie, 1);
            insert.executeUpdate();
            try (ResultSet keys = insert.getGeneratedKeys()) {
                if (keys.next()) {
                    System.out.println("Movie added successfully. ID: " + keys.getLong(1));
                } else {
                    System.out.println("Movie added successfully.");
                }
            }
        }
    }

    private static void displayAllMovies(Connection connection) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT id, movie_name, genre, rating, director, release_year FROM movies ORDER BY id")) {
            printMovies(result);
        }
    }

    private static void searchMovie(Connection connection, Scanner scanner) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        long id = readLong(scanner, "Enter movie ID: ");
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT id, movie_name, genre, rating, director, release_year FROM movies WHERE id = ?")) {
            query.setLong(1, id);
            try (ResultSet result = query.executeQuery()) {
                if (result.next()) {
                    printMovie(result);
                } else {
                    System.out.println("No movie found with ID " + id + ".");
                }
            }
        }
    }

    private static void updateMovie(Connection connection, Scanner scanner) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        long id = readLong(scanner, "Enter movie ID to update: ");
        if (!movieExists(connection, id)) {
            System.out.println("No movie found with ID " + id + ".");
            return;
        }

        MovieRecord movie = readMovieDetails(scanner);
        String sql = "UPDATE movies SET movie_name = ?, genre = ?, rating = ?, director = ?, " +
                "release_year = ? WHERE id = ?";
        try (PreparedStatement update = connection.prepareStatement(sql)) {
            bindMovie(update, movie, 1);
            update.setLong(6, id);
            int rows = update.executeUpdate();
            System.out.println(rows == 1 ? "Movie updated successfully." : "No movie was updated.");
        }
    }

    private static void deleteMovie(Connection connection, Scanner scanner) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        long id = readLong(scanner, "Enter movie ID to delete: ");
        System.out.print("Delete movie " + id + "? (y/n): ");
        String confirmation = scanner.nextLine().trim();
        if (!"y".equalsIgnoreCase(confirmation)) {
            System.out.println("Delete cancelled.");
            return;
        }
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM movies WHERE id = ?")) {
            delete.setLong(1, id);
            int rows = delete.executeUpdate();
            System.out.println(rows == 1 ? "Movie deleted successfully." : "No movie found with that ID.");
        }
    }

    private static void displayTopTen(Connection connection) throws SQLException {
        if (!requireMovieTable(connection)) {
            return;
        }
        String sql = "SELECT id, movie_name, genre, rating, director, release_year " +
                "FROM movies ORDER BY rating DESC, movie_name ASC, id ASC LIMIT 10";
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            printMovies(result);
        }
    }

    private static MovieRecord readMovieDetails(Scanner scanner) {
        String name = readRequiredText(scanner, "Movie name: ", 150);
        String genre = readRequiredText(scanner, "Genre: ", 80);
        BigDecimal rating = readRating(scanner);
        String director = readRequiredText(scanner, "Director: ", 200);
        int releaseYear = readInt(scanner, "Release year: ", 1888, 9999);
        return new MovieRecord(0, name, genre, rating, director, releaseYear);
    }

    private static void bindMovie(PreparedStatement statement, MovieRecord movie, int startIndex)
            throws SQLException {
        statement.setString(startIndex, movie.name());
        statement.setString(startIndex + 1, movie.genre());
        statement.setBigDecimal(startIndex + 2, movie.rating());
        statement.setString(startIndex + 3, movie.director());
        statement.setInt(startIndex + 4, movie.releaseYear());
    }

    private static void printMovies(ResultSet result) throws SQLException {
        boolean found = false;
        while (result.next()) {
            found = true;
            printMovie(result);
        }
        if (!found) {
            System.out.println("No movies found.");
        }
    }

    private static void printMovie(ResultSet result) throws SQLException {
        System.out.printf(
                "ID: %d | %s | %s | IMDb %.1f | Director: %s | Year: %d%n",
                result.getLong("id"),
                result.getString("movie_name"),
                result.getString("genre"),
                result.getBigDecimal("rating"),
                result.getString("director"),
                result.getInt("release_year"));
    }

    private static boolean movieExists(Connection connection, long id) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement("SELECT 1 FROM movies WHERE id = ?")) {
            query.setLong(1, id);
            try (ResultSet result = query.executeQuery()) {
                return result.next();
            }
        }
    }

    private static boolean requireMovieTable(Connection connection) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        try (ResultSet tables = metadata.getTables(connection.getCatalog(), null, "movies", new String[]{"TABLE"})) {
            if (tables.next()) {
                return true;
            }
        }
        System.out.println("The movies table does not exist. Choose option 1 first.");
        return false;
    }

    private static String readRequiredText(Scanner scanner, String prompt, int maxLength) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty() && value.length() <= maxLength) {
                return value;
            }
            System.out.println("Enter a value between 1 and " + maxLength + " characters.");
        }
    }

    private static BigDecimal readRating(Scanner scanner) {
        while (true) {
            System.out.print("IMDb rating (0.0-10.0): ");
            String input = scanner.nextLine().trim();
            try {
                BigDecimal rating = new BigDecimal(input);
                if (rating.compareTo(BigDecimal.ZERO) >= 0
                        && rating.compareTo(BigDecimal.TEN) <= 0
                        && rating.stripTrailingZeros().scale() <= 1) {
                    return rating.setScale(1);
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a rating from 0.0 to 10.0 with at most one decimal place.");
        }
    }

    private static long readLong(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                long value = Long.parseLong(scanner.nextLine().trim());
                if (value > 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a positive numeric ID.");
        }
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    private record MovieRecord(long id, String name, String genre, BigDecimal rating,
                               String director, int releaseYear) {
    }
}
