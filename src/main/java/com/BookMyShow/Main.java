package com.BookMyShow;

import com.BookMyShow.Model.*;
import com.BookMyShow.Model.ENUMS.SeatStatus;
import com.BookMyShow.Model.ENUMS.SeatType;
import com.BookMyShow.Service.PaymentService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {

        // Create user
        User user = new User(UUID.randomUUID(), "Adil");

        // Create show
        Movie movie = new Movie(1, "Cinema Hall", 180, "English");
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            seats.add(new Seat(i, i % 3, i % 3, SeatType.PREMIUM));
        }

        CinemaHall cinemaHall = new CinemaHall(1, "PVR", seats);

        // Create show with empty seats list initially
        Show show = new Show(101, movie, cinemaHall, new Date(), new ArrayList<>());

        // Create seats that reference the show
        ShowSeat seat1 = new ShowSeat(1, seats.get(0), show, SeatStatus.AVAILABLE, 500);
        ShowSeat seat2 = new ShowSeat(2, seats.get(1), show, SeatStatus.AVAILABLE, 500);
        List<ShowSeat> selectedSeats = Arrays.asList(seat1, seat2);

        // Update show with the created seats
        show.setShowSeats(selectedSeats);

        // Create BookingService
        BookingService bookingService = new BookingService();
        bookingService.paymentService = new PaymentService(); // manual DI

        try {
            Booking booking = bookingService.createBooking(
                    user,
                    show,
                    selectedSeats);

            System.out.println("✅ Booking Successful!");
            System.out.println(booking);

        } catch (Exception e) {
            System.out.println("❌ Booking Failed: " + e.getMessage());
        }

        // Check seat status after booking
        for (ShowSeat seat : selectedSeats) {
            System.out.println("Seat " + seat.getSeatId() + " -> " + seat.getStatus());
        }
    }
}
