package gui;

import model.Event;
import model.EventManager;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RegistrationPanel extends JPanel {
    private final EventManager manager;
    private final JLabel status = new JLabel(" ");
    private final JComboBox<String> events = new JComboBox<>();
    private final JTextField participantName = new JTextField(24);
    private final JButton register = new JButton("Register");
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

        JPanel form = new JPanel(new GridLayout(2, 1, 0, 6));
        form.add(eventRow);
        form.add(nameRow);
        add(form, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);
        register.addActionListener(e -> registerParticipant());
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
        status.setText(eventList.isEmpty() ? "Create an event first." : "Registration saving is unavailable.");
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
        // The current EventManager cannot save a participant against an event ID.
        status.setText("Registration for event #" + eventId + " is unavailable. Nothing was saved.");
    }
}
