import java.io.Serializable;

public class Guest implements Serializable 
{

    private String customerId;
    private String name;
    private String phone;

    public Guest(String customerId, String name, String phone) 
    {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
    }

    public String getCustomerId() 
    {
        return customerId;
    }

    public String getName() 
    {
        return name;
    }

    public String getPhone() 
    {
        return phone;
    }
}   

// stores the information of a hotel guest.