package com.BookMyShow.Model.ENUMS;

public enum SeatStatus {
    AVAILABLE,
    LOCKED, // User selected it, payment pending (lasts 10 mins)
    BOOKED
}
