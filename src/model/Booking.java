package model;
import enums.BookingStatus;
import java.time.LocalDateTime;

public class Booking {
    private final String bookingId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private BookingStatus status;

    public Booking(String bookingId, LocalDateTime startTime, LocalDateTime endTime) {
        validateTimes(startTime, endTime);
        this.bookingId = bookingId;
        this.startTime = startTime;
        this.endTime = endTime;
        status = BookingStatus.CONFIRMED;
    }


    private static void validateTimes(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end time are required!");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End time must be after start time!");
        }
    }
    public boolean OverlapsWith(Booking other){
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);

    }




}