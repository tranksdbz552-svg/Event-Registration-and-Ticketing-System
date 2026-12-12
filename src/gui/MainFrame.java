package gui;

import db.DatabaseManager;
import model.EventManager;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JPanel {
    public MainFrame(EventManager manager) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        EventPanel editor = new EventPanel(manager);
        RegistrationPanel registration = new RegistrationPanel(manager);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Events", editor);
        tabs.addTab("Registration", registration);

        // Reload the choices each time the user opens Registration.
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == registration) {
                registration.refreshEvents();
            }
        });
        add(tabs, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Swing needs a graphical desktop. Run this window on a computer with a display.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            DatabaseManager.init();
            JFrame window = new JFrame("Event Registration and Ticketing System");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(new MainFrame(new EventManager()));
            window.pack();
            window.setMinimumSize(window.getSize());
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
