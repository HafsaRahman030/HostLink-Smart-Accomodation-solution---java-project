import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class BookingManagementForm extends JPanel
{
    private JTextField bookingIdField;
    private JLabel guestLabel, roomLabel, statusLabel;
    private JComboBox<Integer> roomBox;
    private DatePicker checkIn, checkOut;

    private Booking selectedBooking;

    public BookingManagementForm()
    {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 245, 235));
        setBorder(BorderFactory.createEmptyBorder(25, 60, 25, 60));

        JLabel title = new JLabel("BOOKING MANAGEMENT", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 75, 55));

        JPanel searchPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        searchPanel.setBackground(new Color(248, 245, 235));

        bookingIdField = new JTextField();

        JButton searchButton = new JButton("Search Booking");
        searchButton.addActionListener(e -> searchBooking());

        searchPanel.add(new JLabel("Enter Booking ID:"));
        searchPanel.add(bookingIdField);
        searchPanel.add(searchButton);

        JPanel detailsPanel = new JPanel(new GridLayout(7, 2, 15, 15));
        detailsPanel.setBackground(new Color(248, 245, 235));

        guestLabel = new JLabel("-");
        roomLabel = new JLabel("-");
        statusLabel = new JLabel("-");

        roomBox = new JComboBox<>();

        checkIn = new DatePicker();
        checkOut = new DatePicker();
        
        detailsPanel.add(new JLabel("Guest Details:"));
        detailsPanel.add(guestLabel);

        detailsPanel.add(new JLabel("Current Room:"));
        detailsPanel.add(roomLabel);

        detailsPanel.add(new JLabel("Booking Status:"));
        detailsPanel.add(statusLabel);

        detailsPanel.add(new JLabel("New Room:"));
        detailsPanel.add(roomBox);

        detailsPanel.add(new JLabel("New Check-in Date:"));
        detailsPanel.add(checkIn);

        detailsPanel.add(new JLabel("New Check-out Date:"));
        detailsPanel.add(checkOut);

        JButton updateButton = new JButton("Update Booking");
        JButton checkInButton = new JButton("Check In");
        JButton cancelButton = new JButton("Cancel Booking");
        JButton checkOutButton = new JButton("Check Out");

        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        buttonPanel.setBackground(new Color(248, 245, 235));

        buttonPanel.add(updateButton);
        buttonPanel.add(checkInButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(checkOutButton);

        updateButton.addActionListener(e -> updateBooking());
        checkInButton.addActionListener(e -> checkInBooking());
        cancelButton.addActionListener(e -> cancelBooking());
        checkOutButton.addActionListener(e -> checkOutBooking());

        JPanel centerPanel = new JPanel(new BorderLayout(15, 20));
        centerPanel.setBackground(new Color(248, 245, 235));

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(detailsPanel, BorderLayout.CENTER);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(title, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void searchBooking()
    {
        String id = bookingIdField.getText().trim();

        selectedBooking = null;

        for (Booking booking : MainFrame.bookings)
        {
            if (booking.getBookingId().equalsIgnoreCase(id))
            {
                selectedBooking = booking;
                break;
            }
        }

        if (selectedBooking == null)
        {
            JOptionPane.showMessageDialog(this, "Booking not found.");
            clearDetails();
            return;
        }

        guestLabel.setText(
            selectedBooking.getGuest().getName() + " (" +
            selectedBooking.getGuest().getCustomerId() + ")"
        );

        roomLabel.setText(
            String.valueOf(selectedBooking.getRoom().getRoomNumber())
        );

        statusLabel.setText(selectedBooking.getStatus());

        checkIn.setDate(selectedBooking.getCheckInDate());
        checkOut.setDate(selectedBooking.getCheckOutDate());

        refreshRoomList();
    }

    private void refreshRoomList()
    {
        roomBox.removeAllItems();

        if (selectedBooking == null)
            return;

        for (Room room : MainFrame.rooms)
        {
            if (room.isAvailable() ||
                room == selectedBooking.getRoom())
            {
                roomBox.addItem(room.getRoomNumber());
            }
        }

        roomBox.setSelectedItem(
            selectedBooking.getRoom().getRoomNumber()
        );
    }

    private boolean isReservable()
    {
        if (selectedBooking == null)
        {
            JOptionPane.showMessageDialog(this, "Search for a booking first.");
            return false;
        }

        String status = selectedBooking.getStatus();

        if (!status.equals("RESERVED"))
        {
            JOptionPane.showMessageDialog(this,
                "Only reserved bookings can be updated.");
            return false;
        }

        return true;
    }

    private void updateBooking()
    {
        if (!isReservable())
            return;

        if (roomBox.getSelectedItem() == null)
            return;

        Date inDate = checkIn.getDate();
        Date outDate = checkOut.getDate();

        if (!outDate.after(inDate))
        {
            JOptionPane.showMessageDialog(this,
                "Check-out date must be after check-in date.");
            return;
        }

        int roomNumber = (Integer) roomBox.getSelectedItem();
        Room newRoom = null;

        for (Room room : MainFrame.rooms)
        {
            if (room.getRoomNumber() == roomNumber)
            {
                newRoom = room;
                break;
            }
        }

        if (newRoom == null || 
            (!newRoom.isAvailable() && newRoom != selectedBooking.getRoom()))
        {
            JOptionPane.showMessageDialog(this, "Selected room is unavailable.");
            refreshRoomList();
            return;
        }

        Room oldRoom = selectedBooking.getRoom();

        if (newRoom != oldRoom)
        {
            oldRoom.setAvailable(true);
            newRoom.setAvailable(false);
            selectedBooking.setRoom(newRoom);
        }

        selectedBooking.setCheckInDate(inDate);
        selectedBooking.setCheckOutDate(outDate);

        saveAll();
        refreshDetails();

        JOptionPane.showMessageDialog(this, "Booking updated successfully.");
    }

    private void checkInBooking()
    {
        if (selectedBooking == null)
        {
            JOptionPane.showMessageDialog(this, "Search for a booking first.");
            return;
        }

        if (!selectedBooking.getStatus().equals("RESERVED"))
        {
            JOptionPane.showMessageDialog(this,
                "This booking cannot be checked in.");
            return;
        }

        selectedBooking.setStatus("OCCUPIED");

        saveAll();
        refreshDetails();

        JOptionPane.showMessageDialog(this, "Guest checked in successfully.");
    }

    private void cancelBooking()
    {
        if (selectedBooking == null)
        {
            JOptionPane.showMessageDialog(this, "Search for a booking first.");
            return;
        }

        String status = selectedBooking.getStatus();

        if (!status.equals("RESERVED") && !status.equals("OCCUPIED"))
        {
            JOptionPane.showMessageDialog(this,
                "This booking cannot be cancelled.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel this booking?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION)
            return;

        selectedBooking.setStatus("CANCELLED");
        selectedBooking.getRoom().setAvailable(true);

        saveAll();
        refreshDetails();

        JOptionPane.showMessageDialog(this, "Booking cancelled successfully.");
    }

    private void checkOutBooking()
    {
        if (selectedBooking == null)
        {
            JOptionPane.showMessageDialog(this, "Search for a booking first.");
            return;
        }

        if (!selectedBooking.getStatus().equals("OCCUPIED"))
        {
            JOptionPane.showMessageDialog(this,
                "Guest must check in before checking out.");
            return;
        }

        selectedBooking.setStatus("CHECKED_OUT");
        selectedBooking.getRoom().setAvailable(true);

        saveAll();
        refreshDetails();

        JOptionPane.showMessageDialog(this, "Guest checked out successfully.");
    }

    private void refreshDetails()
    {
        guestLabel.setText(
            selectedBooking.getGuest().getName() + " (" +
            selectedBooking.getGuest().getCustomerId() + ")"
        );

        roomLabel.setText(
            String.valueOf(selectedBooking.getRoom().getRoomNumber())
        );

        statusLabel.setText(selectedBooking.getStatus());

        refreshRoomList();

        if (MainFrame.recordsForm != null)
            MainFrame.recordsForm.refreshRecords();
    }

    private void clearDetails()
    {
        guestLabel.setText("-");
        roomLabel.setText("-");
        statusLabel.setText("-");
        roomBox.removeAllItems();
    }

    private void saveAll()
    {
        FileManager.saveData("guests.ser", MainFrame.guests);
        FileManager.saveData("rooms.ser", MainFrame.rooms);
        FileManager.saveData("bookings.ser", MainFrame.bookings);
    }
}
