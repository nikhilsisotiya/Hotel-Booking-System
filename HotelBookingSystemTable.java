import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

class Room {
    private final int roomNumber;
    private final String roomType;
    private boolean isBooked;
    private String customerName;
    private String checkInDate;
    private String checkOutDate;

    public Room(int roomNumber, String roomType) {
        this.roomNumber = roomNumber;
        
        this.roomType = roomType;
        this.isBooked = false;
        this.customerName = "";
        this.checkInDate = "";
        this.checkOutDate = "";
    }

    public int getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public boolean isBooked() { return isBooked; }
    public String getCustomerName() { return customerName; }
    public String getCheckInDate() { return checkInDate; }
    public String getCheckOutDate() { return checkOutDate; }

    public void bookRoom(String customerName, String checkInDate, String checkOutDate) {
        this.isBooked = true;
        this.customerName = customerName;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
    }

    public void cancelBooking() {
        this.isBooked = false;
        this.customerName = "";
        this.checkInDate = "";
        this.checkOutDate = "";
    }
}

abstract class SimpleDocumentListener implements DocumentListener {
    public abstract void update();

    @Override
    public void insertUpdate(DocumentEvent e) { update(); }

    @Override
    public void removeUpdate(DocumentEvent e) { update(); }

    @Override
    public void changedUpdate(DocumentEvent e) { update(); }
}

public class HotelBookingSystemTable extends JFrame {
    private final ArrayList<Room> rooms = new ArrayList<>();
    private JTable roomTable;
    private DefaultTableModel tableModel;
    private final JTextField nameField = new JTextField(10);
    private final JTextField checkInField = new JTextField(10);
    private final JTextField checkOutField = new JTextField(10);
    private final JTextField searchField = new JTextField();
    private JComboBox<String> typeFilter;
    private JCheckBox availableOnly;

    public HotelBookingSystemTable() {
        setTitle("🏨 Hotel Booking System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLayout(new BorderLayout(10, 10));

        String[] types = {"Single", "Double", "Deluxe", "Suite"};
        for (int i = 1; i <= 1000; i++) {
            rooms.add(new Room(100 + i, types[i % types.length]));
        }

        String[] roomTypes = {"All", "Single", "Double", "Deluxe", "Suite"};
        typeFilter = new JComboBox<>(roomTypes);
        availableOnly = new JCheckBox("Only Available");

        JPanel filterPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("🔍 Filter Rooms"));
        filterPanel.add(searchField);
        filterPanel.add(typeFilter);
        filterPanel.add(availableOnly);
        add(filterPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
            new Object[]{"Room Number", "Room Type", "Status", "Customer Name", "Check-in", "Check-out"}, 0);
        roomTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(roomTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bookingPanel = new JPanel();
        bookingPanel.setBorder(BorderFactory.createTitledBorder("📝 Manage Booking"));
        bookingPanel.add(new JLabel("Customer Name:"));
        bookingPanel.add(nameField);
        bookingPanel.add(new JLabel("Check-in (dd-MM-yyyy):"));
        bookingPanel.add(checkInField);
        bookingPanel.add(new JLabel("Check-out (dd-MM-yyyy):"));
        bookingPanel.add(checkOutField);

        JButton bookButton = new JButton("Book Room");
        JButton cancelButton = new JButton("Cancel Booking");
        bookingPanel.add(bookButton);
        bookingPanel.add(cancelButton);

        add(bookingPanel, BorderLayout.SOUTH);

        roomTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = (String) table.getModel().getValueAt(row, 2);
                c.setForeground(status.equals("Booked") ? Color.RED : new Color(0, 128, 0));
                return c;
            }
        });

        updateTable();

        bookButton.addActionListener(e -> bookRoom());
        cancelButton.addActionListener(e -> cancelBooking());

        searchField.getDocument().addDocumentListener(new SimpleDocumentListener() {
            public void update() { updateTable(); }
        });

        typeFilter.addActionListener(e -> updateTable());
        availableOnly.addActionListener(e -> updateTable());
    }

    private void updateTable() {
        String search = searchField.getText().trim();
        String type = (String) typeFilter.getSelectedItem();
        boolean onlyAvailable = availableOnly.isSelected();

        tableModel.setRowCount(0);

        for (Room r : rooms) {
            if (!search.isEmpty() && !String.valueOf(r.getRoomNumber()).contains(search)) continue;
            if (!type.equals("All") && !r.getRoomType().equalsIgnoreCase(type)) continue;
            if (onlyAvailable && r.isBooked()) continue;

            tableModel.addRow(new Object[]{
                r.getRoomNumber(),
                r.getRoomType(),
                r.isBooked() ? "Booked" : "Available",
                r.getCustomerName(),
                r.getCheckInDate(),
                r.getCheckOutDate()
            });
        }
    }

    private boolean validateDateFormat(String dateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        sdf.setLenient(false);
        try {
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private void bookRoom() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room to book.");
            return;
        }

        String customerName = nameField.getText().trim();
        String checkIn = checkInField.getText().trim();
        String checkOut = checkOutField.getText().trim();

        if (customerName.isEmpty() || checkIn.isEmpty() || checkOut.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all booking details.");
            return;
        }

        if (!validateDateFormat(checkIn) || !validateDateFormat(checkOut)) {
            JOptionPane.showMessageDialog(this, "Please enter dates in dd-MM-yyyy format.");
            return;
        }

        int roomNumber = (int) tableModel.getValueAt(selectedRow, 0);

        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                if (r.isBooked()) {
                    JOptionPane.showMessageDialog(this, "Room already booked.");
                } else {
                    r.bookRoom(customerName, checkIn, checkOut);
                    JOptionPane.showMessageDialog(this, "Room booked successfully!");
                    nameField.setText("");
                    checkInField.setText("");
                    checkOutField.setText("");
                }
                break;
            }
        }

        updateTable();
    }

    private void cancelBooking() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room to cancel.");
            return;
        }

        int roomNumber = (int) tableModel.getValueAt(selectedRow, 0);

        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                if (!r.isBooked()) {
                    JOptionPane.showMessageDialog(this, "This room is not booked.");
                } else {
                    r.cancelBooking();
                    JOptionPane.showMessageDialog(this, "Booking cancelled successfully.");
                }
                break;
            }
        }

        updateTable();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HotelBookingSystemTable().setVisible(true));
    }
}