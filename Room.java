import java.io.Serializable;
public class Room implements Serializable 
{

    private int roomNumber;
    private RoomType roomType;
    private double price;
    private boolean available;

    public Room(int roomNumber, RoomType roomType, double price) 
    {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.available = true;
    }

    public int getRoomNumber() 
    {
        return roomNumber;
    }

    public RoomType getRoomType() 
    {
        return roomType;
    }

    public double getPrice() 
    {
        return price;
    }

    public boolean isAvailable() // also a getter method.check the room is available or not
    {
        return available;
    }

    public void setAvailable(boolean available) //setter method.changes room's availability
    {
        this.available = available;
    }
} 

//stores information about each hotel room