package com.movie.tracker.model;

import java.time.LocalDate;

public class Movie {
    private int id;
    private String title;
    private String language;
    private String genre;
    private int releaseYear;
    private LocalDate dateWatched;
    private Integer rating;
    private boolean wantToWatch;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getReleaseYear() { return releaseYear; }
    public void setReleaseYear(int releaseYear) { this.releaseYear = releaseYear; }

    public LocalDate getDateWatched() { return dateWatched; }
    public void setDateWatched(LocalDate dateWatched) { this.dateWatched = dateWatched; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public boolean isWantToWatch() { return wantToWatch; }
    public void setWantToWatch(boolean wantToWatch) { this.wantToWatch = wantToWatch; }
}
