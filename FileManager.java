import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class FileManager 
{

    // Save data to file
    public static void saveData(String fileName, Object data) 
    {

        try 
        {
            FileOutputStream file = new FileOutputStream(fileName);
            ObjectOutputStream output = new ObjectOutputStream(file);

            output.writeObject(data);

            output.close();
            file.close();

        } 
        catch (Exception e) 
        {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    // Load data from a file
    public static Object loadData(String fileName) 
    {

        try 
        {
            FileInputStream file = new FileInputStream(fileName);
            ObjectInputStream input = new ObjectInputStream(file);

            Object data = input.readObject();

            input.close();
            file.close();

            return data;

        } 
        catch (Exception e) 
        {
            return new ArrayList<>();
        }
    }
}

//saving and loading the data