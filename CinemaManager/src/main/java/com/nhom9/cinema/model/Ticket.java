package com.nhom9.cinema.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Ticket {
    private int ticketId;
    private int showtimeId;
    private int seatId;
    private Integer customerId;    // NULL = vé vãng lai
    private int userId;
    private BigDecimal price;
    private LocalDateTime bookedAt;

    public Ticket() {}

    public Ticket(int ticketId, int showtimeId, int seatId, Integer customerId,
                  int userId, BigDecimal price, LocalDateTime bookedAt) {
        this.ticketId = ticketId;
        this.showtimeId = showtimeId;
        this.seatId = seatId;
        this.customerId = customerId;
        this.userId = userId;
        this.price = price;
        this.bookedAt = bookedAt;
    }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public int getShowtimeId() { return showtimeId; }
    public void setShowtimeId(int showtimeId) { this.showtimeId = showtimeId; }

    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }

    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDateTime getBookedAt() { return bookedAt; }
    public void setBookedAt(LocalDateTime bookedAt) { this.bookedAt = bookedAt; }

    @Override
    public String toString() {
        return "Vé #" + ticketId + " - " + price + "đ";
    }
}