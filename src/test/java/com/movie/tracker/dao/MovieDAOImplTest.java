package com.movie.tracker.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.AfterAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.movie.tracker.model.Movie;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

public class MovieDAOImplTest {
    private static EmbeddedPostgres pg;
    private static DataSource dataSource;
    private MovieDAO movieDAO;

    @BeforeAll
    static void setupDatabase() throws Exception {
        // Start embedded PostgreSQL server
        pg = EmbeddedPostgres.start();
        
        // Create HikariCP data source
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(pg.getJdbcUrl("postgres", "postgres"));
        config.setUsername("postgres");
        config.setPassword("postgres");
        dataSource = new HikariDataSource(config);

        // Create tables
        try (Connection conn = dataSource.getConnection()) {
            conn.createStatement().execute("""
                CREATE TABLE movies (
                    id SERIAL PRIMARY KEY,
                    title VARCHAR(255) NOT NULL,
                    language VARCHAR(50) NOT NULL,
                    genre VARCHAR(50) NOT NULL,
                    release_year INTEGER NOT NULL,
                    date_watched DATE,
                    rating INTEGER,
                    want_to_watch BOOLEAN NOT NULL DEFAULT true
                )
            """);
        }
    }

    @BeforeEach
    void setup() throws SQLException {
        movieDAO = new MovieDAOImpl(dataSource);
        // Clear the table before each test
        try (Connection conn = dataSource.getConnection()) {
            conn.createStatement().execute("DELETE FROM movies");
        }
    }

    @AfterAll
    static void tearDown() throws Exception {
        if (dataSource instanceof HikariDataSource) {
            ((HikariDataSource) dataSource).close();
        }
        if (pg != null) {
            pg.close();
        }
    }

    @Test
    void testAddAndGetMovie() throws SQLException {
        // Create a test movie
        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movie.setLanguage("English");
        movie.setGenre("Action");
        movie.setReleaseYear(2024);
        movie.setWantToWatch(true);

        // Add the movie
        movieDAO.addMovie(movie);

        // Get all movies and verify
        List<Movie> movies = movieDAO.getAllMovies();
        assertEquals(1, movies.size());
        Movie retrievedMovie = movies.get(0);
        assertEquals("Test Movie", retrievedMovie.getTitle());
        assertEquals("English", retrievedMovie.getLanguage());
        assertEquals("Action", retrievedMovie.getGenre());
        assertEquals(2024, retrievedMovie.getReleaseYear());
        assertTrue(retrievedMovie.isWantToWatch());
    }

    @Test
    void testUpdateMovie() throws SQLException {
        // Add a movie first
        Movie movie = new Movie();
        movie.setTitle("Original Title");
        movie.setLanguage("English");
        movie.setGenre("Action");
        movie.setReleaseYear(2024);
        movie.setWantToWatch(true);
        movieDAO.addMovie(movie);

        // Get the movie to get its ID
        List<Movie> movies = movieDAO.getAllMovies();
        Movie savedMovie = movies.get(0);

        // Update the movie
        savedMovie.setTitle("Updated Title");
        savedMovie.setDateWatched(LocalDate.now());
        savedMovie.setRating(8);
        savedMovie.setWantToWatch(false);
        movieDAO.updateMovie(savedMovie);

        // Verify the update
        Movie updatedMovie = movieDAO.getMovieById(savedMovie.getId());
        assertEquals("Updated Title", updatedMovie.getTitle());
        assertEquals(LocalDate.now(), updatedMovie.getDateWatched());
        assertEquals(Integer.valueOf(8), updatedMovie.getRating());
        assertFalse(updatedMovie.isWantToWatch());
    }

    @Test
    void testDeleteMovie() throws SQLException {
        // Add a movie
        Movie movie = new Movie();
        movie.setTitle("To Be Deleted");
        movie.setLanguage("English");
        movie.setGenre("Action");
        movie.setReleaseYear(2024);
        movieDAO.addMovie(movie);

        // Verify it was added
        List<Movie> moviesBeforeDelete = movieDAO.getAllMovies();
        assertEquals(1, moviesBeforeDelete.size());

        // Delete the movie
        Movie savedMovie = moviesBeforeDelete.get(0);
        movieDAO.deleteMovie(savedMovie.getId());

        // Verify it was deleted
        List<Movie> moviesAfterDelete = movieDAO.getAllMovies();
        assertEquals(0, moviesAfterDelete.size());
    }

    @Test
    void testExistsByTitle() throws SQLException {
        // Add a movie
        Movie movie = new Movie();
        movie.setTitle("Existing Movie");
        movie.setLanguage("English");
        movie.setGenre("Action");
        movie.setReleaseYear(2024);
        movieDAO.addMovie(movie);

        // Test with existing title
        assertTrue(movieDAO.existsByTitle("Existing Movie"));
        // Test with non-existing title
        assertFalse(movieDAO.existsByTitle("Non-existing Movie"));
        // Test case insensitivity
        assertTrue(movieDAO.existsByTitle("EXISTING MOVIE"));
        assertTrue(movieDAO.existsByTitle("existing movie"));
    }

    @Test
    void testGetWantToWatchMovies() throws SQLException {
        // Add a want-to-watch movie
        Movie wantToWatchMovie = new Movie();
        wantToWatchMovie.setTitle("Future Watch");
        wantToWatchMovie.setLanguage("English");
        wantToWatchMovie.setGenre("Action");
        wantToWatchMovie.setReleaseYear(2024);
        wantToWatchMovie.setWantToWatch(true);
        movieDAO.addMovie(wantToWatchMovie);

        // Add a watched movie
        Movie watchedMovie = new Movie();
        watchedMovie.setTitle("Already Watched");
        watchedMovie.setLanguage("English");
        watchedMovie.setGenre("Comedy");
        watchedMovie.setReleaseYear(2023);
        watchedMovie.setWantToWatch(false);
        watchedMovie.setDateWatched(LocalDate.now());
        watchedMovie.setRating(8);
        movieDAO.addMovie(watchedMovie);

        // Test getWantToWatchMovies
        List<Movie> wantToWatch = movieDAO.getWantToWatchMovies();
        assertEquals(1, wantToWatch.size());
        assertEquals("Future Watch", wantToWatch.get(0).getTitle());
    }

    @Test
    void testGetWatchedMovies() throws SQLException {
        // Add a watched movie
        Movie watchedMovie = new Movie();
        watchedMovie.setTitle("Already Watched");
        watchedMovie.setLanguage("English");
        watchedMovie.setGenre("Comedy");
        watchedMovie.setReleaseYear(2023);
        watchedMovie.setWantToWatch(false);
        watchedMovie.setDateWatched(LocalDate.now());
        watchedMovie.setRating(8);
        movieDAO.addMovie(watchedMovie);

        // Add a want-to-watch movie
        Movie wantToWatchMovie = new Movie();
        wantToWatchMovie.setTitle("Future Watch");
        wantToWatchMovie.setLanguage("English");
        wantToWatchMovie.setGenre("Action");
        wantToWatchMovie.setReleaseYear(2024);
        wantToWatchMovie.setWantToWatch(true);
        movieDAO.addMovie(wantToWatchMovie);

        // Test getWatchedMovies
        List<Movie> watched = movieDAO.getWatchedMovies();
        assertEquals(1, watched.size());
        assertEquals("Already Watched", watched.get(0).getTitle());
        assertEquals(8, watched.get(0).getRating());
    }
}
