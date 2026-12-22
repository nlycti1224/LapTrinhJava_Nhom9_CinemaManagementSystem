package com.nhom9.cinema.model;

import java.math.BigDecimal;

public class Seat {
    private int seatId;
    private int roomId;
    private String seatCode;
    private String seatType;
    private BigDecimal extraPrice;

    public Seat() {}

    public Seat(int seatId, int roomId, String seatCode, String seatType, BigDecimal extraPrice) {
        this.seatId = seatId;
        this.roomId = roomId;
        this.seatCode = seatCode;
        this.seatType = seatType;
        this.extraPrice = extraPrice;
    }

    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getSeatCode() { return seatCode; }
    public void setSeatCode(String seatCode) { this.seatCode = seatCode; }

    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }

    public BigDecimal getExtraPrice() { return extraPrice; }
    public void setExtraPrice(BigDecimal extraPrice) { this.extraPrice = extraPrice; }

    @Override
    public String toString() {
        return seatCode + " - " + seatType;
    }
}