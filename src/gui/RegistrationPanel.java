package gui;

import model.InvalidInputException;
import model.Event;
import model.EventManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class RegistrationPanel extends JPanel {
    private final EventManager manager;
    private final JLabel status = new JLabel(" ");
    private final JComboBox<String> events = new JComboBox<>();
    private final JTextField participantName = new JTextField(24);
    private final JButton register = new JButton("Register");
    private final JButton checkIn = new JButton("Check In Selected");
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Name", "Ticket", "Status"}, 0);
    private final JTable table = new JTable(tableModel);
    private List<Event> eventList = List.of();

    public RegistrationPanel(EventManager manager) {
        super(new BorderLayout(8, 10));
        this.manager = manager;

        JPanel eventRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        events.setPreferredSize(new Dimension(340, 28));
        eventRow.add(new JLabel("Select event"));
        eventRow.add(events);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nameRow.add(new JLabel("Participant name"));
        nameRow.add(participantName);
        nameRow.add(register);

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        topPanel.add(eventRow);
        topPanel.add(nameRow);
        add(topPanel, BorderLayout.NORTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        table.setRowHeight(25);
        table.setDefaultEditor(Object.class, null);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionRow.add(checkIn);
        tablePanel.add(actionRow, BorderLayout.SOUTH);

        add(tablePanel, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        register.addActionListener(e -> registerParticipant());
        checkIn.addActionListener(e -> checkInSelected());
        events.addActionListener(e -> refreshTable());
    }

    public void refreshEvents() {
        int previous = events.getSelectedIndex();
        int previousId = previous < 0 ? -1 : eventList.get(previous).getId();

        events.removeAllItems();
        eventList = manager.getAllEvents();
        for (Event event : eventList) {
            events.addItem("#" + event.getId() + "  " + event.getName() + "  /  " + event.getDate());
            if (event.getId() == previousId) {
                events.setSelectedIndex(events.getItemCount() - 1);
            }
        }
        refreshTable();
        status.setText(eventList.isEmpty() ? "Create an event first." : " ");
    }

    private void registerParticipant() {
        int index = events.getSelectedIndex();
        String fullName = participantName.getText().trim();
        if (index < 0) {
            status.setText("Create an event first.");
            return;
        }
        if (fullName.isEmpty()) {
            status.setText("Enter the participant's name.");
            return;
        }

        int eventId = eventList.get(index).getId();

        try {
            String ticket = manager.registerForEvent(eventId, fullName);

            JOptionPane.showMessageDialog(this, "Success! Ticket Number: " + ticket, "Registered", JOptionPane.INFORMATION_MESSAGE);

            status.setText("Successfully registered " + fullName + " for event #" + eventId);
            participantName.setText("");
            refreshTable();
        } catch (InvalidInputException ex) {
            status.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        int index = events.getSelectedIndex();
        if (index < 0 || eventList.isEmpty()) return;

        int eventId = eventList.get(index).getId();
        List<String[]> attendees = manager.getAttendees(eventId);
        for (String[] row : attendees) {
            tableModel.addRow(row);
        }
    }

    private void checkInSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            status.setText("Please select a person from the table to check in.");
            return;
        }

        String ticket = table.getValueAt(row, 1).toString();
        String currentStatus = table.getValueAt(row, 2).toString();

        if (currentStatus.equals("Present")) {
            status.setText("This participant is already checked in.");
            return;
        }

        try {
            manager.checkInTicket(ticket);
            status.setText("Successfully checked in ticket " + ticket);
            refreshTable();
        } catch (InvalidInputException ex) {
            status.setText("Error: " + ex.getMessage());
        }
    }
}
