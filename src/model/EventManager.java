package model;

import db.DatabaseManager;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.sql.SQLException;
import java.util.List;

public class EventManager {

    public void createEvent(String name, String dateTxt, String capacityTxt) throws InvalidInputException {
        String cleanName = (name == null) ? "" : name.trim();
        if(cleanName.isEmpty()) {
            throw new InvalidInputException("Event name cannot be blank!");
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityTxt);
            if(capacity <= 0) {
                throw new InvalidInputException("Capacity must be a whole positive number!");
            }
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Capacity must be a valid number!");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateTxt.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Invalid date format. Please ue YYYY-MM-DD!");
        }

        try {
            DatabaseManager.saveEvent(cleanName, date, capacity);
        } catch (SQLException e) {
            throw new InvalidInputException("Database error: could not save event.");
        }
    }

    public String registerForEvent(int eventId, String participantName) throws InvalidInputException {
        if(participantName == null | participantName.trim().isEmpty()) {
            throw new InvalidInputException("Participant name cannot be blank!");
        }
        try {
            return DatabaseManager.registerParticipant(eventId, participantName);
        } catch (SQLException e) {
            throw new InvalidInputException(e.getMessage());
        }
    }

    public void editEvent(int id, String name, String dateTxt, String capacityTxt) throws InvalidInputException {
        String cleanName = (name == null) ? "" : name.trim();
        if(cleanName.isEmpty()) {
            throw new InvalidInputException("Event name cannot be blank!");
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityTxt);
            if(capacity <= 0) {
                throw new InvalidInputException("Capacity must be a whole positive number!");
            }
        } catch (NumberFormatException e) {
            throw new InvalidInputException("Capacity must be a valid number!");
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateTxt.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Invalid date format. Please ue YYYY-MM-DD!");
        }

        try {
            DatabaseManager.updateEvent(id, cleanName, date, capacity);
        } catch (SQLException e) {
            throw new InvalidInputException("Database error: could not save event.");
        }
    }

    public List<String[]> getAttendees(int eventId) {
        return DatabaseManager.getRegistrationsForEvent(eventId);
    }

    public void checkInTicket(String ticket) throws InvalidInputException {
        try {
            DatabaseManager.checkInParticipant(ticket);
        } catch (SQLException e) {
            throw new InvalidInputException("Could not check in: " + e.getMessage());
        }
    }

    public List<Event> getAllEvents() {
        return DatabaseManager.getAllEvents();
    }

}
