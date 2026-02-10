package com.qaevidence;

import com.formdev.flatlaf.FlatLightLaf;
import com.github.kwhat.jnativehook.NativeHookException;
import com.qaevidence.capture.GlobalHotkeyListener;
import com.qaevidence.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Main entry point for the QA Evidence Capture Tool.
 * 
 * This tool allows QA testers to capture screenshots during manual testing sessions
 * and export them as PDF or Word documents with notes and timestamps.
 * 
 * Usage:
 * - Press Ctrl+Shift+S or Ctrl+PrintScreen to capture a screenshot
 * - Add notes to each capture
 * - Export to PDF or Word when done
 */
public class QAEvidenceCapture {
    
    public static void main(String[] args) {
        // Set up look and feel
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
        } catch (Exception e) {
            // Fall back to system look and feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                // Use default
            }
        }
        
        // Start application on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                // Create main frame
                MainFrame mainFrame = new MainFrame();
                
                // Set up global hotkey listener
                GlobalHotkeyListener hotkeyListener = new GlobalHotkeyListener(() -> {
                    // Ensure capture runs on EDT
                    SwingUtilities.invokeLater(mainFrame::performCapture);
                });
                
                try {
                    hotkeyListener.register();
                    mainFrame.setHotkeyListener(hotkeyListener);
                } catch (NativeHookException e) {
                    JOptionPane.showMessageDialog(mainFrame,
                        "Failed to register global hotkey listener.\n" +
                        "You can still use the 'Capture Now' button.\n\n" +
                        "Error: " + e.getMessage(),
                        "Hotkey Warning",
                        JOptionPane.WARNING_MESSAGE);
                }
                
                // Show splash info
                showWelcomeDialog(mainFrame);
                
                // Show main frame
                mainFrame.setVisible(true);
                
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                    "Failed to start application: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
                System.exit(1);
            }
        });
    }
    
    private static void showWelcomeDialog(Component parent) {
        String message = "<html>" +
            "<h2>QA Evidence Capture Tool</h2>" +
            "<p>Capture screenshots during your testing session and export them as evidence.</p>" +
            "<br>" +
            "<b>Keyboard Shortcuts:</b>" +
            "<ul>" +
                "<li><b>Ctrl+Shift+S</b> - Capture screenshot</li>" +
                "<li><b>Ctrl+PrintScreen</b> - Capture screenshot (alternative)</li>" +
            "</ul>" +
            "<br>" +
            "<b>Tips:</b>" +
            "<ul>" +
                "<li>Add notes to each capture to describe what you're testing</li>" +
                "<li>Use the session title for organizing your evidence</li>" +
                "<li>Export to PDF or Word when your session is complete</li>" +
            "</ul>" +
            "</html>";
        
        JOptionPane.showMessageDialog(parent, message, "Welcome", JOptionPane.INFORMATION_MESSAGE);
    }
}
