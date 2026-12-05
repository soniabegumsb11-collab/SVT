import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertLinesMatch;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BookingTest
{

    private Booking booking;
    private LocalDate today;

    @BeforeAll
    void setUpAll()
    {
        System.out.println("Initializing resources before all tests.");
        today = LocalDate.now();
    }

    @AfterAll
    void tearDownAll()
    {
        System.out.println("Cleaning up resources after all tests.");
    }

    @BeforeEach
    void setUp()
    {
        System.out.println("Setting up before each test.");
        booking = new Booking(1, 101, 1, today.plusDays(1), today.plusDays(4), 2000);
        DataStore.rooms.clear();
        DataStore.customers.clear();
        DataStore.bookings.clear();
    }

    @AfterEach
    void tearDown()
    {
        System.out.println("Cleaning up after each test.");
        DataStore.rooms.clear();
        DataStore.customers.clear();
        DataStore.bookings.clear();
    }

    @Test
    void testAssertions()
    {
        Room room = new Room(101, RoomType.SINGLE, 2000);
        DataStore.rooms.add(room);

        assertNull(DataStore.findRoom(999), "Expected a null value for unknown room");
        assertNotNull(booking, "Booking instance should not be null");
        assertEquals(3, booking.nights(), "Number of nights mismatch");
        assertNotEquals(5, booking.nights(), "Nights should not be 5");

        assertThrows(IllegalArgumentException.class,
                () -> new Booking(2, 101, 1, today.plusDays(3), today.plusDays(3), 1000),
                "Expected same-day check-out to throw");
        assertDoesNotThrow(
                () -> new Booking(2, 101, 1, today.plusDays(3), today.plusDays(4), 1000),
                "No exception expected for a valid booking");

        try {
            new Booking(2, 101, 1, today.plusDays(5), today.plusDays(2), 1000);
            fail("Check-out before check-in should throw an exception");
        } catch (IllegalArgumentException ignored) {
        }

        assertTrue(booking.total() > 0, "Total should be positive");
        assertFalse(booking.isCancelled(), "New booking should not be cancelled");

        Booking sameBooking = booking;
        Booking newBooking = new Booking(1, 101, 1, today.plusDays(1), today.plusDays(4), 2000);
        assertSame(booking, sameBooking, "Expected same object reference");
        assertNotSame(booking, newBooking, "Expected different object references");
        assertSame(room, DataStore.findRoom(101), "findRoom should return the stored room object");

        int[] expectedNights = {1, 2, 3};
        int[] actualNights = {
                (int) new Booking(1, 101, 1, today, today.plusDays(1), 100).nights(),
                (int) new Booking(2, 101, 1, today, today.plusDays(2), 100).nights(),
                (int) new Booking(3, 101, 1, today, today.plusDays(3), 100).nights()
        };
        assertArrayEquals(expectedNights, actualNights, "Nights arrays do not match");

        Booking cancelled = new Booking(9, 102, 1, today.plusDays(1), today.plusDays(2), 100);
        cancelled.cancel();
        List<String> expectedLines = List.of("Upcoming", "Cancelled");
        List<String> actualLines = List.of(booking.status(), cancelled.status());
        assertLinesMatch(expectedLines, actualLines, "Status lines do not match");

        for (int i = 0; i < 1000; i++)
        {
            DataStore.bookings.add(new Booking(i, 500 + i, 1, today.plusDays(1), today.plusDays(2), 100));
        }
        assertTimeout(Duration.ofMillis(1000),
                () -> DataStore.isBooked(101, today.plusDays(1), today.plusDays(2)),
                "Overlap check took too long");
    }

    @Test
    void totalIsNightsTimesPrice()
    {
        assertEquals(6000.0, booking.total(), 0.001, "3 nights x 2000 should be 6000");
    }

    @Test
    void cancelChangesStatus()
    {
        booking.cancel();
        assertTrue(booking.isCancelled(), "Booking should be cancelled");
        assertEquals("Cancelled", booking.status(), "Status should be Cancelled");
    }

    @Test
    void statusFollowsTheCalendar()
    {
        assertEquals("Upcoming", booking.status(), "Future stay is Upcoming");
        assertEquals("Checked-in",
                new Booking(2, 101, 1, today.minusDays(1), today.plusDays(2), 100).status(),
                "Current stay is Checked-in");
        assertEquals("Completed",
                new Booking(3, 101, 1, today.minusDays(5), today.minusDays(2), 100).status(),
                "Past stay is Completed");
    }

    @Test
    void occupiesIncludesCheckInDayButNotCheckOutDay()
    {
        assertTrue(booking.occupies(today.plusDays(1)), "Check-in day is occupied");
        assertTrue(booking.occupies(today.plusDays(3)), "Last night is occupied");
        assertFalse(booking.occupies(today.plusDays(4)), "Check-out day is free");
        assertFalse(booking.occupies(today), "Day before check-in is free");
    }

    @Test
    void cancelledBookingDoesNotOccupyRoom()
    {
        booking.cancel();
        assertFalse(booking.occupies(today.plusDays(2)), "Cancelled booking must not occupy the room");
    }
}
