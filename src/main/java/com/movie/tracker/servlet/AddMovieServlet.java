package com.movie.tracker.servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.movie.tracker.dao.MovieDAO;
import com.movie.tracker.dao.MovieDAOImpl;
import com.movie.tracker.model.Movie;
import com.movie.tracker.util.DBUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/add")
public class AddMovieServlet extends HttpServlet {

    private MovieDAO movieDAO;

    private static final Set<String> VALID_LANGUAGES = new HashSet<>(Arrays.asList(
        "assamese", "bengali", "bodo", "dogri", "gujarati", "hindi", "kannada", "kashmiri", "konkani",
        "maithili", "malayalam", "manipuri", "marathi", "nepali", "odia", "punjabi", "sanskrit",
        "santali", "sindhi", "tamil", "telugu", "english", "korean", "urdu", "french", "german",
        "italian", "japanese", "spanish", "chinese", "russian", "portuguese", "arabic", "dutch"
    ));

    private static final Set<String> VALID_GENRES = new HashSet<>(Arrays.asList(
        "action", "crime", "drama", "fantasy", "horror", "comedy", "romance",
        "science fiction", "sports", "thriller", "mystery", "war", "western", 
        "animation", "documentary", "biography", "adventure", "musical", "family", "anime"
    ));

    @Override
    public void init() {
        movieDAO = new MovieDAOImpl(DBUtil.getDataSource());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String title = request.getParameter("title");
        String language = request.getParameter("language");
        String genre = request.getParameter("genre");
        String releaseYearStr = request.getParameter("release_year");
        String dateWatchedStr = request.getParameter("date_watched");
        String ratingStr = request.getParameter("rating");

        String error = null;

        try {
            int releaseYear = Integer.parseInt(releaseYearStr);
            if (releaseYear > LocalDate.now().getYear()) {
                error = "Release year cannot be in the future.";
            }

            Integer rating = null;
            if (ratingStr != null && !ratingStr.isBlank()) {
                rating = Integer.parseInt(ratingStr);
                if (rating < 1 || rating > 10) {
                    error = "Rating must be between 1 and 10.";
                }
            }

            if (title == null || language == null || genre == null ||
                title.isBlank() || language.isBlank() || genre.isBlank()) {
                error = "All mandatory fields must be filled.";
            }

            // Validate language and genre
            if (!VALID_LANGUAGES.contains(language.toLowerCase())) {
                error = "Invalid language. Please choose a valid language.";
            }

            if (!VALID_GENRES.contains(genre.toLowerCase())) {
                error = "Invalid genre. Please choose a valid genre.";
            }

            if (movieDAO.existsByTitle(title)) {
                error = "A movie with this title already exists.";
            }

            if (error != null) {
                request.setAttribute("error", error);
                request.getRequestDispatcher("/jsp/add_movie.jsp").forward(request, response);
                return;
            }



            Movie movie = new Movie();
            movie.setTitle(title);
            movie.setLanguage(language);
            movie.setGenre(genre);
            movie.setReleaseYear(releaseYear);

            if (dateWatchedStr != null && !dateWatchedStr.isBlank())
                movie.setDateWatched(LocalDate.parse(dateWatchedStr));

            if (rating != null) movie.setRating(rating);

            movie.setWantToWatch(dateWatchedStr == null || dateWatchedStr.isBlank() || rating == null);

            movieDAO.addMovie(movie);

            response.sendRedirect("jsp/index.jsp");

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid number format.");
            request.getRequestDispatcher("/jsp/add_movie.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Error adding movie", e);
        }
    }
}
