package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

import model.Participant;
import model.Event;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:event_system.db";

    public static void init() {
        String createParticipants = "CREATE TABLE IF NOT EXISTS participants (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)";
        String createEvents = "CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, date TEXT NOT NULL, capacity INTEGER NOT NULL)";
        String createRegistrations = "CREATE TABLE IF NOT EXISTS registrations (id INTEGER PRIMARY KEY AUTOINCREMENT, event_id INTEGER NOT NULL, participant_id INTEGER NOT NULL, ticket_number TEXT UNIQUE NOT NULL, attended INTEGER DEFAULT 0)";

        try(Connection con = DriverManager.getConnection(URL);
            Statement stmt = con.createStatement()) {

            stmt.execute(createParticipants);
            stmt.execute(createEvents);
            stmt.execute(createRegistrations);
            stmt.execute("CREATE UNIQUE INDEX IF NOT EXISTS idx_event_participant ON registrations(event_id, participant_id)");
            System.out.println("Database initialized: tables ready.");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
        }
    }

    public static void saveParticipant(String name) throws SQLException {
        String insert = "INSERT INTO participants (name) VALUES (?)";

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(insert)) {
            pstmt.setString(1, name);
            pstmt.executeUpdate();
        }
    }

    public static void saveEvent(String name, LocalDate date, int capacity) throws SQLException {
        String insert = "INSERT INTO events (name, date, capacity) VALUES (?, ?, ?)";

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(insert)) {
                pstmt.setString(1, name);
                pstmt.setString(2, date.toString());
                pstmt.setInt(3, capacity);
                pstmt.executeUpdate();
        }
    }

    public static void updateEvent(int id, String name, LocalDate date, int capacity) throws SQLException {
        String countRegs = "SELECT COUNT(*) FROM registrations WHERE event_id = ?";
        int registeredCount = 0;
        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(countRegs)) {
            pstmt.setInt(1, id);
            try(ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()) registeredCount = rs.getInt(1);
            }
        }

        if (capacity < registeredCount) {
            throw new SQLException(registeredCount + " participants are already registered. Capacity must be at least " + registeredCount + ".");
        }

        String update = "UPDATE events SET name = ?, date = ?, capacity = ? WHERE id = ?";

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(update)) {
                pstmt.setString(1, name);
                pstmt.setString(2, date.toString());
                pstmt.setInt(3, capacity);
                pstmt.setInt(4, id);
                pstmt.executeUpdate();
        }
    }

    public static String registerParticipant(int eventId, String participantName) throws SQLException {
        String checkCapacity = "SELECT capacity, (SELECT COUNT(*) FROM registrations WHERE event_id = ?) as taken FROM events WHERE id = ?";
        int capacity = 0;
        int taken = 0;

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(checkCapacity)) {
                pstmt.setInt(1, eventId);
                pstmt.setInt(2, eventId);
                try(ResultSet rs = pstmt.executeQuery()) {
                    if(rs.next()) {
                        capacity = rs.getInt("capacity");
                        taken = rs.getInt("taken");
                    }
                }
        }

        if(taken >= capacity) throw new SQLException("Event capacity is full!");

        String checkParticipant = "SELECT id FROM participants WHERE name = ?";
        int participantId = -1;

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(checkParticipant)) {
            pstmt.setString(1, participantName);
            try(ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()) participantId = rs.getInt("id");
            }
        }

        String createParticipant = "INSERT INTO participants (name) VALUES (?)";
        if(participantId == -1) {
            try(Connection con = DriverManager.getConnection(URL);
                PreparedStatement pstmt = con.prepareStatement(createParticipant,  Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, participantName);
                    pstmt.executeUpdate();
                    try(ResultSet rs = pstmt.getGeneratedKeys()) {
                        if(rs.next()) participantId = rs.getInt(1);
                    }
            }
        }

        if (participantId != -1) {
            String checkDup = "SELECT COUNT(*) FROM registrations WHERE event_id = ? AND participant_id = ?";
            try(Connection con = DriverManager.getConnection(URL);
                PreparedStatement pstmt = con.prepareStatement(checkDup)) {
                pstmt.setInt(1, eventId);
                pstmt.setInt(2, participantId);
                try(ResultSet rs = pstmt.executeQuery()) {
                    if(rs.next() && rs.getInt(1) > 0) {
                        throw new SQLException("Participant is already registered for this event!");
                    }
                }
            }
        }

        String createTicket = "INSERT INTO registrations (event_id, participant_id, ticket_number) VALUES (?, ?, ?)";
        String ticket = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(createTicket)) {
                pstmt.setInt(1, eventId);
                pstmt.setInt(2, participantId);
                pstmt.setString(3, ticket);
                pstmt.executeUpdate();
        }

        return ticket;
    }

    public static List<Participant> getAllParticipants() {
        List<Participant> participants = new ArrayList<>();
        String select = "SELECT id, name FROM participants ORDER BY id ASC";

        try(Connection con = DriverManager.getConnection(URL);
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(select)) {

            while(rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                participants.add(new Participant(id, name));
            }

        } catch (SQLException e) {
            System.err.println("Failed to retrieve participants: " + e.getMessage());
        }

        return participants;
    }

    public static List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String select = "SELECT * FROM events";

        try(Connection con = DriverManager.getConnection(URL);
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(select)) {

                while(rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    LocalDate date = LocalDate.parse(rs.getString("date"));
                    int capacity = rs.getInt("capacity");

                    events.add(new Event(id, name, date, capacity));
                }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve events: " + e.getMessage());
        }

        return events;
    }

    public static List<String[]> getRegistrationsForEvent(int eventId) {
        List<String[]> list = new ArrayList<>();

        String sql = "SELECT p.name, r.ticket_number, r.attended FROM registrations r JOIN participants p ON r.participant_id = p.id WHERE r.event_id = ?";

        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            try(ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()) {
                    String status = rs.getInt("attended") == 1 ? "Present" : "Absent";
                    list.add(new String[]{rs.getString("name"), rs.getString("ticket_number"), status});
                }
            }
        } catch(SQLException e) {
            System.err.println("Failed to get registrations: " + e.getMessage());
        }
        return list;
    }

    public static void checkInParticipant(String ticketNumber) throws SQLException {
        String sql = "UPDATE registrations SET attended = 1 WHERE ticket_number = ? AND attended = 0";
        try(Connection con = DriverManager.getConnection(URL);
            PreparedStatement pstmt = con.prepareStatement(sql)) {
            pstmt.setString(1, ticketNumber);
            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Ticket not found or already checked in!");
            }
        }
    }

}
