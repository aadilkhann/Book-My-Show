package com.BookMyShow;

import com.BookMyShow.Model.ENUMS.PaymentStatus;
import com.BookMyShow.Model.ENUMS.SeatStatus;
import com.BookMyShow.Service.PaymentService;
import com.BookMyShow.Model.Show;
import com.BookMyShow.Model.ShowSeat;
import com.BookMyShow.Model.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

public class BookingService {

    PaymentService paymentService;
    private static int bookingIdCounter = 1;

    // Fine-grained locking: One lock per seat
    // Key: SeatId, Value: Lock for that specific seat
    private final ConcurrentHashMap<Integer, ReentrantLock> seatLocks = new ConcurrentHashMap<>();

    public BookingService() {
        this.paymentService = new PaymentService();
    }

    /**
     * Get or create a lock for a specific seat
     * Thread-safe: computeIfAbsent ensures only one lock per seat
     */
    private ReentrantLock getSeatLock(int seatId) {
        return seatLocks.computeIfAbsent(seatId, id -> new ReentrantLock());
    }

    /**
     * Creates a booking with seat-level locking
     * This allows concurrent bookings for different seats in the same show!
     */
    public Booking createBooking(User user, Show show, List<ShowSeat> selectedSeats) throws Exception {

        // CRITICAL: Sort seats by ID to prevent deadlock
        // Without sorting, User1 locking [C3, A1] and User2 locking [A1, C3] could
        // deadlock
        List<ShowSeat> sortedSeats = selectedSeats.stream()
                .sorted(Comparator.comparingInt(ShowSeat::getSeatId))
                .collect(Collectors.toList());

        List<ReentrantLock> acquiredLocks = new ArrayList<>();

        try {
            // Step 1: Acquire locks on all selected seats (in sorted order)
            for (ShowSeat seat : sortedSeats) {
                ReentrantLock lock = getSeatLock(seat.getSeatId());

                // Try to acquire lock with timeout (fail fast instead of waiting forever)
                boolean acquired = lock.tryLock(100, TimeUnit.MILLISECONDS);

                if (!acquired) {
                    throw new Exception("Could not lock seat " + seat.getSeatId() +
                            ". High demand - please try again!");
                }

                acquiredLocks.add(lock);
            }

            // Step 2: Check if ALL selected seats are still AVAILABLE
            for (ShowSeat seat : sortedSeats) {
                if (seat.getStatus() != SeatStatus.AVAILABLE) {
                    throw new Exception("Seat " + seat.getSeatId() + " is already booked!");
                }
            }

            // Step 3: Lock all seats (mark as LOCKED for payment processing)
            for (ShowSeat seat : sortedSeats) {
                seat.setStatus(SeatStatus.LOCKED);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new Exception("Booking interrupted: " + e.getMessage());
        } finally {
            // CRITICAL: Always release locks in finally block
            // Release in reverse order (good practice, though not strictly necessary with
            // tryLock)
            for (int i = acquiredLocks.size() - 1; i >= 0; i--) {
                acquiredLocks.get(i).unlock();
            }
        }

        // Step 4: Process Payment (OUTSIDE the lock - don't block other users!)
        // Payment can take seconds, we don't want to hold seat locks during this
        boolean paymentSuccess = paymentService.process(user, selectedSeats);
        PaymentStatus status = paymentSuccess ? PaymentStatus.COMPLETED : PaymentStatus.FAILED;

        if (!paymentSuccess) {
            // Payment failed - revert seat status to AVAILABLE
            for (ShowSeat seat : selectedSeats) {
                seat.setStatus(SeatStatus.AVAILABLE);
            }
            throw new Exception("Payment Failed");
        }

        // Step 5: Confirm Booking - mark seats as BOOKED
        for (ShowSeat seat : selectedSeats) {
            seat.setStatus(SeatStatus.BOOKED);
        }

        double totalAmount = selectedSeats.stream()
                .mapToDouble(ShowSeat::getPrice)
                .sum();

        Booking booking = new Booking(bookingIdCounter++, user, selectedSeats, show, totalAmount, status);
        return booking;
    }
}
