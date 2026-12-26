import java.awt.*;
import java.util.Date;
import javax.swing.*;

public class BookingForm extends JPanel
{
    private JTextField idField, nameField, phoneField;
    private JComboBox<Integer> roomBox;
    private JRadioButton single, doubleRoom, suite;
    private DatePicker checkIn, checkOut;

    public BookingForm()
    {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 245, 235));
        setBorder(BorderFactory.createEmptyBorder(25, 60, 25, 60));

        JLabel title = new JLabel("ROOM RESERVATION", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 75, 55));

        JPanel form = new JPanel(new GridLayout(9, 2, 15, 15));
        form.setBackground(new Color(248, 245, 235));

        idField = new JTextField();
        nameField = new JTextField();
        phoneField = new JTextField();

        single = new JRadioButton("Single - 5,000 BDT");
        doubleRoom = new JRadioButton("Double - 12,000 BDT");
        suite = new JRadioButton("Suite - 20,000 BDT");

        single.setBackground(new Color(248, 245, 235));
        doubleRoom.setBackground(new Color(248, 245, 235));
        suite.setBackground(new Color(248, 245, 235));

        ButtonGroup group = new ButtonGroup();
        group.add(single);
        group.add(doubleRoom);
        group.add(suite);

        JPanel typePanel = new JPanel();
        typePanel.setBackground(new Color(248, 245, 235));
        typePanel.add(single);
        typePanel.add(doubleRoom);
        typePanel.add(suite);

        roomBox = new JComboBox<>();

        checkIn = new DatePicker();
        checkOut = new DatePicker();

        form.add(new JLabel("Customer ID:"));
        form.add(idField);

        form.add(new JLabel("Guest Name:"));
        form.add(nameField);

        form.add(new JLabel("Phone Number:"));
        form.add(phoneField);

        form.add(new JLabel("Room Type:"));
        form.add(typePanel);

        form.add(new JLabel("Available Room:"));
        form.add(roomBox);

        form.add(new JLabel("Check-in Date:"));
        form.add(checkIn);

        form.add(new JLabel("Check-out Date:"));
        form.add(checkOut);

        JButton confirmButton = new JButton("Confirm Reservation");
        confirmButton.setBackground(new Color(30, 75, 55));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFont(new Font("Arial", Font.BOLD, 15));

        form.add(new JLabel(" "));
        form.add(confirmButton);

        single.addActionListener(e -> refreshRoomList());
        doubleRoom.addActionListener(e -> refreshRoomList());
        suite.addActionListener(e -> refreshRoomList());

        confirmButton.addActionListener(e -> addBooking());

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
    }

    private void refreshRoomList()
    {
        roomBox.removeAllItems();

        RoomType selectedType = null;

        if (single.isSelected())
            selectedType = RoomType.SINGLE;
        else if (doubleRoom.isSelected())
            selectedType = RoomType.DOUBLE;
        else if (suite.isSelected())
            selectedType = RoomType.SUITE;

        if (selectedType == null)
            return;

        for (Room room : MainFrame.rooms)
        {
            if (room.getRoomType() == selectedType && room.isAvailable())
            {
                roomBox.addItem(room.getRoomNumber());
            }
        }
    }

    private void addBooking()
    {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty())
        {
            JOptionPane.showMessageDialog(this, "Please fill in all guest details.");
            return;
        }

        if (roomBox.getSelectedItem() == null)
        {
            JOptionPane.showMessageDialog(this, "Please select an available room.");
            return;
        }

        Date inDate = checkIn.getDate();
        Date outDate = checkOut.getDate();

        if (!outDate.after(inDate))
        {
            JOptionPane.showMessageDialog(this,
                "Check-out date must be after check-in date.");
            return;
        }

        int roomNumber = (int) roomBox.getSelectedItem();
        Room selectedRoom = null;

        for (Room room : MainFrame.rooms)
        {
            if (room.getRoomNumber() == roomNumber)
            {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null || !selectedRoom.isAvailable())
        {
            JOptionPane.showMessageDialog(this, "This room is no longer available.");
            refreshRoomList();
            return;
        }

        Guest guest = new Guest(id, name, phone);

        Booking booking = new Booking(
            nextBookingId(), guest, selectedRoom, inDate, outDate
        );

        booking.setStatus("RESERVED");
        selectedRoom.setAvailable(false);

        MainFrame.guests.add(guest);
        MainFrame.bookings.add(booking);

        saveAll();

        if (MainFrame.recordsForm != null)
            MainFrame.recordsForm.refreshRecords();

        JOptionPane.showMessageDialog(this,
            "Reservation successful!\nBooking ID: " + booking.getBookingId());

        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        refreshRoomList();
    }

    private String nextBookingId()
    {
        int highest = 0;

        for (Booking booking : MainFrame.bookings)
        {
            try
            {
                int number = Integer.parseInt(
                    booking.getBookingId().replace("B", "")
                );

                if (number > highest)
                    highest = number;
            }
            catch (Exception e)
            {
                // Ignore IDs that do not follow the expected format.
            }
        }

        return "B" + (highest + 1);
    }

    private void saveAll()
    {
        FileManager.saveData("guests.ser", MainFrame.guests);
        FileManager.saveData("rooms.ser", MainFrame.rooms);
        FileManager.saveData("bookings.ser", MainFrame.bookings);
    }
}
