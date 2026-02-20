package com.sias;

import com.sias.controller.StudentController;
import com.sias.util.UITheme;
import com.sias.view.MainFrame;
import com.sias.view.SplashScreen;

import javax.swing.*;

/**
 * Main – application entry point.
 * Bootstraps L&F, shows splash, initialises DB connection, then launches MainFrame.
 */
public class Main {

    public static void main(String[] args) {
        // ── Look & Feel ───────────────────────────────────────
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ex) {
                // Fallback to default Metal
            }
        }
        UITheme.applyGlobalDefaults();

        // ── Splash ────────────────────────────────────────────
        SplashScreen splash = new SplashScreen();
        SwingUtilities.invokeLater(() -> splash.setVisible(true));

        // ── Background initialisation ─────────────────────────
        SwingWorker<StudentController, Void> worker = new SwingWorker<>() {
            @Override
            protected StudentController doInBackground() throws Exception {
                splash.advance("Loading application modules…");
                splash.advance("Connecting to database…");
                StudentController ctrl = new StudentController();
                splash.advance("Fetching student records…");
                ctrl.getAllStudents(); // warm up pool
                splash.advance("Building UI components…");
                splash.setProgress(100, "Ready!");
                Thread.sleep(400);
                return ctrl;
            }

            @Override
            protected void done() {
                splash.dispose();
                try {
                    StudentController ctrl = get();
                    MainFrame frame = new MainFrame(ctrl);
                    frame.setVisible(true);
                } catch (Exception e) {
                    showFatalError(e);
                }
            }
        };
        worker.execute();
    }

    private static void showFatalError(Exception e) {
        String msg = """
            <html><b>SIAS could not start.</b><br><br>
            <b>Reason:</b> %s<br><br>
            Please check:<br>
            • MySQL is running on localhost:3306<br>
            • Database <i>sias_db</i> exists (run database/schema.sql)<br>
            • Credentials in <i>DatabaseConnection.java</i> are correct<br>
            • <i>mysql-connector-java</i> JAR is in the classpath
            </html>
            """.formatted(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());

        JOptionPane.showMessageDialog(null, msg, "SIAS – Startup Error", JOptionPane.ERROR_MESSAGE);
        System.exit(1);
    }
}
