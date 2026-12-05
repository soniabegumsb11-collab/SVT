import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;

public final class DataStore {

    public static final ArrayList<Room> rooms = load("rooms.dat");
    public static final ArrayList<Customer> customers = load("customers.dat");
    public static final ArrayList<Booking> bookings = load("bookings.dat");

    private DataStore() { }
    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> load(String file)
    {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file)))
        {
            return (ArrayList<T>) in.readObject();
        }
        catch (Exception e)
        {
            return new ArrayList<>();
        }
    }

    private static void save(String file, ArrayList<?> list)
    {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(list);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public static void saveRooms()
    {
        save("rooms.dat", rooms);
    }
    public static void saveCustomers()
    {
        save("customers.dat", customers);
    }
    public static void saveBookings()
    {
        save("bookings.dat", bookings);
    }

    public static Room findRoom(int no)
    {
        for (Room r : rooms) if (r.getRoomNo() == no) return r;
        return null;
    }

    public static Customer findCustomer(int id)
    {
        for (Customer c : customers) if (c.getCustomerId() == id) return c;
        return null;
    }

    public static int nextCustomerId()
    {
        int max = 0;
        for (Customer c : customers) max = Math.max(max, c.getCustomerId());
        return max + 1;
    }

    public static int nextBookingId()
    {
        int max = 0;
        for (Booking b : bookings) max = Math.max(max, b.getBookingId());
        return max + 1;
    }

    public static boolean isBooked(int roomNo, LocalDate in, LocalDate out)
    {
        for (Booking b : bookings)
        {
            if (!b.isCancelled() && b.getRoomNo() == roomNo
                    && in.isBefore(b.getCheckOut()) && out.isAfter(b.getCheckIn())) {
                return true;
            }
        }
        return false;
    }

    public static boolean roomHasActiveBookings(int roomNo)
    {
        for (Booking b : bookings)
        {
            if (!b.isCancelled() && b.getRoomNo() == roomNo && b.getCheckOut().isAfter(LocalDate.now())) return true;
        }
        return false;
    }

    public static boolean customerHasActiveBookings(int id)
    {
        for (Booking b : bookings)
        {
            if (!b.isCancelled() && b.getCustomerId() == id && b.getCheckOut().isAfter(LocalDate.now())) return true;
        }
        return false;
    }

    public static boolean roomOccupiedToday(int roomNo)
    {
        LocalDate today = LocalDate.now();
        for (Booking b : bookings) if (b.getRoomNo() == roomNo && b.occupies(today)) return true;
        return false;
    }
}
