import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int bookingId;
    private final int roomNo;
    private final int customerId;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final double pricePerNight;
    private boolean cancelled;

    public Booking(int bookingId, int roomNo, int customerId,
                   LocalDate checkIn, LocalDate checkOut, double pricePerNight)
    {
        if (checkIn == null || checkOut == null)
        {
            throw new IllegalArgumentException("Dates are required.");
        }
        if (!checkOut.isAfter(checkIn))
        {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        if (pricePerNight <= 0)
        {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        this.bookingId = bookingId;
        this.roomNo = roomNo;
        this.customerId = customerId;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.pricePerNight = pricePerNight;
    }

    public int getBookingId()
    {
        return bookingId;
    }
    public int getRoomNo()
    {
        return roomNo;
    }
    public int getCustomerId()
    {
        return customerId;
    }
    public LocalDate getCheckIn()
    {
        return checkIn;
    }
    public LocalDate getCheckOut()
    {
        return checkOut;
    }
    public double getPricePerNight()
    {
        return pricePerNight;
    }
    public boolean isCancelled()
    {
        return cancelled;
    }
    public void cancel()
    {
        cancelled = true;
    }

    public long nights()
    {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }
    public double total()
    {
        return nights() * pricePerNight;
    }

    public boolean occupies(LocalDate d) {
        return !cancelled && !d.isBefore(checkIn) && d.isBefore(checkOut);
    }

    public String status()
    {
        if (cancelled) return "Cancelled";
        LocalDate t = LocalDate.now();
        if (t.isBefore(checkIn)) return "Upcoming";
        if (t.isBefore(checkOut)) return "Checked-in";
        return "Completed";
    }
}
