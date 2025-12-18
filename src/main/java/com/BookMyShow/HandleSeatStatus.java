package com.BookMyShow;

import com.BookMyShow.Model.ENUMS.SeatStatus;
import com.BookMyShow.Model.ShowSeat;

import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class HandleSeatStatus{

    List<ShowSeat> selectedSeats;
    public HandleSeatStatus(List<ShowSeat> selectedSeats) {
        this.selectedSeats = selectedSeats;
    }

    private final ReadWriteLock rwLock
            = new ReentrantReadWriteLock();
    private final Lock readLock = rwLock.readLock();
    private final Lock writeLock = rwLock.writeLock();



    public void aquireLock(){
        writeLock.lock();
        try{
            for (ShowSeat seat : selectedSeats) {
                if (seat.getStatus() != SeatStatus.AVAILABLE) {
                    throw new Exception("Seat " + seat.getSeatId() + " is already booked!");
                }
                seat.setStatus(SeatStatus.LOCKED);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        finally {
            writeLock.unlock();
        }
    }

    public void releaseLock(){
        writeLock.lock();
        try{
            for (ShowSeat seat : selectedSeats) {
                seat.setStatus(SeatStatus.AVAILABLE);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        finally {
            writeLock.unlock();
        }
    }

    public void setStatus(SeatStatus status){
        return;
    }
}
