package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

import model.Participant;
import model.Event;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:event_system.db";

    public static void init() {
        String createParticipants = "CREATE TABLE IF NOT EXISTS participants (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)";
        String createEvents = "CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, date TEXT NOT NULL, capacity INTEGER NOT NULL)";

        try(Connection con = DriverManager.getConnection(URL);
            Statement stmt = con.createStatement()) {

            stmt.execute(createParticipants);
            stmt.execute(createEvents);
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
        // FIXED: Added commas to the SQL query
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
}
