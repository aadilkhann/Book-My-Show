package com.BookMyShow.Model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.BookMyShow.Model.Movie;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Show {
    private int id;
    private Movie movie;
    private CinemaHall cinemaHall;
    private Date date;
    private List<ShowSeat> showSeats;
}
