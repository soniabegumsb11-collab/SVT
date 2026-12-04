import java.time.LocalDate;

/** Real implementation that uses the .dat files through DataStore. */
public class DataStoreRepository implements BookingRepository {

    @Override
    public Room findRoom(int roomNo) { return DataStore.findRoom(roomNo); }

    @Override
    public Customer findCustomer(int customerId) { return DataStore.findCustomer(customerId); }

    @Override
    public boolean isBooked(int roomNo, LocalDate in, LocalDate out) {
        return DataStore.isBooked(roomNo, in, out);
    }

    @Override
    public int nextBookingId() { return DataStore.nextBookingId(); }

    @Override
    public void save(Booking booking) {
        DataStore.bookings.add(booking);
        DataStore.saveBookings();
    }
}
