import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class RoomPanel extends BasePanel
{

    private final JTextField txtNo = new JTextField();
    private final JComboBox<RoomType> cmbType = new JComboBox<>(RoomType.values());
    private final JTextField txtPrice = new JTextField();
    private final DefaultTableModel model = Theme.model("Room No", "Type", "Price / Night", "Status Today");
    private final JTable table = Theme.table(model);

    public RoomPanel()
    {
        super("Rooms");
        addRow("Room No", txtNo);
        addRow("Room Type", cmbType);
        addRow("Price per Night", txtPrice);

        JButton add = Theme.button("Add Room", Theme.NAVY);
        JButton del = Theme.button("Delete Selected", Theme.DANGER);
        add.addActionListener(e -> addRoom());
        del.addActionListener(e -> deleteRoom());
        addButtons(add, del);
        setTable(table);
        refresh();
    }

    private void addRoom()
    {
        int no;
        double price;
        try {
            no = Integer.parseInt(txtNo.getText().trim());
            price = Double.parseDouble(txtPrice.getText().trim());
        }
        catch (NumberFormatException ex)
        {
            warn("Room No and Price must be valid numbers.");
            return;
        }
        if (no <= 0 || price <= 0) {
            warn("Room No and Price must be greater than zero.");
            return;
        }
        if (DataStore.findRoom(no) != null) {
            warn("Room " + no + " already exists.");
            return;
        }
        DataStore.rooms.add(new Room(no, (RoomType) cmbType.getSelectedItem(), price));
        DataStore.saveRooms();
        txtNo.setText("");
        txtPrice.setText("");
        refresh();
    }

    private void deleteRoom()
    {
        int row = table.getSelectedRow();
        if (row < 0) {
            warn("Select a room first.");
            return;
        }
        int no = (Integer) model.getValueAt(row, 0);
        if (DataStore.roomHasActiveBookings(no)) {
            warn("Room " + no + " has active bookings. Cancel them first.");
            return;
        }
        if (confirm("Delete room " + no + "?")) {
            DataStore.rooms.remove(DataStore.findRoom(no));
            DataStore.saveRooms();
            refresh();
        }
    }

    @Override
    public void refresh()
    {
        model.setRowCount(0);
        for (Room r : DataStore.rooms)
        {
            model.addRow(new Object[]{r.getRoomNo(), r.getRoomType(),
                    String.format("%,.2f", r.getPrice()),
                    DataStore.roomOccupiedToday(r.getRoomNo()) ? "Occupied" : "Available"});
        }
    }
}
