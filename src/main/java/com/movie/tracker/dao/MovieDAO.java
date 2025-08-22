package com.movie.tracker.dao;

import java.sql.SQLException;
import java.util.List;

import com.movie.tracker.model.Movie;

public interface MovieDAO {
    void addMovie(Movie movie) throws SQLException;
    Movie getMovieById(int id) throws SQLException;
    List<Movie> getAllMovies() throws SQLException;
    void updateMovie(Movie movie) throws SQLException;
    void deleteMovie(int id) throws SQLException;
    List<Movie> getWantToWatchMovies() throws SQLException;
    List<Movie> getWatchedMovies() throws SQLException;
    boolean existsByTitle(String title);
}
