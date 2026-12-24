package com.nhom9.cinema.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Showtime {
    private int showtimeId;
    private int movieId;
    private int roomId;
    private LocalDateTime startTime;
    private BigDecimal ticketPrice;

    // Thuộc tính hiển thị bổ sung khi JOIN với bảng Movies & Rooms
    private String movieTitle;
    private String roomName;
    private int movieDurationMin;

    public Showtime() {}

    public Showtime(int showtimeId, int movieId, int roomId, LocalDateTime startTime, BigDecimal ticketPrice) {
        this.showtimeId = showtimeId;
        this.movieId = movieId;
        this.roomId = roomId;
        this.startTime = startTime;
        this.ticketPrice = ticketPrice;
    }

    public int getShowtimeId() { return showtimeId; }
    public void setShowtimeId(int showtimeId) { this.showtimeId = showtimeId; }

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public BigDecimal getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(BigDecimal ticketPrice) { this.ticketPrice = ticketPrice; }

    public String getMovieTitle() { return movieTitle; }
    public void setMovieTitle(String movieTitle) { this.movieTitle = movieTitle; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public int getMovieDurationMin() { return movieDurationMin; }
    public void setMovieDurationMin(int movieDurationMin) { this.movieDurationMin = movieDurationMin; }

    @Override
    public String toString() {
        return "#" + showtimeId + " - " + (startTime == null ? "" : startTime.toString());
    }
}