package gui;

import model.Event;
import model.EventManager;
import model.InvalidInputException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EventPanel extends JPanel {
    private final EventManager manager;
    private final JLabel status = new JLabel(" ");
    private final JTextField name = new JTextField(18);
    private final JTextField date = new JTextField(10);
    private final JTextField capacity = new JTextField(5);
    private final JButton create = new JButton("Create");
    private final JButton update = new JButton("Update");
    private final DefaultTableModel rows = new DefaultTableModel(new String[]{"ID", "Event", "Date", "Capacity"}, 0);
    private final JTable table = new JTable(rows);

    public EventPanel(EventManager manager) {
        super(new BorderLayout(8, 10));
        this.manager = manager;

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fields.add(new JLabel("Event name"));
        fields.add(name);
        fields.add(new JLabel("Date (YYYY-MM-DD)"));
        fields.add(date);
        fields.add(new JLabel("Capacity"));
        fields.add(capacity);

        JButton clear = new JButton("New event");
        JButton reload = new JButton("Reload");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(create);
        buttons.add(update);
        buttons.add(clear);
        buttons.add(reload);

        JPanel form = new JPanel(new GridLayout(2, 1));
        form.add(fields);
        form.add(buttons);
        add(form, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(25);
        table.setPreferredScrollableViewportSize(new Dimension(720, 240));
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showSelection();
        });
        create.addActionListener(e -> save(false));
        update.addActionListener(e -> save(true));
        clear.addActionListener(e -> clearForm());
        reload.addActionListener(e -> refreshEvents());
        refreshEvents();
    }

    private void showSelection() {
        int row = table.getSelectedRow();
        create.setEnabled(row < 0);
        update.setEnabled(row >= 0);
        if (row < 0) return;
        name.setText(table.getValueAt(row, 1).toString());
        date.setText(table.getValueAt(row, 2).toString());
        capacity.setText(table.getValueAt(row, 3).toString());
        status.setText("Editing event " + table.getValueAt(row, 0));
    }

    private void clearForm() {
        table.clearSelection();
        name.setText("");
        date.setText("");
        capacity.setText("");
        update.setEnabled(false);
        create.setEnabled(true);
        status.setText("Enter a new event or select a row to edit.");
    }

    private void save(boolean editing) {
        String title = name.getText().trim();
        String day = date.getText().trim();
        String seats = capacity.getText().trim();
        try {
            if (editing) {
                int id = (int) table.getValueAt(table.getSelectedRow(), 0);
                manager.editEvent(id, title, day, seats);
            } else {
                manager.createEvent(title, day, seats);
            }
            refreshEvents();
            status.setText(editing ? "Event updated." : "Event created.");
        } catch (InvalidInputException ex) {
            String problem = ex.getMessage();
            if (problem.startsWith("Invalid date")) problem = "Enter a valid date in YYYY-MM-DD format.";
            if (problem.startsWith("Capacity must")) problem = "Capacity must be a positive whole number.";
            status.setText(problem);
        }
    }

    private void refreshEvents() {
        rows.setRowCount(0);
        for (Event event : manager.getAllEvents()) {
            rows.addRow(new Object[]{event.getId(), event.getName(),
                    event.getDate().toString(), event.getCapacity()});
        }
        clearForm();
    }
}
