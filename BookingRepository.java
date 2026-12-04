import java.time.LocalDate;

/** What BookingService needs from the data layer (easy to mock in tests). */
public interface BookingRepository {
    Room findRoom(int roomNo);
    Customer findCustomer(int customerId);
    boolean isBooked(int roomNo, LocalDate in, LocalDate out);
    int nextBookingId();
    void save(Booking booking);
}
