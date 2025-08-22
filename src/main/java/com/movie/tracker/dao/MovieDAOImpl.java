package com.movie.tracker.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import com.movie.tracker.model.Movie;

public class MovieDAOImpl implements MovieDAO {
    private final DataSource dataSource;

    public MovieDAOImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void addMovie(Movie movie) throws SQLException {
        String sql = "INSERT INTO movies (title, language, genre, release_year, date_watched, rating, want_to_watch) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getLanguage());
            stmt.setString(3, movie.getGenre());
            stmt.setInt(4, movie.getReleaseYear());

            if (movie.getDateWatched() != null)
                stmt.setDate(5, java.sql.Date.valueOf(movie.getDateWatched()));
            else
                stmt.setNull(5, Types.DATE);

            if (movie.getRating() != null)
                stmt.setInt(6, movie.getRating());
            else
                stmt.setNull(6, Types.INTEGER);

            stmt.setBoolean(7, movie.isWantToWatch());

            stmt.executeUpdate();
        }
    }

    @Override
    public Movie getMovieById(int id) throws SQLException {
        String sql = "SELECT * FROM movies WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return extractMovie(rs);
        }
        return null;
    }

    @Override
    public List<Movie> getAllMovies() throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(extractMovie(rs));
        }
        return list;
    }

    @Override
    public void updateMovie(Movie movie) throws SQLException {
        String sql = "UPDATE movies SET title=?, language=?, genre=?, release_year=?, date_watched=?, rating=?, want_to_watch=? WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, movie.getTitle());
            stmt.setString(2, movie.getLanguage());
            stmt.setString(3, movie.getGenre());
            stmt.setInt(4, movie.getReleaseYear());

            if (movie.getDateWatched() != null)
                stmt.setDate(5, java.sql.Date.valueOf(movie.getDateWatched()));
            else
                stmt.setNull(5, Types.DATE);

            if (movie.getRating() != null)
                stmt.setInt(6, movie.getRating());
            else
                stmt.setNull(6, Types.INTEGER);

            stmt.setBoolean(7, movie.isWantToWatch());
            stmt.setInt(8, movie.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void deleteMovie(int id) throws SQLException {
        String sql = "DELETE FROM movies WHERE id=?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Movie extractMovie(ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setId(rs.getInt("id"));
        movie.setTitle(rs.getString("title"));
        movie.setLanguage(rs.getString("language"));
        movie.setGenre(rs.getString("genre"));
        movie.setReleaseYear(rs.getInt("release_year"));
        
        Date dateWatched = rs.getDate("date_watched");
        if (dateWatched != null) {
            movie.setDateWatched(dateWatched.toLocalDate());
        }
        
        if (rs.getObject("rating") != null) {
            movie.setRating(rs.getInt("rating"));
        }
        
        movie.setWantToWatch(rs.getBoolean("want_to_watch"));
        return movie;
    }

    @Override
    public List<Movie> getWantToWatchMovies() throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE want_to_watch = true ORDER BY title";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(extractMovie(rs));
            }
        }
        return list;
    }

    @Override
    public List<Movie> getWatchedMovies() throws SQLException {
        List<Movie> list = new ArrayList<>();
        String sql = "SELECT * FROM movies WHERE date_watched IS NOT NULL ORDER BY date_watched DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(extractMovie(rs));
            }
        }
        return list;
    }

    @Override
    public boolean existsByTitle(String title) {
        String sql = "SELECT COUNT(*) FROM movies WHERE LOWER(title) = LOWER(?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
 
            ps.setString(1, title);
            ResultSet rs = ps.executeQuery();
 
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
 
        return false;
    }

}
