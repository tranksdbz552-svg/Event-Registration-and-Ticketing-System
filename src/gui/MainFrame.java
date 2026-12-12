package gui;

import model.Event;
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

    public MainFrame(EventManager manager) {
        super(new BorderLayout(10, 12));
        this.manager = manager;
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
        add(form, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.setPreferredScrollableViewportSize(new Dimension(720, 280));
        add(new JScrollPane(table), BorderLayout.CENTER);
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
            String problem = ex.getMessage();
            if (problem.startsWith("Capacity")) problem = "Capacity must be a positive whole number.";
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
