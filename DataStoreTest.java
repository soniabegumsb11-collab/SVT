import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Only the in-memory lists are touched here. The save...() methods are never
 * called, so the real .dat files are not changed by these tests.
 */
class DataStoreTest {

    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void emptyLists() {
        DataStore.rooms.clear();
        DataStore.customers.clear();
        DataStore.bookings.clear();
    }

    private Booking add(int id, int room, int guest, int inOffset, int outOffset) {
        Booking b = new Booking(id, room, guest, today.plusDays(inOffset), today.plusDays(outOffset), 1000);
        DataStore.bookings.add(b);
        return b;
    }

    // ---------- IDs ----------

    @Test
    void firstBookingIdIsOne() {
        assertEquals(1, DataStore.nextBookingId());
    }

    @Test
    void nextBookingIdIsHighestPlusOne() {
        add(1, 101, 1, 1, 2);
        add(7, 102, 1, 1, 2);
        add(3, 103, 1, 1, 2);
        assertEquals(8, DataStore.nextBookingId());
    }

    @Test
    void firstCustomerIdIsOneAndThenIncreases() {
        assertEquals(1, DataStore.nextCustomerId());
        DataStore.customers.add(new Customer(1, "Urmi", Gender.FEMALE));
        DataStore.customers.add(new Customer(5, "Rahim", Gender.MALE));
        assertEquals(6, DataStore.nextCustomerId());
    }

    // ---------- find ----------

    @Test
    void findRoomReturnsRoomOrNull() {
        DataStore.rooms.add(new Room(101, RoomType.SINGLE, 2000));
        assertNotNull(DataStore.findRoom(101));
        assertNull(DataStore.findRoom(999));
    }

    @Test
    void findCustomerReturnsCustomerOrNull() {
        DataStore.customers.add(new Customer(2, "Urmi", Gender.FEMALE));
        assertEquals("Urmi", DataStore.findCustomer(2).getName());
        assertNull(DataStore.findCustomer(99));
    }

    // ---------- double booking ----------

    @Test
    void emptyRoomIsFree() {
        assertFalse(DataStore.isBooked(101, today.plusDays(1), today.plusDays(3)));
    }

    @Test
    void overlappingDatesAreRejected() {
        add(1, 101, 1, 2, 6);
        assertTrue(DataStore.isBooked(101, today.plusDays(4), today.plusDays(8)));   // overlaps end
        assertTrue(DataStore.isBooked(101, today.plusDays(1), today.plusDays(3)));   // overlaps start
        assertTrue(DataStore.isBooked(101, today.plusDays(3), today.plusDays(5)));   // inside
        assertTrue(DataStore.isBooked(101, today.plusDays(1), today.plusDays(9)));   // wraps around
    }

    @Test
    void backToBackBookingsAreAllowed() {
        add(1, 101, 1, 2, 5);
        assertFalse(DataStore.isBooked(101, today.plusDays(5), today.plusDays(7)));  // starts on check-out day
        assertFalse(DataStore.isBooked(101, today.plusDays(0), today.plusDays(2)));  // ends on check-in day
    }

    @Test
    void otherRoomsAreNotAffected() {
        add(1, 101, 1, 2, 5);
        assertFalse(DataStore.isBooked(102, today.plusDays(2), today.plusDays(5)));
    }

    @Test
    void cancelledBookingDoesNotBlockTheRoom() {
        add(1, 101, 1, 2, 5).cancel();
        assertFalse(DataStore.isBooked(101, today.plusDays(2), today.plusDays(5)));
    }

    // ---------- today's occupancy ----------

    @Test
    void roomIsOccupiedTodayOnlyDuringStay() {
        add(1, 101, 1, -1, 2);   // staying now
        add(2, 102, 1, 3, 5);    // future
        assertTrue(DataStore.roomOccupiedToday(101));
        assertFalse(DataStore.roomOccupiedToday(102));
        assertFalse(DataStore.roomOccupiedToday(103));
    }

    @Test
    void roomLeavingTodayIsNotOccupiedToday() {
        add(1, 101, 1, -2, 0);   // check-out is today
        assertFalse(DataStore.roomOccupiedToday(101));
    }

    // ---------- delete protection ----------

    @Test
    void roomWithFutureBookingCannotBeDeleted() {
        add(1, 101, 1, 2, 5);
        assertTrue(DataStore.roomHasActiveBookings(101));
        assertFalse(DataStore.roomHasActiveBookings(102));
    }

    @Test
    void roomWithOnlyCancelledOrPastBookingsCanBeDeleted() {
        add(1, 101, 1, 2, 5).cancel();
        add(2, 101, 1, -10, -5);
        assertFalse(DataStore.roomHasActiveBookings(101));
    }

    @Test
    void guestWithFutureBookingCannotBeDeleted() {
        add(1, 101, 7, 2, 5);
        assertTrue(DataStore.customerHasActiveBookings(7));
        assertFalse(DataStore.customerHasActiveBookings(8));
    }

    @Test
    void guestWithOnlyCancelledOrPastBookingsCanBeDeleted() {
        add(1, 101, 7, 2, 5).cancel();
        add(2, 102, 7, -10, -5);
        assertFalse(DataStore.customerHasActiveBookings(7));
    }
}
