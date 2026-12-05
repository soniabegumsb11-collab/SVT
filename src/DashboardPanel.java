import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDate;

public class DashboardPanel extends BasePanel
{

    private final JLabel lblRooms = new JLabel();
    private final JLabel lblFree = new JLabel();
    private final JLabel lblGuests = new JLabel();
    private final JLabel lblBookings = new JLabel();
    private final JLabel lblRevenue = new JLabel();

    public DashboardPanel()
    {
        super("Dashboard");
        remove(getComponent(0));
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        top.add(Theme.title("Dashboard"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 18, 18));
        grid.setOpaque(false);
        grid.add(card("Total Rooms", lblRooms, Theme.NAVY));
        grid.add(card("Available Today", lblFree, Theme.SUCCESS));
        grid.add(card("Registered Guests", lblGuests, Theme.GOLD));
        grid.add(card("Active Bookings", lblBookings, Theme.NAVY));
        grid.add(card("Total Revenue (BDT)", lblRevenue, Theme.GOLD));
        top.add(grid, BorderLayout.CENTER);
        add(top, BorderLayout.CENTER);
    }

    private JPanel card(String caption, JLabel value, Color accent)
    {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, accent),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)));
        JLabel c = new JLabel(caption);
        c.setFont(Theme.BOLD);
        c.setForeground(Color.GRAY);
        value.setFont(Theme.TITLE.deriveFont(34f));
        value.setForeground(Theme.NAVY);
        p.add(c, BorderLayout.NORTH);
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void refresh()
    {
        int free = 0;
        for (Room r : DataStore.rooms) if (!DataStore.roomOccupiedToday(r.getRoomNo())) free++;
        int active = 0;
        double revenue = 0;
        LocalDate today = LocalDate.now();
        for (Booking b : DataStore.bookings) {
            if (b.isCancelled()) continue;
            revenue += b.total();
            if (b.getCheckOut().isAfter(today)) active++;
        }
        lblRooms.setText(String.valueOf(DataStore.rooms.size()));
        lblFree.setText(String.valueOf(free));
        lblGuests.setText(String.valueOf(DataStore.customers.size()));
        lblBookings.setText(String.valueOf(active));
        lblRevenue.setText(String.format("%,.2f", revenue));
    }
}
