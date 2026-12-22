package com.nhom9.cinema.model;

import java.math.BigDecimal;

public class Movie {
    private int movieId;
    private String title;
    private String genre;
    private int durationMin;
    private BigDecimal basePrice;
    private String status;

    public Movie() {}

    public Movie(int movieId, String title, String genre, int durationMin, BigDecimal basePrice, String status) {
        this.movieId = movieId;
        this.title = title;
        this.genre = genre;
        this.durationMin = durationMin;
        this.basePrice = basePrice;
        this.status = status;
    }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }

    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return title;
    }
}