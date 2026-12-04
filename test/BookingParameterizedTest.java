import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingParameterizedTest {

    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp()
    {
        DataStore.bookings.clear();
    }

    @AfterEach
    void tearDown()
    {
        DataStore.bookings.clear();
    }

    // ---- @ValueSource ----

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 5, 30})
    void nightsMatchLengthOfStay(int nights)
    {
        Booking b = new Booking(1, 101, 1, today.plusDays(1), today.plusDays(1 + nights), 1000);
        assertEquals(nights, b.nights(), "Nights should equal the length of stay");
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, -500.5})
    void nonPositivePriceIsRejected(double price)
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Booking(1, 101, 1, today.plusDays(1), today.plusDays(2), price),
                "Price must be greater than zero");
    }

    // ---- @CsvSource ----

    @ParameterizedTest
    @CsvSource({"2000,3,6000", "1500,1,1500", "999.5,2,1999"})
    void totalEqualsPriceTimesNights(double price, int nights, double expectedTotal)
    {
        Booking b = new Booking(1, 101, 1, today.plusDays(1), today.plusDays(1 + nights), price);
        assertEquals(expectedTotal, b.total(), 0.001, "Total mismatch");
    }

    // ---- @CsvFileSource ----

    @ParameterizedTest
    @CsvFileSource(resources = "/room-prices.csv", numLinesToSkip = 1)
    void totalsFromFile(RoomType type, double price, int nights, double expectedTotal)
    {
        Room room = new Room(101, type, price);
        Booking b = new Booking(1, room.getRoomNo(), 1,
                today.plusDays(1), today.plusDays(1 + nights), room.getPrice());
        assertEquals(expectedTotal, b.total(), 0.001, "Total mismatch for " + type);
    }

    // ---- @MethodSource ----

    static Stream<Arguments> overlapCases()
    {
        return Stream.of(
                Arguments.of(4, 8, true),    // overlaps the end
                Arguments.of(1, 3, true),    // overlaps the start
                Arguments.of(3, 5, true),    // inside
                Arguments.of(1, 9, true),    // wraps around
                Arguments.of(6, 8, false),   // starts on check-out day
                Arguments.of(0, 2, false)    // ends on check-in day
        );
    }

    @ParameterizedTest
    @MethodSource("overlapCases")
    void overlapRule(int inOffset, int outOffset, boolean expectedClash)
    {
        DataStore.bookings.add(new Booking(1, 101, 1, today.plusDays(2), today.plusDays(6), 1000));
        boolean clash = DataStore.isBooked(101, today.plusDays(inOffset), today.plusDays(outOffset));
        assertEquals(expectedClash, clash, "Overlap result mismatch for " + inOffset + ".." + outOffset);
    }
}
