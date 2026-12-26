import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class MainFrame extends JFrame
{
    public static ArrayList<Guest> guests;
    public static ArrayList<Room> rooms;
    public static ArrayList<Booking> bookings;

    public static RecordsForm recordsForm;

    public MainFrame()
    {
        setTitle("HostLink - Smart Accommodation & Management Solution");
        setSize(1280, 880);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        Color darkGreen = new Color(30, 75, 55);
        Color cream = new Color(248, 245, 235);

        guests = (ArrayList<Guest>) FileManager.loadData("guests.ser");
        rooms = (ArrayList<Room>) FileManager.loadData("rooms.ser");
        bookings = (ArrayList<Booking>) FileManager.loadData("bookings.ser");

        if (rooms.isEmpty())
        {
            for (int i = 101; i <= 110; i++)
                rooms.add(new Room(i, RoomType.SINGLE, 5000));

            for (int i = 111; i <= 115; i++)
                rooms.add(new Room(i, RoomType.DOUBLE, 12000));

            for (int i = 116; i <= 120; i++)
                rooms.add(new Room(i, RoomType.SUITE, 20000));

            FileManager.saveData("rooms.ser", rooms);
        }

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(darkGreen);
        header.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 25));

        JLabel title = new JLabel("HOSTLINK");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Smart Accommodation & Management Solution");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(new Color(230, 235, 220));

        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Arial", Font.BOLD, 17));
        tabs.setBackground(cream);
        tabs.setForeground(darkGreen);

        // Booking subtabs
        JTabbedPane bookingTabs = new JTabbedPane();

        bookingTabs.addTab("Room Reservation", new BookingForm());
        bookingTabs.addTab("Booking Management", new BookingManagementForm());

        recordsForm = new RecordsForm();

        tabs.addTab("Booking", bookingTabs);
        tabs.addTab("Restaurant & Billing", new RestaurantForm());
        tabs.addTab("Records & History", recordsForm);

        add(tabs, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");

        exitItem.addActionListener(e ->
        {
            FileManager.saveData("guests.ser", guests);
            FileManager.saveData("rooms.ser", rooms);
            FileManager.saveData("bookings.ser", bookings);
            System.exit(0);
        });

        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }
}
