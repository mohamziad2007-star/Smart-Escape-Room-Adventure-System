package model;
import enums.BookingStatus;
import exceptions.InvalidUserDataException;
import java.time.LocalDateTime;

public class Booking {
    private final String bookingId;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private BookingStatus status;

    public Booking(String bookingId, LocalDateTime startTime, LocalDateTime endTime, BookingStatus status) {
        if(bookingId == null || bookingId.trim().isBlank()){
            throw new InvalidUserDataException("Booking id is empty");
        }
        validateTimes(startTime, endTime);
        this.bookingId = bookingId.trim();
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status != null ? status : BookingStatus.CONFIRMED;
    }


    private static void validateTimes(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new InvalidUserDataException("Start and end time are required!");
        }
        if (!end.isAfter(start)) {
            throw new InvalidUserDataException("End time must be after start time!");
        }
    }
    public boolean OverlapsWith(Booking other){
        if(other == null){
            return false;
        }
        if(this.status == BookingStatus.CANCELLED || other.status == BookingStatus.CANCELLED){
            return false;
        }
        return this.startTime.isBefore(other.endTime) && other.startTime.isBefore(this.endTime);
    }

    public void cancel(){
       this.status = BookingStatus.CANCELLED;
    }


    public LocalDateTime getStartTime() {
        return startTime;
    }
    public LocalDateTime getEndTime() {
        return endTime;
    }
    public BookingStatus getStatus() {
        return status;
    }

    public String getBookingId() {
        return bookingId;
    }
}