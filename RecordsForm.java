import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RecordsForm extends JPanel
{
    private DefaultTableModel tableModel;

    public RecordsForm()
    {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 245, 235));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("BOOKING RECORDS & HISTORY", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 75, 55));

        String[] columns =
        {
            "Booking ID", "Customer ID", "Guest Name",
            "Room Number", "Room Type", "Check-in",
            "Check-out", "Room Charge", "Food Bill",
            "Grand Total", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0)
        {
            @Override
            public boolean isCellEditable(int row, int column)
            {
                return false;
            }
        };

        JTable recordsTable = new JTable(tableModel);
        recordsTable.setFont(new Font("Arial", Font.PLAIN, 14));
        recordsTable.setRowHeight(30);
        recordsTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14));
        recordsTable.getTableHeader().setBackground(
                new Color(30, 75, 55));
        recordsTable.getTableHeader().setForeground(Color.WHITE);
        recordsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JButton refreshButton = new JButton("Refresh Records");
        refreshButton.addActionListener(e -> refreshRecords());

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(recordsTable), BorderLayout.CENTER);
        add(refreshButton, BorderLayout.SOUTH);

        refreshRecords();
    }

    public void refreshRecords()
    {
        tableModel.setRowCount(0);

        SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");

        for (Booking booking : MainFrame.bookings)
        {
            Date in = booking.getCheckInDate();
            Date out = booking.getCheckOutDate();

            try
            {
                Date start = format.parse(format.format(in));
                Date end = format.parse(format.format(out));

                long nights = (end.getTime() - start.getTime())
                        / (24L * 60 * 60 * 1000);

                double roomCharge = booking.getRoom().getPrice() * nights;
                double foodBill = booking.getFoodBill();

                Object[] row =
                {
                    booking.getBookingId(),
                    booking.getGuest().getCustomerId(),
                    booking.getGuest().getName(),
                    booking.getRoom().getRoomNumber(),
                    booking.getRoom().getRoomType(),
                    format.format(in),
                    format.format(out),
                    roomCharge,
                    foodBill,
                    roomCharge + foodBill,
                    booking.getStatus()
                };

                tableModel.addRow(row);
            }
            catch (Exception e)
            {
                JOptionPane.showMessageDialog(this,
                        "Error loading booking records.");
            }
        }
    }
}
