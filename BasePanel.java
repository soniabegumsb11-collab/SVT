import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Common layout: heading + form card on top, table below. */
public abstract class BasePanel extends JPanel {

    protected final JPanel form = new JPanel(new GridBagLayout());
    private int row = 0;

    protected BasePanel(String heading) {
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(Theme.title(heading), BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
    }

    protected void addRow(String label, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row++;
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        JLabel l = new JLabel(label);
        l.setFont(Theme.BOLD);
        l.setForeground(Theme.NAVY);
        form.add(l, g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        Theme.field(c);
        form.add(c, g);
    }

    protected void addButtons(JButton... buttons) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        for (JButton b : buttons) p.add(b);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = row++;
        g.gridx = 1;
        g.insets = new Insets(10, 5, 0, 5);
        g.anchor = GridBagConstraints.WEST;
        form.add(p, g);
    }

    protected void setTable(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, BorderLayout.CENTER);
    }

    protected void info(String m) {
        JOptionPane.showMessageDialog(this, m, "Hotel Management", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void warn(String m) {
        JOptionPane.showMessageDialog(this, m, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean confirm(String m) {
        return JOptionPane.showConfirmDialog(this, m, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Reload data from DataStore into the screen. */
    public abstract void refresh();
}
