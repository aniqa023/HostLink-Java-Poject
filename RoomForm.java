package hostlink;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.*;
import java.util.Locale;

public class RoomForm extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTextField numberField = new JTextField(10);
    private JComboBox<String> typeBox = new JComboBox<String>(new String[] {"Single", "Double", "Suite"});
    private JTextField priceField = new JTextField(10);
    private DefaultTableModel model;
    private JTable table;
    private boolean updatingFromTable = false;

    public RoomForm() {
        setLayout(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Room Information"));
        form.add(new JLabel("Room Number:")); form.add(numberField);
        form.add(new JLabel("Room Type:")); form.add(typeBox);
        form.add(new JLabel("Price Per Night (BDT):")); form.add(priceField);

        JButton addButton = new JButton("Add Room");
        JButton updateButton = new JButton("Update Room");
        JButton deleteButton = new JButton("Delete Room");
        JPanel buttons = new JPanel();
        buttons.add(addButton); buttons.add(updateButton); buttons.add(deleteButton);

        model = new DefaultTableModel(new String[] {"Room Number", "Type", "Price / Night", "Room Ability"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER); top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        typeBox.addActionListener(new RoomTypeHandler());
        addButton.addActionListener(new AddRoomHandler());
        updateButton.addActionListener(new UpdateRoomHandler());
        deleteButton.addActionListener(new DeleteRoomHandler());
        table.getSelectionModel().addListSelectionListener(new RoomSelectionHandler());

        applyDefaultPriceForType();
        refreshData();
    }

    private double defaultPriceForType(String roomType) {
        if ("Double".equals(roomType)) return 3500.0;
        if ("Suite".equals(roomType)) return 6000.0;
        return 2000.0;
    }

    private void applyDefaultPriceForType() {
        String roomType = (String) typeBox.getSelectedItem();
        priceField.setText(String.format(Locale.US, "%.2f", defaultPriceForType(roomType)));
    }

    public void refreshData() {
        model.setRowCount(0);
        for (Room room : DataStore.getRooms()) {
            model.addRow(new Object[] {
                room.getRoomNumber(),
                room.getRoomType(),
                String.format(Locale.US, "%.2f", room.getPricePerNight()),
                DataStore.getRoomAbility(room.getRoomNumber())
            });
        }
    }

    private Room readRoom() {
        try {
            int number = Integer.parseInt(numberField.getText().trim());
            String rawPrice = priceField.getText().trim().replace(',', '.');
            double price = Double.parseDouble(rawPrice);
            if (number <= 0 || price <= 0) throw new NumberFormatException();
            return new Room(number, (String) typeBox.getSelectedItem(), price);
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive room number and price.");
            return null;
        }
    }

    private class RoomTypeHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            if (!updatingFromTable) {
                applyDefaultPriceForType();
            }
        }
    }

    private class RoomSelectionHandler implements ListSelectionListener {
        public void valueChanged(ListSelectionEvent event) {
            if (!event.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                updatingFromTable = true;
                numberField.setText(model.getValueAt(row, 0).toString());
                typeBox.setSelectedItem(model.getValueAt(row, 1).toString());
                priceField.setText(model.getValueAt(row, 2).toString());
                numberField.setEditable(false);
                updatingFromTable = false;
            }
        }
    }

    private class AddRoomHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            numberField.setEditable(true);
            Room room = readRoom();
            if (room == null) return;
            if (DataStore.findRoom(room.getRoomNumber()) != null) {
                JOptionPane.showMessageDialog(RoomForm.this, "Room number already exists.");
                return;
            }
            DataStore.getRooms().add(room);
            DataStore.saveRooms();
            refreshData();
            clearFields();
        }
    }

    private class UpdateRoomHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            Room room = readRoom();
            if (room == null) return;
            if (DataStore.findRoom(room.getRoomNumber()) == null) {
                JOptionPane.showMessageDialog(RoomForm.this, "Select an existing room.");
                return;
            }
            if (!"Available".equals(DataStore.getRoomAbility(room.getRoomNumber()))) {
                JOptionPane.showMessageDialog(RoomForm.this, "An active room cannot be edited.");
                return;
            }
            for (int i = 0; i < DataStore.getRooms().size(); i++) {
                if (DataStore.getRooms().get(i).getRoomNumber() == room.getRoomNumber()) {
                    DataStore.getRooms().set(i, room);
                    break;
                }
            }
            DataStore.saveRooms();
            refreshData();
            clearFields();
        }
    }

    private class DeleteRoomHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            try {
                int number = Integer.parseInt(numberField.getText().trim());
                if (!"Available".equals(DataStore.getRoomAbility(number))) {
                    JOptionPane.showMessageDialog(RoomForm.this, "An active room cannot be deleted.");
                    return;
                }
                Room room = DataStore.findRoom(number);
                if (room != null) {
                    DataStore.getRooms().remove(room);
                }
                DataStore.saveRooms();
                refreshData();
                clearFields();
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(RoomForm.this, "Select a room first.");
            }
        }
    }

    private void clearFields() {
        updatingFromTable = true;
        numberField.setText("");
        typeBox.setSelectedIndex(0);
        numberField.setEditable(true);
        table.clearSelection();
        updatingFromTable = false;
        applyDefaultPriceForType();
    }
}