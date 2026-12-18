package com.sms;

import com.sms.ui.cli.StudentManagementCLI;
import com.sms.ui.gui.StudentManagementGUI;
import com.sms.util.DatabaseConnection;
import com.sms.util.DatabaseInitializer;

import javax.swing.*;

/**
 * Main Application Entry Point for the Student Management System.
 * Automatically initializes database and runs seamlessly in Apache NetBeans.
 */
public class StudentManagementSystemApp {

    public static void main(String[] args) {
        // CLI mode check
        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            System.out.println("Starting Campus Flow (Student Management System) in CLI mode...");
            DatabaseInitializer.initialize();
            new StudentManagementCLI().start();
            return;
        }

        // GUI mode (Default for Apache NetBeans)
        setupLookAndFeel();

        // Database automatically connects and initializes on its own
        try {
            DatabaseInitializer.initialize();
        } catch (Exception e) {
            System.err.println("Database auto-init notice: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            StudentManagementGUI gui = new StudentManagementGUI();
            gui.setVisible(true);
        });
    }

    private static void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
