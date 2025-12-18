package com.BookMyShow.Model;

import com.BookMyShow.Model.ENUMS.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeat {
    private int seatId;
    private Seat seat; // Reference to physical seat

    @ToString.Exclude // Exclude from toString to prevent circular reference
    private Show show; // Reference to the Show
    private SeatStatus status; // AVAILABLE, LOCKED, BOOKED
    private double price; // Price might be dynamic per show

    // Method to lock a seat (Synchronized for thread safety)
    public synchronized boolean lock() {
        if (this.status == SeatStatus.AVAILABLE) {
            this.status = SeatStatus.LOCKED;
            return true;
        }
        return false;
    }
}
