import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class BookingPanel extends BasePanel
{

    private final JTextField txtId = new JTextField();
    private final JComboBox<String> cmbRoom = new JComboBox<>();
    private final JComboBox<String> cmbGuest = new JComboBox<>();
    private final JTextField txtIn = new JTextField();
    private final JTextField txtOut = new JTextField();
    private final DefaultTableModel model = Theme.model(
            "ID", "Room", "Guest", "Check-in", "Check-out", "Nights", "Total (BDT)", "Status");
    private final JTable table = Theme.table(model);
    private final BookingService service = new BookingService(new DataStoreRepository());

    public BookingPanel()
    {
        super("Bookings");
        txtId.setEditable(false);
        addRow("Booking ID (auto)", txtId);
        addRow("Room", cmbRoom);
        addRow("Guest", cmbGuest);
        addRow("Check-in (yyyy-MM-dd)", txtIn);
        addRow("Check-out (yyyy-MM-dd)", txtOut);

        JButton book = Theme.button("Book Room", Theme.NAVY);
        JButton cancel = Theme.button("Cancel Booking", Theme.DANGER);
        book.addActionListener(e -> book());
        cancel.addActionListener(e -> cancelBooking());
        addButtons(book, cancel);
        setTable(table);
        refresh();
    }

    private static int leadingNumber(Object item)
    {
        return Integer.parseInt(((String) item).split(" \\| ")[0]);
    }

    private void book()
    {
        if (cmbRoom.getSelectedItem() == null || cmbGuest.getSelectedItem() == null) {
            warn("Add at least one room and one guest first.");
            return;
        }
        LocalDate in;
        LocalDate out;
        try {
            in = LocalDate.parse(txtIn.getText().trim());
            out = LocalDate.parse(txtOut.getText().trim());
        } catch (DateTimeParseException ex) {
            warn("Dates must look like 2026-12-25.");
            return;
        }
        try {
            Booking b = service.book(leadingNumber(cmbRoom.getSelectedItem()),
                    leadingNumber(cmbGuest.getSelectedItem()), in, out);
            info(String.format("Booking #%d confirmed.%n%d night(s) - total %,.2f BDT",
                    b.getBookingId(), b.nights(), b.total()));
            txtIn.setText("");
            txtOut.setText("");
            refresh();
        } catch (IllegalArgumentException ex) {
            warn(ex.getMessage());
        }
    }

    private void cancelBooking()
    {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Select a booking first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        for (Booking b : DataStore.bookings) {
            if (b.getBookingId() == id) {
                if (b.isCancelled()) {
                    warn("This booking is already cancelled.");
                } else if (confirm("Cancel booking #" + id + "?")) {
                    b.cancel();
                    DataStore.saveBookings();
                    refresh();
                }
                return;
            }
        }
    }

    @Override
    public void refresh()
    {
        txtId.setText(String.valueOf(DataStore.nextBookingId()));
        cmbRoom.removeAllItems();
        for (Room r : DataStore.rooms) {
            cmbRoom.addItem(r.getRoomNo() + " | " + r.getRoomType() + " | " + String.format("%,.2f", r.getPrice()));
        }
        cmbGuest.removeAllItems();
        for (Customer c : DataStore.customers) {
            cmbGuest.addItem(c.getCustomerId() + " | " + c.getName());
        }
        model.setRowCount(0);
        for (Booking b : DataStore.bookings)
        {
            Customer c = DataStore.findCustomer(b.getCustomerId());
            model.addRow(new Object[]{b.getBookingId(), b.getRoomNo(),
                    c == null ? "(deleted)" : c.getName(),
                    b.getCheckIn(), b.getCheckOut(), b.nights(),
                    String.format("%,.2f", b.total()), b.status()});
        }
    }
}
