import java.io.Serializable;
import java.util.Date;

public class Booking implements Serializable
{
    private String bookingId;
    private Guest guest;
    private Room room;
    private String status;
    private Date checkInDate;
    private Date checkOutDate;
    private double foodBill;

    public Booking(String bookingId, Guest guest, Room room,Date checkInDate, Date checkOutDate)
    {
        this.bookingId = bookingId;
        this.guest = guest;
        this.room = room;
        this.status = "RESERVED";
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.foodBill = 0.0;
    }

    public String getBookingId()
    {
        return bookingId;
    }

    public Guest getGuest()
    {
        return guest;
    }

    public Room getRoom()
    {
        return room;
    }

    public String getStatus()
    {
        if (status == null)
        {
            return "RESERVED";
        }

        return status;
    }

    public Date getCheckInDate()
    {
        return checkInDate;
    }

    public Date getCheckOutDate()
    {
        return checkOutDate;
    }

    public double getFoodBill()
    {
        return foodBill;
    }

    public void setFoodBill(double foodBill)
    {
        this.foodBill = foodBill;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public void setRoom(Room room)
    {
        this.room = room;
    }

    public void setCheckInDate(Date checkInDate)
    {
        this.checkInDate = checkInDate;
    }

    public void setCheckOutDate(Date checkOutDate)
    {
        this.checkOutDate = checkOutDate;
    }
}