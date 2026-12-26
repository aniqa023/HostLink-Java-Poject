package hostlink;

import java.io.*;
import java.util.ArrayList;

public class DataStore {
    private static final String CUSTOMER_FILE = "customers.dat";
    private static final String ROOM_FILE = "rooms.dat";
    private static final String BOOKING_FILE = "bookings.dat";

    private static ArrayList<Customer> customers = loadList(CUSTOMER_FILE);
    private static ArrayList<Room> rooms = loadList(ROOM_FILE);
    private static ArrayList<Booking> bookings = loadList(BOOKING_FILE);

    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> loadList(String fileName) {
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(fileName))) {
            return (ArrayList<T>) input.readObject();
        } catch (FileNotFoundException exception) {
            return new ArrayList<T>();
        } catch (Exception exception) {
            return new ArrayList<T>();
        }
    }

    private static void saveList(String fileName, Object list) {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(fileName))) {
            output.writeObject(list);
        } catch (IOException exception) {
            throw new RuntimeException("Could not save " + fileName + ": " + exception.getMessage());
        }
    }

    public static ArrayList<Customer> getCustomers() { return customers; }
    public static ArrayList<Room> getRooms() { return rooms; }
    public static ArrayList<Booking> getBookings() { return bookings; }

    public static void saveCustomers() { saveList(CUSTOMER_FILE, customers); }
    public static void saveRooms() { saveList(ROOM_FILE, rooms); }
    public static void saveBookings() { saveList(BOOKING_FILE, bookings); }

    public static Booking findActiveBooking(int roomNumber) {
        for (Booking booking : bookings) {
            if (booking.getRoomNumber() == roomNumber &&
                (booking.getStatus() == BookingStatus.BOOKED ||
                 booking.getStatus() == BookingStatus.OCCUPIED)) {
                return booking;
            }
        }
        return null;
    }

    public static String getRoomAbility(int roomNumber) {
        Booking booking = findActiveBooking(roomNumber);
        if (booking == null) return "Available";
        if (booking.getStatus() == BookingStatus.BOOKED) return "Booked";
        return "Occupied";
    }

    public static Customer findCustomer(String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(customerId)) return customer;
        }
        return null;
    }

    public static Room findRoom(int roomNumber) {
        for (Room room : rooms) if (room.getRoomNumber() == roomNumber) return room;
        return null;
    }
}