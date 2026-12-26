package hostlink;

import java.io.Serializable;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    private String bookingId;
    private String customerId;
    private int roomNumber;
    private String serviceName;
    private double servicePrice;
    private Date checkInDate;
    private Date checkOutDate;
    private BookingStatus status;

    public Booking(String bookingId, String customerId, int roomNumber,
                   String serviceName, double servicePrice,
                   Date checkInDate, Date checkOutDate, BookingStatus status) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.roomNumber = roomNumber;
        this.serviceName = serviceName;
        this.servicePrice = servicePrice;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = status;
    }

    public String getBookingId() { return bookingId; }
    public String getCustomerId() { return customerId; }
    public int getRoomNumber() { return roomNumber; }
    public String getServiceName() { return serviceName; }
    public double getServicePrice() { return servicePrice; }
    public Date getCheckInDate() { return checkInDate; }
    public Date getCheckOutDate() { return checkOutDate; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
}