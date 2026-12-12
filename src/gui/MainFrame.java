package gui;

import model.Event;
import model.Participant;
import model.EventManager;
import db.DatabaseManager;
import model.InvalidInputException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JPanel {
    private final EventManager manager;
    private boolean loaded;
    private final JTextField name = new JTextField(16);
    private final JTextField date = new JTextField(12);
    private final JTextField capacity = new JTextField(7);
    private final JButton create = new JButton("Create");
    private final JButton update = new JButton("Update");
    private final JLabel status = new JLabel(" ");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Event ID", "Event name", "Date", "Capacity"}, 0) {
        @Override public Class<?> getColumnClass(int column) {
            return column == 0 || column == 3 ? Integer.class : String.class;
        }
        @Override public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(rows);


    // UI contract. An existing participant is identified by ID.
    // For a new participant, the ID is null and newName contains the name.
    public interface Tickets {
        List<Participant> people() throws InvalidInputException;
        List<Entry> registrations(int eventId) throws InvalidInputException;
        String register(int eventId, Integer participantId, String newName) throws InvalidInputException;
        void checkIn(int eventId, String ticket) throws InvalidInputException;
        void cancel(int eventId, String ticket) throws InvalidInputException;
    }

    public static class Entry {
        public final String name, ticket;
        public final boolean present;

        public Entry(String name, String ticket, boolean present) {
            this.name = name;
            this.ticket = ticket;
            this.present = present;
        }
    }

    private final Tickets tickets;
    private final JComboBox<String> events = new JComboBox<>();
    private final JComboBox<String> people = new JComboBox<>();
    private final JTextField newName = new JTextField(16);
    private final JTextField reference = new JTextField(14);
    private final JLabel seatsLeft = new JLabel();
    private final JButton register = new JButton("Register");
    private final JButton lookup = new JButton("Find ticket");
    private final JButton checkIn = new JButton("Check in");
    private final JButton cancel = new JButton("Cancel registration");
    private final DefaultTableModel participants = roster();
    private final DefaultTableModel attendance = roster();
    private List<Event> eventList = List.of();
    private List<Participant> directory = List.of();
    private List<Entry> entries = List.of();
    private boolean loadingEvents;

    private DefaultTableModel roster() {
        return new DefaultTableModel(new String[]{"Name", "Ticket"}, 0) {
            @Override public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel listPanel(String title, DefaultTableModel model) {
        JTable list = new JTable(model);
        list.setRowHeight(24);
        list.setAutoCreateRowSorter(true);
        list.setPreferredScrollableViewportSize(new Dimension(350, 215));
        list.getSelectionModel().addListSelectionListener(e -> {
            int row = list.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                reference.setText(list.getValueAt(row, 1).toString());
            }
        });
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(list));
        return panel;
    }

    private JPanel registrationTab() {
        JPanel page = new JPanel(new BorderLayout(8, 12));
        JPanel top = new JPanel(new GridLayout(3, 1, 0, 6));
        JPanel selector = new JPanel(new BorderLayout(12, 0));
        selector.add(new JLabel("Event"), BorderLayout.WEST);
        selector.add(events);
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshEvents());
        summary.add(seatsLeft);
        summary.add(refresh);
        selector.add(summary, BorderLayout.EAST);
        top.add(selector);

        JPanel form = new JPanel(new BorderLayout(10, 0));
        JPanel inputs = new JPanel(new GridLayout(1, 2, 8, 0));
        inputs.add(people);
        inputs.add(newName);
        form.add(new JLabel("Participant"), BorderLayout.WEST);
        form.add(inputs);
        form.add(register, BorderLayout.EAST);
        top.add(form);
        newName.setToolTipText("Enter the new participant's full name");
        newName.getAccessibleContext().setAccessibleName("New participant name");
        JPanel actions = new JPanel(new BorderLayout(10, 0));
        actions.add(new JLabel("Ticket"), BorderLayout.WEST);
        actions.add(reference);
        JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 0));
        buttons.add(lookup);
        buttons.add(checkIn);
        buttons.add(cancel);
        actions.add(buttons, BorderLayout.EAST);
        top.add(actions);
        page.add(top, BorderLayout.NORTH);
        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.add(listPanel("Registered participants", participants));
        lists.add(listPanel("Attendance \u2022 checked in", attendance));
        page.add(lists);
        events.addActionListener(e -> {
            if (!loadingEvents) {
                reference.setText("");
                newName.setText("");
                message(" ", false);
                refreshLists();
            }
        });
        people.addActionListener(e -> newName.setEnabled(people.getSelectedIndex() == 0));
        register.addActionListener(e -> registerPerson());
        lookup.addActionListener(e -> findTicket());
        reference.addActionListener(e -> findTicket());
        checkIn.addActionListener(e -> changeTicket(false));
        cancel.addActionListener(e -> changeTicket(true));
        return page;
    }

    private Event selectedEvent() {
        int index = events.getSelectedIndex();
        return index < 0 ? null : eventList.get(index);
    }

    private void refreshEvents() {
        message(" ", false);
        try {
            loadSelector(manager.getAllEvents());
        } catch (RuntimeException ex) {
            loadSelector(List.of());
            message("Could not load events. " + reason(ex), true);
        }
    }

    private void loadSelector(List<Event> saved) {
        Event previous = selectedEvent();
        loadingEvents = true;
        events.removeAllItems();
        eventList = saved;
        for (Event event : saved) {
            events.addItem("#" + event.getId() + "  " + event.getName() + "  /  " + event.getDate());
            if (previous != null && previous.getId() == event.getId()) {
                events.setSelectedIndex(events.getItemCount() - 1);
            }
        }
        loadingEvents = false;
        if (previous == null || selectedEvent() == null || previous.getId() != selectedEvent().getId()) {
            reference.setText("");
            newName.setText("");
        }
        refreshLists();
    }

    private boolean refreshLists() {
        participants.setRowCount(0);
        attendance.setRowCount(0);
        entries = List.of();
        people.removeAllItems();
        seatsLeft.setText("Seats unavailable");
        Event event = selectedEvent();
        boolean ready = false;
        if (event == null) {
            seatsLeft.setText("Create an event first");
        } else if (tickets == null) {
            seatsLeft.setText("Capacity " + event.getCapacity() + " | Seats unavailable");
            people.addItem("Registration unavailable");
        } else {
            try {
                directory = tickets.people();
                entries = tickets.registrations(event.getId());
                people.addItem("New participant \u2022 enter name");
                for (Participant p : directory) people.addItem(p.getName() + " (#" + p.getId() + ")");
                for (Entry entry : entries) {
                    participants.addRow(new Object[]{entry.name, entry.ticket});
                    if (entry.present) attendance.addRow(new Object[]{entry.name, entry.ticket});
                }
                int free = event.getCapacity() - entries.size();
                seatsLeft.setText(free + " of " + event.getCapacity() + " seats left");
                ready = true;
            } catch (InvalidInputException ex) {
                message("Reload failed. " + reason(ex), true);
            }
        }
        for (JComponent control : new JComponent[]{people, newName, register, reference, lookup, checkIn, cancel}) {
            control.setEnabled(ready);
        }
        return ready;
    }

    private void registerPerson() {
        int index = people.getSelectedIndex();
        if (index < 0) return;
        Integer id = index == 0 ? null : directory.get(index - 1).getId();
        String input = id == null ? newName.getText().trim() : "";
        if (id == null && input.isEmpty()) {
            message("Enter a name or choose an existing participant.", true);
            return;
        }
        try {
            String ticket = tickets.register(selectedEvent().getId(), id, input);
            reference.setText(ticket);
            newName.setText("");
            boolean refreshed = refreshLists();
            message("Issued ticket " + ticket + (refreshed ? "" : ". Reload the lists."), !refreshed);
        } catch (InvalidInputException ex) {
            message(reason(ex), true);
        }
    }

    private Entry findTicket() {
        String value = reference.getText().trim();
        for (Entry entry : entries) {
            if (entry.ticket.equals(value)) {
                message(entry.name + " \u2022 " + entry.ticket +
                        (entry.present ? " \u2022 Checked in" : " \u2022 Registered"), false);
                return entry;
            }
        }
        message(value.isEmpty() ? "Enter a ticket number." : "Ticket not found for this event.", true);
        return null;
    }

    private void changeTicket(boolean cancelling) {
        Entry entry = findTicket();
        if (entry == null) return;
        if (entry.present) {
            message(cancelling ? "A checked-in ticket cannot be cancelled." : "Already checked in.", true);
            return;
        }
        if (cancelling && !confirmCancellation(entry)) return;
        try {
            int eventId = selectedEvent().getId();
            if (cancelling) {
                tickets.cancel(eventId, entry.ticket);
                reference.setText("");
            } else {
                tickets.checkIn(eventId, entry.ticket);
            }
            String result = (cancelling ? "Cancelled " : "Checked in ") + entry.ticket;
            boolean refreshed = refreshLists();
            message(result + (refreshed ? "" : ". Click Refresh to reload."), !refreshed);
        } catch (InvalidInputException ex) {
            message(reason(ex), true);
        }
    }

    protected boolean confirmCancellation(Entry entry) {
        return JOptionPane.showConfirmDialog(this, "Cancel " + entry.ticket + " for " + entry.name + "?",
                "Cancel registration", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public MainFrame(EventManager manager) {
        this(manager, manager instanceof Tickets ? (Tickets) manager : null);
    }

    public MainFrame(EventManager manager, Tickets tickets) {
        super(new BorderLayout(10, 12));
        this.manager = manager;
        this.tickets = tickets;
        setBorder(BorderFactory.createEmptyBorder(18, 18, 16, 18));
        JLabel heading = new JLabel("Event management");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        JPanel fields = new JPanel(new GridLayout(1, 3, 12, 0));
        fields.add(field("Event name", name));
        fields.add(field("Date (YYYY-MM-DD)", date));
        fields.add(field("Capacity", capacity));
        JButton clear = new JButton("New event");
        JButton refresh = new JButton("Reload");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        actions.add(create);
        actions.add(update);
        actions.add(clear);
        actions.add(refresh);
        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.add(heading, BorderLayout.NORTH);
        form.add(fields, BorderLayout.CENTER);
        form.add(actions, BorderLayout.SOUTH);
        JPanel editor = new JPanel(new BorderLayout(0, 12));
        editor.add(form, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.setPreferredScrollableViewportSize(new Dimension(720, 280));
        editor.add(new JScrollPane(table), BorderLayout.CENTER);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Events", editor);
        tabs.addTab("Registration and attendance", registrationTab());
        tabs.addChangeListener(e -> {
            message(" ", false);
            if (tabs.getSelectedIndex() == 1) refreshEvents();
        });
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelection();
        });
        create.addActionListener(e -> save(false));
        update.addActionListener(e -> save(true));
        clear.addActionListener(e -> resetForm());
        refresh.addActionListener(e -> reload("Events loaded.", false));
        reload("Enter a new event or select a row to edit.", false);
    }

    private JPanel field(String label, JTextField input) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        JLabel caption = new JLabel(label);
        caption.setLabelFor(input);
        panel.add(caption, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private void showSelection() {
        int row = table.getSelectedRow();
        create.setEnabled(loaded && row < 0);
        update.setEnabled(loaded && row >= 0);
        if (row < 0) return;
        name.setText(table.getValueAt(row, 1).toString());
        date.setText(table.getValueAt(row, 2).toString());
        capacity.setText(table.getValueAt(row, 3).toString());
        message("Editing event " + table.getValueAt(row, 0), false);
    }

    private void resetForm() {
        table.clearSelection();
        name.setText("");
        date.setText("");
        capacity.setText("");
        showSelection();
        message("Enter a new event.", false);
        name.requestFocusInWindow();
    }

    private void save(boolean editing) {
        int row = table.getSelectedRow();
        if (editing && row < 0) return;
        try {
            String title = name.getText().trim();
            String day = date.getText().trim();
            String seats = capacity.getText().trim();
            if (editing) {
                // JTable resolves the sorted view row to the original record.
                int id = (Integer) table.getValueAt(row, 0);
                manager.editEvent(id, title, day, seats);
            } else {
                manager.createEvent(title, day, seats);
            }
        } catch (InvalidInputException ex) {
            String problem = reason(ex);
            if (problem.equals("Capacity must be a valid number!") ||
                    problem.equals("Capacity must be a whole positive number!")) problem = "Capacity must be a positive whole number.";
            if (problem.startsWith("Invalid date")) problem = "Enter a valid date in YYYY-MM-DD format.";
            message(problem, true);
            return;
        }
        reload(editing ? "Event updated." : "Event created.", true);
    }

    private void reload(String success, boolean saved) {
        try {
            // Fetch first so a read error leaves the current table intact.
            List<Event> events = manager.getAllEvents();
            loaded = true;
            table.setEnabled(true);
            resetForm();
            rows.setRowCount(0);
            for (Event event : events) {
                rows.addRow(new Object[]{event.getId(), event.getName(),
                        event.getDate().toString(), event.getCapacity()});
            }
            message(success, false);
            loadSelector(events);
        } catch (Exception ex) {
            if (saved || !loaded) {
                loaded = false;
                table.setEnabled(false);
                create.setEnabled(false);
                update.setEnabled(false);
            }
            message((saved ? "Saved. Click Reload before continuing. " :
                    "Could not load events. ") + reason(ex), true);
        }
    }

    private String reason(Exception ex) {
        return ex.getMessage() == null ? "Check the event details and database." : ex.getMessage();
    }

    private void message(String text, boolean error) {
        status.setForeground(error ? new Color(160, 30, 30) : new Color(18, 87, 77));
        status.setText(text);
        status.setToolTipText(text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager.init();
                JFrame window = new JFrame("Event Registration and Ticketing System");
                window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                window.setContentPane(new MainFrame(new EventManager()));
                window.pack();
                window.setLocationRelativeTo(null);
                window.setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(),
                        "Unable to open events", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
