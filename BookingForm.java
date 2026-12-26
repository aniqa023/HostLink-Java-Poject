package hostlink;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.Date;
import java.util.List;

public class BookingForm extends JPanel {
    private static final long serialVersionUID = 1L;
    private JComboBox<Customer> customerBox = new JComboBox<Customer>();
    private JComboBox<Room> roomBox = new JComboBox<Room>();
    private DefaultListModel<Service> serviceModel = new DefaultListModel<Service>();
    private JList<Service> serviceList = new JList<Service>(serviceModel);
    private DatePickerField checkInPicker = new DatePickerField();
    private DatePickerField checkOutPicker = new DatePickerField();
    private JRadioButton bookedButton = new JRadioButton("Reserve room", true);
    private JRadioButton occupiedButton = new JRadioButton("Check in now");
    private DefaultTableModel model;
    private JTable table;

    public BookingForm() {
        setLayout(new BorderLayout(8, 8));
        serviceList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        serviceList.setVisibleRowCount(3);
        refreshChoices();

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Create Booking"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 6, 3, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(form, gbc, row++, "Customer:", customerBox, 1.0);
        addRow(form, gbc, row++, "Room:", roomBox, 1.0);

        JScrollPane serviceScroll = new JScrollPane(serviceList);
        serviceScroll.setPreferredSize(new Dimension(260, 68));
        addRow(form, gbc, row++, "Food / Services (Ctrl/Shift):", serviceScroll, 1.0);

        addRow(form, gbc, row++, "Check-in Date:", checkInPicker, 1.0);
        addRow(form, gbc, row++, "Check-out Date:", checkOutPicker, 1.0);

        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(bookedButton);
        statusGroup.add(occupiedButton);
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statusPanel.add(bookedButton);
        statusPanel.add(occupiedButton);
        addRow(form, gbc, row++, "Initial Status:", statusPanel, 1.0);

        JButton createButton = new JButton("Create Booking");
        JButton checkInButton = new JButton("Check In");
        JButton checkoutButton = new JButton("Checkout & Bill");
        JButton cancelButton = new JButton("Cancel Booking");
        JButton refreshButton = new JButton("Refresh Choices");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        buttons.add(createButton);
        buttons.add(checkInButton);
        buttons.add(checkoutButton);
        buttons.add(cancelButton);
        buttons.add(refreshButton);

        model = new DefaultTableModel(new String[] {"Booking ID", "Customer ID", "Room", "Service",
            "Check-in", "Check-out", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new BorderLayout(0, 4));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        JScrollPane tableScroll = new JScrollPane(table);
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, tableScroll);
        splitPane.setResizeWeight(0.0);
        splitPane.setDividerLocation(275);
        splitPane.setOneTouchExpandable(true);

        add(splitPane, BorderLayout.CENTER);

        createButton.addActionListener(new CreateBookingHandler());
        checkInButton.addActionListener(new CheckInHandler());
        checkoutButton.addActionListener(new CheckoutHandler());
        cancelButton.addActionListener(new CancelBookingHandler());
        refreshButton.addActionListener(new RefreshHandler());
        refreshData();
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row,
                        String labelText, Component field, double fieldWeightX) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        panel.add(new JLabel(labelText), gbc);

        gbc.gridx = 1;
        gbc.weightx = fieldWeightX;
        panel.add(field, gbc);
    }

    public void refreshChoices() {
        customerBox.removeAllItems();
        for (Customer customer : DataStore.getCustomers()) customerBox.addItem(customer);
        roomBox.removeAllItems();
        for (Room room : DataStore.getRooms()) {
            if ("Available".equals(DataStore.getRoomAbility(room.getRoomNumber()))) roomBox.addItem(room);
        }
        serviceModel.clear();
        serviceModel.addElement(new Service("No Service", 0));
        serviceModel.addElement(new Service("Burger", 250));
        serviceModel.addElement(new Service("Pizza", 550));
        serviceModel.addElement(new Service("Tea", 150));
        serviceModel.addElement(new Service("Coffee", 250));
        serviceList.setSelectedIndex(0);
    }

    public void refreshData() {
        model.setRowCount(0);
        for (Booking b : DataStore.getBookings()) {
            model.addRow(new Object[] {b.getBookingId(), b.getCustomerId(), b.getRoomNumber(),
                b.getServiceName(), b.getCheckInDate(), b.getCheckOutDate(), b.getStatus()});
        }
    }

    private Booking selectedBooking() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a booking from the table first.");
            return null;
        }
        String id = model.getValueAt(row, 0).toString();
        for (Booking b : DataStore.getBookings()) {
            if (b.getBookingId().equals(id)) return b;
        }
        return null;
    }

    private class CreateBookingHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            Customer customer = (Customer) customerBox.getSelectedItem();
            Room room = (Room) roomBox.getSelectedItem();
            List<Service> selectedServices = serviceList.getSelectedValuesList();
            if (customer == null || room == null) {
                JOptionPane.showMessageDialog(BookingForm.this,
                    "Add at least one customer and one available room first.");
                return;
            }
            if (selectedServices.isEmpty()) {
                JOptionPane.showMessageDialog(BookingForm.this,
                    "Select at least one food/service item (or No Service).");
                return;
            }
            Date start = checkInPicker.getDate();
            Date end = checkOutPicker.getDate();
            if (!end.after(start)) {
                JOptionPane.showMessageDialog(BookingForm.this,
                    "Check-out date must be after check-in date.");
                return;
            }
            if (DataStore.findActiveBooking(room.getRoomNumber()) != null) {
                JOptionPane.showMessageDialog(BookingForm.this,
                    "This room already has an active booking.");
                return;
            }

            StringBuilder names = new StringBuilder();
            double totalServicePrice = 0;
            for (int i = 0; i < selectedServices.size(); i++) {
                Service s = selectedServices.get(i);
                if (selectedServices.size() > 1 && "No Service".equals(s.getServiceName())) {
                    continue;
                }
                if (names.length() > 0) names.append(", ");
                names.append(s.getServiceName());
                totalServicePrice += s.getPrice();
            }
            if (names.length() == 0) {
                names.append("No Service");
            }

            BookingStatus status = occupiedButton.isSelected() ? BookingStatus.OCCUPIED : BookingStatus.BOOKED;
            String id = "B" + System.currentTimeMillis();
            Booking booking = new Booking(id, customer.getCustomerId(), room.getRoomNumber(),
                names.toString(), totalServicePrice, new hostlink.Date(start),
                new hostlink.Date(end), status);
            DataStore.getBookings().add(booking);
            DataStore.saveBookings();
            refreshData();
            refreshChoices();
            JOptionPane.showMessageDialog(BookingForm.this, "Booking created successfully.");
        }
    }

    private class CheckInHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            Booking booking = selectedBooking();
            if (booking == null) return;
            if (booking.getStatus() != BookingStatus.BOOKED) {
                JOptionPane.showMessageDialog(BookingForm.this,
                    "Only a booked reservation can be checked in.");
                return;
            }
            booking.setStatus(BookingStatus.OCCUPIED);
            DataStore.saveBookings();
            refreshData();
            refreshChoices();
            JOptionPane.showMessageDialog(BookingForm.this, "Customer checked in. Room is now Occupied.");
        }
    }

    private class CheckoutHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            Booking booking = selectedBooking();
            if (booking == null) return;
            if (booking.getStatus() != BookingStatus.OCCUPIED) {
                JOptionPane.showMessageDialog(BookingForm.this,
                    "Check in the customer before checkout.");
                return;
            }
            Room room = DataStore.findRoom(booking.getRoomNumber());
            long difference = booking.getCheckOutDate().toUtilDate().getTime()
                - booking.getCheckInDate().toUtilDate().getTime();
            long nights = difference / (24L * 60L * 60L * 1000L);
            if (nights < 1) nights = 1;
            double roomCharge = room == null ? 0 : room.getPricePerNight() * nights;
            double total = roomCharge + booking.getServicePrice();
            booking.setStatus(BookingStatus.CHECKED_OUT);
            DataStore.saveBookings();
            refreshData();
            refreshChoices();
            JOptionPane.showMessageDialog(BookingForm.this,
                "CHECKOUT BILL\nRoom: " + booking.getRoomNumber() +
                "\nNights: " + nights + "\nRoom charge: BDT " + String.format("%.2f", roomCharge) +
                "\nService: " + booking.getServiceName() + " (BDT " + String.format("%.2f", booking.getServicePrice()) + ")" +
                "\nTotal: BDT " + String.format("%.2f", total));
        }
    }

    private class CancelBookingHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            Booking booking = selectedBooking();
            if (booking == null) return;
            if (booking.getStatus() == BookingStatus.CHECKED_OUT || booking.getStatus() == BookingStatus.CANCELLED) {
                JOptionPane.showMessageDialog(BookingForm.this, "This booking is already closed.");
                return;
            }
            booking.setStatus(BookingStatus.CANCELLED);
            DataStore.saveBookings();
            refreshData();
            refreshChoices();
            JOptionPane.showMessageDialog(BookingForm.this, "Booking cancelled. Room is now Available.");
        }
    }

    private class RefreshHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) { refreshChoices(); refreshData(); }
    }
}