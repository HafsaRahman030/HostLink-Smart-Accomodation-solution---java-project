import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RestaurantForm extends JPanel
{
    private JComboBox<String> bookingBox;
    private JComboBox<String> mealBox;

    private JPanel foodPanel;
    private JCheckBox[] foodChoices;

    private JLabel roomChargeLabel;
    private JLabel foodBillLabel;
    private JLabel totalLabel;

    public RestaurantForm()
    {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 245, 235));
        setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        JLabel title = new JLabel("Restaurant & Billing",JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(30, 75, 55));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 12, 10));
        formPanel.setBackground(new Color(248, 245, 235));

        bookingBox = new JComboBox<>();
        mealBox = new JComboBox<>(new String[]
        {
            "Breakfast", "Lunch", "Dinner"
        });

        JButton refreshButton = new JButton("Refresh Bookings");

        JPanel bookingPanel = new JPanel(new BorderLayout(10, 0));
        bookingPanel.add(bookingBox, BorderLayout.CENTER);
        bookingPanel.add(refreshButton, BorderLayout.EAST);

        foodPanel = new JPanel(new GridLayout(0, 3,10,8));
        foodPanel.setBackground(new Color(248, 245, 235));

        JButton addButton = new JButton("Add Selected Food");

        roomChargeLabel = new JLabel("Room Charge: 0 BDT");
        foodBillLabel = new JLabel("Food Bill: 0 BDT");
        totalLabel = new JLabel("Grand Total: 0 BDT");

        totalLabel.setFont(new Font("Arial", Font.BOLD, 20));
        totalLabel.setForeground(new Color(30, 75, 55));

        addField(formPanel, "Select Booking:", bookingPanel);
        addField(formPanel, "Select Meal:", mealBox);
        addField(formPanel, "Choose Food:", foodPanel);

        formPanel.add(addButton);
        formPanel.add(roomChargeLabel);
        formPanel.add(foodBillLabel);
        formPanel.add(totalLabel);

        loadBookings();
        updateFoodMenu();
        updateBillDetails();

        bookingBox.addActionListener(new BookingListener());
        mealBox.addActionListener(new MealListener());
        refreshButton.addActionListener(new RefreshListener());
        addButton.addActionListener(new AddButtonListener());

        add(title, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
    }

    private void addField(JPanel panel, String text, JComponent component)
    {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 15));

        panel.add(label);
        panel.add(component);
    }

    private void loadBookings()
    {
        bookingBox.removeAllItems();

        for (int i = 0; i < MainFrame.bookings.size(); i++)
        {
            bookingBox.addItem(MainFrame.bookings.get(i).getBookingId());
        }
    }

    private void updateFoodMenu()
    {
        foodPanel.removeAll();

        String[][] menu =
        {
            {
                "Toast and Eggs - 200",
                "Pancakes - 250",
                "Sandwich - 180",
                "Coffee - 150",
                "Tea - 80"
            },
            {
                "Chicken Rice - 350",
                "Burger - 250",
                "Pasta - 350",
                "Club Sandwich - 180"
            },
            {
                "Fried Rice - 300",
                "Grilled Chicken - 450",
                "Pizza - 650",
                "Pasta - 350"
            }
        };

        String[] selectedMenu = menu[mealBox.getSelectedIndex()];

        foodChoices = new JCheckBox[selectedMenu.length];

        for (int i = 0; i < selectedMenu.length; i++)
        {
            foodChoices[i] = new JCheckBox(selectedMenu[i]);
            foodChoices[i].setBackground(new Color(248, 245, 235));
            foodChoices[i].setFont(new Font("Arial", Font.PLAIN, 15));

            foodPanel.add(foodChoices[i]);
        }

        foodPanel.revalidate();
        foodPanel.repaint();
    }

    private void updateBillDetails()
    {
        int index = bookingBox.getSelectedIndex();

        if (index >= 0)
        {
            Booking booking = MainFrame.bookings.get(index);

            Date inDate = booking.getCheckInDate();
            Date outDate = booking.getCheckOutDate();

            try
            {
                SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");

                Date start = format.parse(format.format(inDate));
                Date end = format.parse(format.format(outDate));

                long nights = (end.getTime() - start.getTime()) / (24L * 60 * 60 * 1000);

                double roomCharge = booking.getRoom().getPrice() * nights;
                double foodBill = booking.getFoodBill();

                roomChargeLabel.setText("Room Charge: " + roomCharge + " BDT");
                foodBillLabel.setText("Food Bill: " + foodBill + " BDT");
                totalLabel.setText("Grand Total: " + (roomCharge + foodBill) + " BDT");
            }
            catch (Exception ex)
            {
                JOptionPane.showMessageDialog(this,"Error calculating room charge.");
            }
        }
        else
        {
            roomChargeLabel.setText("Room Charge: 0 BDT");
            foodBillLabel.setText("Food Bill: 0 BDT");
            totalLabel.setText("Grand Total: 0 BDT");
        }
    }

    private class BookingListener implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            updateBillDetails();
        }
    }

    private class MealListener implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            updateFoodMenu();
        }
    }

    private class RefreshListener implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            loadBookings();
            updateBillDetails();
        }
    }

    private class AddButtonListener implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            int index = bookingBox.getSelectedIndex();

            if (index == -1)
            {
                JOptionPane.showMessageDialog(RestaurantForm.this,"Please select a booking.");
                return;
            }

            double addedBill = 0;
            boolean selected = false;

            for (int i = 0; i < foodChoices.length; i++)
            {
                if (foodChoices[i].isSelected())
                {
                    selected = true;

                    String food = foodChoices[i].getText();

                    int price = Integer.parseInt(
                        food.substring(food.lastIndexOf("-") + 1).trim()
                    );

                    addedBill += price;
                    foodChoices[i].setSelected(false);
                }
            }

            if (!selected)
            {
                JOptionPane.showMessageDialog(RestaurantForm.this,"Please select at least one food item.");
                return;
            }

            Booking booking = MainFrame.bookings.get(index);

            booking.setFoodBill(booking.getFoodBill() + addedBill);

            FileManager.saveData("bookings.ser", MainFrame.bookings);

            updateBillDetails();

            JOptionPane.showMessageDialog(RestaurantForm.this,"Selected food added successfully!");
        }
    }
}
