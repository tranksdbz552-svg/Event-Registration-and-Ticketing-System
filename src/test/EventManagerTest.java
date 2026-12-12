package test;

import model.EventManager;
import model.Event;
import model.InvalidInputException;
import db.DatabaseManager;
import java.util.List;

public class EventManagerTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("--- Starting EventManager Tests ---");

        // Initialize the database first
        DatabaseManager.init();

        EventManager manager = new EventManager();

        // 1. Normal Test: Create a valid event
        try {
            manager.createEvent("Tech Summit", "2026-12-20", "150");
            pass("Successfully created a valid event");
        } catch (InvalidInputException e) {
            fail("Could not create valid event: " + e.getMessage());
        }

        // 2. Invalid Test: Blank Name
        try {
            manager.createEvent("   ", "2026-12-20", "150");
            fail("Blank name was allowed!");
        } catch (InvalidInputException e) {
            pass("Rejected blank name (" + e.getMessage() + ")");
        }

        // 3. Invalid Test: Bad Date
        try {
            manager.createEvent("Music Fest", "December 20", "100");
            fail("Bad date format was allowed!");
        } catch (InvalidInputException e) {
            pass("Rejected bad date (" + e.getMessage() + ")");
        }

        // 4. Invalid Test: Negative Capacity
        try {
            manager.createEvent("Art Expo", "2026-12-21", "-5");
            fail("Negative capacity was allowed!");
        } catch (InvalidInputException e) {
            pass("Rejected negative capacity (" + e.getMessage() + ")");
        }

        // 5. Invalid Test: Non-number Capacity
        try {
            manager.createEvent("Art Expo", "2026-12-21", "one hundred");
            fail("Letters for capacity were allowed!");
        } catch (InvalidInputException e) {
            pass("Rejected non-number capacity (" + e.getMessage() + ")");
        }

        // 6. List Test: Verify the data saved
        List<Event> events = manager.getAllEvents();
        if (!events.isEmpty()) {
            Event firstEvent = events.get(0);
            pass("Retrieved " + events.size() + " event(s) from DB.");
            System.out.println("   -> ID: " + firstEvent.getId() + " | Name: " + firstEvent.getName() + " | Capacity: " + firstEvent.getCapacity());

            // 7. Edit Test: Change the details but keep the same ID
            try {
                int originalId = firstEvent.getId();
                manager.editEvent(originalId, "Tech Summit (Updated)", "2026-12-22", "200");

                // Fetch again to verify the update
                List<Event> updatedEvents = manager.getAllEvents();
                Event updatedEvent = updatedEvents.get(0); // Assuming it's still the first

                if (updatedEvent.getId() == originalId && updatedEvent.getName().equals("Tech Summit (Updated)")) {
                    pass("Successfully edited event and kept the same ID (" + originalId + ")");
                } else {
                    fail("Edit failed to update data correctly.");
                }
            } catch (InvalidInputException e) {
                fail("Edit threw an unexpected exception: " + e.getMessage());
            }

            // 8. Invalid Edit Test: Try to edit with bad data
            try {
                manager.editEvent(firstEvent.getId(), "", "2026-12-22", "200");
                fail("Edit allowed a blank name!");
            } catch (InvalidInputException e) {
                pass("Rejected invalid edit (" + e.getMessage() + ")");
            }

        } else {
            fail("No events found in database after creation.");
        }

        System.out.println("\nEventManagerTest: " + passed + " passed, " + failed + " failed");
    }

    private static void pass(String message) {
        passed++;
        System.out.println("PASS: " + message);
    }

    private static void fail(String message) {
        failed++;
        System.out.println("FAIL: " + message);
    }
}
