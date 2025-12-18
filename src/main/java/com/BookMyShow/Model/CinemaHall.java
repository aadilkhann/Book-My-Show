package com.BookMyShow.Model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CinemaHall {
    private int id;
    private String name;
    private List<Seat> seats;
}
