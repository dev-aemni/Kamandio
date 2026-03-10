package com.kamandio;

import com.kamandio.ui.TerminalWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class Main {
    private static void log(String msg) {
        try {
            File logFile = new File(System.getProperty("user.home"), "kamandio_startup.log");
            try (PrintWriter pw = new PrintWriter(new FileWriter(logFile, true))) {
                pw.println(LocalDateTime.now() + " " + msg);
            }
        } catch (Exception ignored) {
        }
    }

    public static void main(String[] args) {
        log("Main start. user.dir=" + System.getProperty("user.dir"));
        try { 
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); 
        } catch (Exception e) {
            System.err.println("[Kamandio][Main] Failed to set look and feel: " + e.getMessage());
            log("LookAndFeel failed: " + e);
        }
        
        SwingUtilities.invokeLater(() -> {
            try {
                log("Creating TerminalWindow");
                new TerminalWindow().setVisible(true);
                log("TerminalWindow visible");
            } catch (Throwable t) {
                log("TerminalWindow failed: " + t);
                t.printStackTrace();
            }
        });
    }
}
