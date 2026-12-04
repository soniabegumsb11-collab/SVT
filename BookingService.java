import java.time.LocalDate;

/** All booking rules in one place. Throws IllegalArgumentException with a readable message. */
public class BookingService {

    private final BookingRepository repo;

    public BookingService(BookingRepository repo) {
        this.repo = repo;
    }

    public Booking book(int roomNo, int guestId, LocalDate in, LocalDate out) {
        if (in == null || out == null) {
            throw new IllegalArgumentException("Dates are required.");
        }
        if (in.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in cannot be in the past.");
        }
        if (!out.isAfter(in)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        Room room = repo.findRoom(roomNo);
        if (room == null) {
            throw new IllegalArgumentException("Room " + roomNo + " does not exist.");
        }
        if (repo.findCustomer(guestId) == null) {
            throw new IllegalArgumentException("Guest " + guestId + " does not exist.");
        }
        if (repo.isBooked(roomNo, in, out)) {
            throw new IllegalArgumentException("Room " + roomNo + " is already booked for those dates.");
        }
        Booking booking = new Booking(repo.nextBookingId(), roomNo, guestId, in, out, room.getPrice());
        repo.save(booking);
        return booking;
    }
}
