import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;


public final class Theme
{

    public static final Color NAVY = new Color(0x1B2A41);
    public static final Color NAVY_DARK = new Color(0x121C2D);
    public static final Color GOLD = new Color(0xC9A227);
    public static final Color BG = new Color(0xF4F6F9);
    public static final Color TEXT = new Color(0x2B2F36);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color SUCCESS = new Color(0x2E8B57);
    public static final Color BORDER = new Color(0xDDE2E8);

    public static final Font BASE = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 24);

    private Theme() { }

    public static JButton button(String text, Color bg)
    {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(BOLD);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel title(String text)
    {
        JLabel l = new JLabel(text);
        l.setFont(TITLE);
        l.setForeground(NAVY);
        return l;
    }

    public static void field(JComponent c)
    {
        c.setFont(BASE);
        c.setPreferredSize(new Dimension(280, 32));
    }

    public static DefaultTableModel model(String... columns)
    {
        return new DefaultTableModel(columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int col)
            {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel m)
    {
        JTable t = new JTable(m);
        t.setRowHeight(30);
        t.setFont(BASE);
        t.setForeground(TEXT);
        t.setGridColor(BORDER);
        t.setSelectionBackground(new Color(0xF3E3A5));
        t.setSelectionForeground(TEXT);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setBackground(NAVY);
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(BOLD);
        t.getTableHeader().setReorderingAllowed(false);
        return t;
    }
}
