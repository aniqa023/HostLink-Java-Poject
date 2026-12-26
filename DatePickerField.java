package hostlink;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DatePickerField extends JPanel {
    private static final long serialVersionUID = 1L;
    private JTextField dateField;
    private Date selectedDate;
    private SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");

    public DatePickerField() {
        setLayout(new BorderLayout(5, 0));
        selectedDate = new Date();
        dateField = new JTextField(formatter.format(selectedDate), 10);
        dateField.setEditable(false);
        JButton chooseButton = new JButton("Choose Date");
        add(dateField, BorderLayout.CENTER);
        add(chooseButton, BorderLayout.EAST);
        chooseButton.addActionListener(new ChooseDateHandler());
    }

    public Date getDate() {
        return selectedDate;
    }

    private class ChooseDateHandler implements ActionListener {
        public void actionPerformed(ActionEvent event) {
            Calendar current = Calendar.getInstance();
            String[] days = new String[31];
            String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
            String[] years = new String[8];
            for (int i = 0; i < days.length; i++) days[i] = String.valueOf(i + 1);
            for (int i = 0; i < years.length; i++) years[i] = String.valueOf(current.get(Calendar.YEAR) - 2 + i);

            JComboBox<String> dayBox = new JComboBox<String>(days);
            JComboBox<String> monthBox = new JComboBox<String>(months);
            JComboBox<String> yearBox = new JComboBox<String>(years);
            dayBox.setSelectedItem(String.valueOf(current.get(Calendar.DAY_OF_MONTH)));
            monthBox.setSelectedIndex(current.get(Calendar.MONTH));
            yearBox.setSelectedItem(String.valueOf(current.get(Calendar.YEAR)));

            JPanel pickerPanel = new JPanel(new GridLayout(2, 3, 6, 6));
            pickerPanel.add(new JLabel("Day"));
            pickerPanel.add(new JLabel("Month"));
            pickerPanel.add(new JLabel("Year"));
            pickerPanel.add(dayBox);
            pickerPanel.add(monthBox);
            pickerPanel.add(yearBox);

            int answer = JOptionPane.showConfirmDialog(DatePickerField.this, pickerPanel,
                "Select Date", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer == JOptionPane.OK_OPTION) {
                try {
                    Calendar chosen = Calendar.getInstance();
                    chosen.setLenient(false);
                    chosen.set(Integer.parseInt((String) yearBox.getSelectedItem()),
                        monthBox.getSelectedIndex(), Integer.parseInt((String) dayBox.getSelectedItem()), 0, 0, 0);
                    chosen.set(Calendar.MILLISECOND, 0);
                    selectedDate = chosen.getTime();
                    dateField.setText(formatter.format(selectedDate));
                } catch (IllegalArgumentException exception) {
                    JOptionPane.showMessageDialog(DatePickerField.this,
                        "That date does not exist. Please choose a valid date.");
                }
            }
        }
    }
}