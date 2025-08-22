package com.movie.tracker.controller;

import com.movie.tracker.dao.MovieDAO;
import com.movie.tracker.dao.MovieDAOImpl;
import com.movie.tracker.model.Movie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/")
public class MovieController {

    private final MovieDAO movieDAO;

    public MovieController(DataSource dataSource) {
        this.movieDAO = new MovieDAOImpl(dataSource);
    }

    @GetMapping
    public String index(Model model) throws Exception {
        List<Movie> all = movieDAO.getAllMovies();
        model.addAttribute("wantList", all.stream().filter(Movie::isWantToWatch).toList());
        model.addAttribute("watchedList", all.stream().filter(m -> !m.isWantToWatch()).toList());
        return "jsp/index";
    }

    @GetMapping("/jsp/add_movie")
    public String addMoviePage() {
        return "jsp/add_movie";
    }

    @PostMapping("/add")
    public String addMovie(
            @RequestParam String title,
            @RequestParam String language,
            @RequestParam String genre,
            @RequestParam("release_year") int releaseYear,
            @RequestParam(value = "date_watched", required = false) String dateWatchedStr,
            @RequestParam(value = "rating", required = false) Integer rating,
            Model model
    ) throws Exception {
        String error = null;
        if (releaseYear > LocalDate.now().getYear()) {
            error = "Release year cannot be in the future.";
        }
        if (title == null || title.isBlank() || language == null || language.isBlank() || genre == null || genre.isBlank()) {
            error = "All mandatory fields must be filled.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            return "jsp/add_movie";
        }

        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setLanguage(language);
        movie.setGenre(genre);
        movie.setReleaseYear(releaseYear);
        if (dateWatchedStr != null && !dateWatchedStr.isBlank()) {
            movie.setDateWatched(LocalDate.parse(dateWatchedStr));
        }
        if (rating != null) {
            movie.setRating(rating);
        }
        movie.setWantToWatch(dateWatchedStr == null || dateWatchedStr.isBlank() || rating == null);
        movieDAO.addMovie(movie);
        return "redirect:/";
    }

    @PostMapping("/delete")
    public String deleteMovie(@RequestParam int id) throws Exception {
        movieDAO.deleteMovie(id);
        return "redirect:/";
    }

    @GetMapping("/edit")
    public String editMoviePage(@RequestParam int id, Model model) throws Exception {
        Movie movie = movieDAO.getMovieById(id);
        if (movie == null) {
            return "redirect:/";
        }
        model.addAttribute("movie", movie);
        return "jsp/edit_movie";
    }

    @PostMapping("/edit")
    public String editMovie(
            @RequestParam int id,
            @RequestParam String title,
            @RequestParam String language,
            @RequestParam String genre,
            @RequestParam("release_year") int releaseYear,
            @RequestParam(value = "date_watched", required = false) String dateWatchedStr,
            @RequestParam(value = "rating", required = false) Integer rating
    ) throws Exception {
        boolean wantToWatch = (dateWatchedStr == null || dateWatchedStr.isEmpty());
        LocalDate dateWatched = null;
        if (!wantToWatch) {
            dateWatched = LocalDate.parse(dateWatchedStr);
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
        return "redirect:/";
    }
}


