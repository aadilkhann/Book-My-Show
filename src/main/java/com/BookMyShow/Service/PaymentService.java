package com.BookMyShow.Service;

import com.BookMyShow.Model.ENUMS.SeatStatus;
import com.BookMyShow.Model.ShowSeat;
import com.BookMyShow.Model.User;

import java.util.List;

public class PaymentService {
    public boolean process(User user, List<ShowSeat> selectedSeats) {
        //Suppose payment is done
//        for(ShowSeat showSeat:selectedSeats){
//            showSeat.setStatus(SeatStatus.BOOKED);
//        }
        return true;
    }
}
