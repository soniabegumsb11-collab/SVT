import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class CustomerPanel extends BasePanel
{

    private final JTextField txtId = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JComboBox<Gender> cmbGender = new JComboBox<>(Gender.values());
    private final DefaultTableModel model = Theme.model("Guest ID", "Name", "Gender");
    private final JTable table = Theme.table(model);

    public CustomerPanel()
    {
        super("Guests");
        txtId.setEditable(false);
        addRow("Guest ID (auto)", txtId);
        addRow("Full Name", txtName);
        addRow("Gender", cmbGender);

        JButton add = Theme.button("Add Guest", Theme.NAVY);
        JButton del = Theme.button("Delete Selected", Theme.DANGER);
        add.addActionListener(e -> addCustomer());
        del.addActionListener(e -> deleteCustomer());
        addButtons(add, del);
        setTable(table);
        refresh();
    }

    private void addCustomer()
    {
        String name = txtName.getText().trim();
        if (name.isEmpty())
        {
            warn("Please enter the guest name.");
            return;
        }
        DataStore.customers.add(new Customer(DataStore.nextCustomerId(), name,
                (Gender) cmbGender.getSelectedItem()));
        DataStore.saveCustomers();
        txtName.setText("");
        refresh();
    }

    private void deleteCustomer()
    {
        int row = table.getSelectedRow();
        if (row < 0)
        {
            warn("Select a guest first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        if (DataStore.customerHasActiveBookings(id))
        {
            warn("This guest has active bookings. Cancel them first.");
            return;
        }
        if (confirm("Delete guest " + model.getValueAt(row, 1) + "?")) {
            DataStore.customers.remove(DataStore.findCustomer(id));
            DataStore.saveCustomers();
            refresh();
        }
    }

    @Override
    public void refresh()
    {
        txtId.setText(String.valueOf(DataStore.nextCustomerId()));
        model.setRowCount(0);
        for (Customer c : DataStore.customers)
        {
            model.addRow(new Object[]{c.getCustomerId(), c.getName(), c.getGender()});
        }
    }
}
