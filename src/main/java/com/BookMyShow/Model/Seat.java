package com.BookMyShow.Model;

import com.BookMyShow.Model.ENUMS.SeatType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {
    private int id;
    private int row;
    private int column;
    private SeatType seatType;
}
