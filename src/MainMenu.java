import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainMenu extends JFrame
{

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, BasePanel> panels = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public MainMenu()
    {
        super("Grand Hotel Management System");
        setSize(1150, 720);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        panels.put("Dashboard", new DashboardPanel());
        panels.put("Rooms", new RoomPanel());
        panels.put("Guests", new CustomerPanel());
        panels.put("Bookings", new BookingPanel());

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Theme.NAVY_DARK);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 3, Theme.GOLD));

        JLabel brand = new JLabel("GRAND HOTEL");
        brand.setFont(Theme.TITLE);
        brand.setForeground(Theme.GOLD);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 22, 2, 10));
        JLabel sub = new JLabel("Management System");
        sub.setFont(Theme.BASE);
        sub.setForeground(Color.LIGHT_GRAY);
        sub.setBorder(BorderFactory.createEmptyBorder(0, 22, 28, 10));
        side.add(brand);
        side.add(sub);

        for (Map.Entry<String, BasePanel> en : panels.entrySet()) {
            String name = en.getKey();
            content.add(en.getValue(), name);
            JButton b = navButton(name);
            b.addActionListener(e -> show(name));
            navButtons.put(name, b);
            side.add(b);
        }

        side.add(Box.createVerticalGlue());
        JButton exit = navButton("Exit");
        exit.setBackground(Theme.NAVY_DARK);
        exit.addActionListener(e -> System.exit(0));
        side.add(exit);
        side.add(Box.createRigidArea(new Dimension(0, 14)));

        setLayout(new BorderLayout());
        add(side, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        show("Dashboard");
    }

    private JButton navButton(String text)
    {
        JButton b = Theme.button(text, Theme.NAVY_DARK);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 10));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        b.setPreferredSize(new Dimension(230, 50));
        return b;
    }

    private void show(String name)
    {
        panels.get(name).refresh();
        cards.show(content, name);
        for (Map.Entry<String, JButton> en : navButtons.entrySet()) {
            boolean active = en.getKey().equals(name);
            en.getValue().setBackground(active ? Theme.GOLD : Theme.NAVY_DARK);
            en.getValue().setForeground(active ? Theme.NAVY_DARK : Color.WHITE);
        }
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
