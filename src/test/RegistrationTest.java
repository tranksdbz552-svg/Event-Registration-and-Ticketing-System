package test;

import db.DatabaseManager;
import model.EventManager;
import model.InvalidInputException;

public class RegistrationTest {
    public static void main(String[] args) {
        System.out.println("--- Starting Registration & Capacity Tests ---");

        DatabaseManager.init();
        EventManager manager = new EventManager();

        // Use a unique name so we don't conflict with previous test runs
        String testEventName = "Capacity Test " + System.currentTimeMillis();

        try {
            // 1. Create Event
            manager.createEvent(testEventName, "2026-12-31", "2");
            System.out.println("PASS: Created event with capacity 2.");

            // Find the event ID
            int eventId = -1;
            for (model.Event e : manager.getAllEvents()) {
                if (e.getName().equals(testEventName)) {
                    eventId = e.getId();
                    break;
                }
            }

            if (eventId == -1) {
                System.out.println("FAIL: Could not find the created event.");
                return;
            }

            // 2. Register First Person
            String ticket1 = manager.registerForEvent(eventId, "Alice");
            System.out.println("PASS: Registered Alice. Ticket: " + ticket1);

            // 3. Register Second Person
            String ticket2 = manager.registerForEvent(eventId, "Bob");
            System.out.println("PASS: Registered Bob. Ticket: " + ticket2);

            // 4. Try to register a Third Person (Should fail)
            try {
                manager.registerForEvent(eventId, "Charlie");
                System.out.println("FAIL: Registered Charlie, but event should be full!");
            } catch (InvalidInputException e) {
                System.out.println("PASS: Blocked Charlie. Reason: " + e.getMessage());
            }

            System.out.println("--- Registration Tests Complete ---");

        } catch (Exception e) {
            System.out.println("FAIL: Unexpected error - " + e.getMessage());
        }
    }
}
