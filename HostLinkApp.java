package hostlink;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class HostLinkApp extends JFrame {
    private static final long serialVersionUID = 1L;
    private CustomerForm customerForm;
    private RoomForm roomForm;
    private BookingForm bookingForm;
    private JTabbedPane tabs;

    public HostLinkApp() {
        super("HostLink: Smart Accommodation Solution");
        customerForm = new CustomerForm();
        roomForm = new RoomForm();
        bookingForm = new BookingForm();
        tabs = new JTabbedPane();
        tabs.addTab("Customer Management", customerForm);
        tabs.addTab("Room Management", roomForm);
        tabs.addTab("Booking Management", bookingForm);

        setJMenuBar(createMenuBar());
        add(createHeader(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        tabs.addChangeListener(new TabChangeHandler());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(28, 43, 64));
        JLabel title = new JLabel("  HOSTLINK");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Smart Accommodation Solution   ");
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(title, BorderLayout.WEST);
        panel.add(subtitle, BorderLayout.EAST);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        return panel;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Navigate");
        JMenuItem customers = new JMenuItem("Customer Management");
        JMenuItem rooms = new JMenuItem("Room Management");
        JMenuItem bookings = new JMenuItem("Booking Management");
        JMenuItem exit = new JMenuItem("Exit");
        customers.addActionListener(new ShowCustomerHandler());
        rooms.addActionListener(new ShowRoomHandler());
        bookings.addActionListener(new ShowBookingHandler());
        exit.addActionListener(new ExitHandler());
        menu.add(customers); menu.add(rooms); menu.add(bookings);
        menu.addSeparator(); menu.add(exit);
        menuBar.add(menu);
        return menuBar;
    }

    private void refreshForms() {
        customerForm.refreshData();
        roomForm.refreshData();
        bookingForm.refreshChoices();
        bookingForm.refreshData();
    }

    private class TabChangeHandler implements ChangeListener {
        public void stateChanged(ChangeEvent event) { refreshForms(); }
    }

    private class ShowCustomerHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) { tabs.setSelectedIndex(0); }
    }
    private class ShowRoomHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) { tabs.setSelectedIndex(1); }
    }
    private class ShowBookingHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) { tabs.setSelectedIndex(2); }
    }
    private class ExitHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) { dispose(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                HostLinkApp app = new HostLinkApp();
                app.setVisible(true);
            }
        });
    }
}