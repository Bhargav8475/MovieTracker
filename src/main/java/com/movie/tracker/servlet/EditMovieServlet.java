package com.movie.tracker.servlet;

import com.movie.tracker.dao.MovieDAO;
import com.movie.tracker.dao.MovieDAOImpl;
import com.movie.tracker.model.Movie;
import com.movie.tracker.util.DBUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/edit")
public class EditMovieServlet extends HttpServlet {
    private MovieDAO movieDAO;

    @Override
    public void init() {
        movieDAO = new MovieDAOImpl(DBUtil.getDataSource());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/index.jsp");
            return;
        }
        int id = Integer.parseInt(idStr);
        Movie movie = null;
        try {
            movie = movieDAO.getMovieById(id);
        } catch (SQLException e) {
            throw new ServletException("Database error while fetching movie", e);
        }
        if (movie == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/index.jsp");
            return;
        }
        request.setAttribute("movie", movie);
        request.getRequestDispatcher("/jsp/edit_movie.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String title = request.getParameter("title");
            String language = request.getParameter("language");
            String genre = request.getParameter("genre");
            int releaseYear = Integer.parseInt(request.getParameter("release_year"));
            String dateWatchedStr = request.getParameter("date_watched");
            String ratingStr = request.getParameter("rating");

            boolean wantToWatch = (dateWatchedStr == null || dateWatchedStr.isEmpty());
            LocalDate dateWatched = null;
            Integer rating = null;
            if (!wantToWatch) {
                dateWatched = LocalDate.parse(dateWatchedStr);
                if (ratingStr != null && !ratingStr.isEmpty()) {
                    rating = Integer.parseInt(ratingStr);
                }
            }

            Movie movie = new Movie();
            movie.setId(id);
            movie.setTitle(title);
            movie.setLanguage(language);
            movie.setGenre(genre);
            movie.setReleaseYear(releaseYear);
            movie.setWantToWatch(wantToWatch);
            movie.setDateWatched(dateWatched);
            movie.setRating(rating);

            movieDAO.updateMovie(movie);
            response.sendRedirect(request.getContextPath() + "/jsp/index.jsp?editSuccess=true");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/jsp/index.jsp?editError=true");
        }
    }
}
