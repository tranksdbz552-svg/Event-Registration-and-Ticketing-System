import model.Participant;
import model.Event;
import java.time.LocalDate;

public class ModelTest {
    public static void main(String[] args) {

        // testing participant information
        Participant p1 = new Participant("P01", "Paul Gabison");

        
        System.out.println("Participant ID: " + p1.getId());
        System.out.println("Participant Name: " + p1.getName());


        // testing event information
        Event e1 = new Event("E01", "School Event", LocalDate.of(2026, 12, 16), 2);

        System.out.println("Event ID: " + e1.getId());
        System.out.println("Event Name: " + e1.getName());
        System.out.println("Event Date: " + e1.getDate());
        System.out.println("Capacity: " + e1.getCapacity());
    }
}
