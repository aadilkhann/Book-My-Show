package com.BookMyShow;

import com.BookMyShow.Model.Show;
import com.BookMyShow.Model.ShowSeat;
import com.BookMyShow.Model.User;
import com.BookMyShow.Model.ENUMS.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Booking {
    private int id;
    private User user;
    private List<ShowSeat> selectedSeats;

    @ToString.Exclude // Exclude from toString to prevent circular reference
    private Show show;

    private double totalAmount;
    private PaymentStatus paymentStatus;

}
