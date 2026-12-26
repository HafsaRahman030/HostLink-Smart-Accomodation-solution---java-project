import javax.swing.*;
import java.awt.*;
import java.util.Calendar;
import java.util.Date;

public class DatePicker extends JPanel
{
    private JButton dateButton;
    private JDialog calendarDialog;
    private JLabel monthLabel;
    private JPanel daysPanel;

    private Calendar calendar;
    private Date selectedDate;

    public DatePicker()
    {
        setLayout(new BorderLayout());

        calendar = Calendar.getInstance();
        selectedDate = calendar.getTime();

        dateButton = new JButton(getFormattedDate());
        dateButton.setFont(new Font("Arial", Font.PLAIN, 14));

        dateButton.addActionListener(e -> showCalendar());

        add(dateButton, BorderLayout.CENTER);
    }

    private String getFormattedDate()
    {
        java.text.SimpleDateFormat format =
                new java.text.SimpleDateFormat("dd-MM-yyyy");

        return format.format(selectedDate);
    }

    private void showCalendar()
    {
        calendar.setTime(selectedDate);

        Window window = SwingUtilities.getWindowAncestor(this);

        calendarDialog = new JDialog(
                window,
                "Select Date",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        calendarDialog.setSize(420, 400);
        calendarDialog.setLocationRelativeTo(this);
        calendarDialog.setLayout(new BorderLayout(10, 10));

        JPanel header = new JPanel(new BorderLayout());

        JButton previousButton = new JButton("<");
        JButton nextButton = new JButton(">");

        monthLabel = new JLabel("", JLabel.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 18));

        header.add(previousButton, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextButton, BorderLayout.EAST);

        daysPanel = new JPanel(new GridLayout(7, 7, 5, 5));

        daysPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JPanel bottomPanel = new JPanel();

        JButton selectButton = new JButton("Select");
        bottomPanel.add(selectButton);

        previousButton.addActionListener(e ->
        {
            calendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });

        nextButton.addActionListener(e ->
        {
            calendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });

        selectButton.addActionListener(e ->
        {
            dateButton.setText(getFormattedDate());
            calendarDialog.dispose();
        });

        calendarDialog.add(header, BorderLayout.NORTH);
        calendarDialog.add(daysPanel, BorderLayout.CENTER);
        calendarDialog.add(bottomPanel, BorderLayout.SOUTH);

        updateCalendar();

        calendarDialog.setVisible(true);
    }

    private void updateCalendar()
    {
        daysPanel.removeAll();

        java.text.SimpleDateFormat monthFormat =
                new java.text.SimpleDateFormat("MMMM yyyy");

        monthLabel.setText(monthFormat.format(calendar.getTime()));

        String[] weekDays =
        {
            "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
        };

        for (String day : weekDays)
        {
            JLabel label = new JLabel(day, JLabel.CENTER);
            label.setFont(new Font("Arial", Font.BOLD, 13));
            daysPanel.add(label);
        }

        Calendar temp = (Calendar) calendar.clone();

        temp.set(Calendar.DAY_OF_MONTH, 1);

        int firstDay = temp.get(Calendar.DAY_OF_WEEK);
        int totalDays = temp.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 1; i < firstDay; i++)
        {
            daysPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= totalDays; day++)
        {
            int selectedDay = day;

            JButton dayButton = new JButton(
                    String.valueOf(selectedDay)
            );

            dayButton.setFont(new Font("Arial", Font.PLAIN, 14));
            dayButton.setMargin(new Insets(2, 2, 2, 2));

            dayButton.addActionListener(e ->
            {
                calendar.set(Calendar.DAY_OF_MONTH, selectedDay);
                selectedDate = calendar.getTime();

                dateButton.setText(getFormattedDate());

                calendarDialog.dispose();
            });

            daysPanel.add(dayButton);
        }

        while (daysPanel.getComponentCount() < 49)
        {
            daysPanel.add(new JLabel(""));
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }

    public Date getDate()
    {
        return selectedDate;
    }

    public void setDate(Date date)
    {
        if (date != null)
        {
            selectedDate = date;
            calendar.setTime(date);
            dateButton.setText(getFormattedDate());
        }
    }
}
