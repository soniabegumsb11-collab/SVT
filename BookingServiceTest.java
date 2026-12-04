import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** BookingService tested with a mocked BookingRepository (no .dat files involved). */
class BookingServiceTest {

    @Mock
    private BookingRepository repo;

    @InjectMocks
    private BookingService service;

    private final LocalDate in = LocalDate.now().plusDays(2);
    private final LocalDate out = in.plusDays(3);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void validBookingIsSavedWithRoomPrice() {
        when(repo.findRoom(101)).thenReturn(new Room(101, RoomType.DOUBLE, 2500));
        when(repo.findCustomer(1)).thenReturn(new Customer(1, "Urmi", Gender.FEMALE));
        when(repo.isBooked(101, in, out)).thenReturn(false);
        when(repo.nextBookingId()).thenReturn(7);

        Booking b = service.book(101, 1, in, out);

        assertEquals(7, b.getBookingId(), "Booking id should come from the repository");
        assertEquals(7500.0, b.total(), 0.001, "3 nights x 2500");
        verify(repo, times(1)).save(b);
    }

    @Test
    void alreadyBookedRoomIsRejectedAndNothingIsSaved() {
        when(repo.findRoom(101)).thenReturn(new Room(101, RoomType.SINGLE, 2000));
        when(repo.findCustomer(1)).thenReturn(new Customer(1, "Urmi", Gender.FEMALE));
        when(repo.isBooked(101, in, out)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.book(101, 1, in, out),
                "Double booking must be rejected");
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void unknownRoomIsRejected() {
        when(repo.findCustomer(1)).thenReturn(new Customer(1, "Urmi", Gender.FEMALE));

        assertThrows(IllegalArgumentException.class, () -> service.book(999, 1, in, out),
                "Unknown room must be rejected");
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void unknownGuestIsRejected() {
        when(repo.findRoom(101)).thenReturn(new Room(101, RoomType.SINGLE, 2000));

        assertThrows(IllegalArgumentException.class, () -> service.book(101, 99, in, out),
                "Unknown guest must be rejected");
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void pastCheckInIsRejectedBeforeTouchingTheRepository() {
        LocalDate past = LocalDate.now().minusDays(1);

        assertThrows(IllegalArgumentException.class, () -> service.book(101, 1, past, out),
                "Past check-in must be rejected");
        verify(repo, never()).isBooked(101, past, out);
        verify(repo, never()).save(any(Booking.class));
    }

    @Test
    void checkOutNotAfterCheckInIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.book(101, 1, in, in),
                "Same-day stay must be rejected");
        verify(repo, never()).save(any(Booking.class));
    }
}
