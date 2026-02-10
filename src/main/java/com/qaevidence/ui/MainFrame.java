package com.qaevidence.ui;

import com.qaevidence.capture.Evidence;
import com.qaevidence.capture.GlobalHotkeyListener;
import com.qaevidence.capture.ScreenCapture;
import com.qaevidence.export.PdfExporter;
import com.qaevidence.export.WordExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Main application window for the QA Evidence Capture Tool.
 */
public class MainFrame extends JFrame {
    
    private final EvidencePanel evidencePanel;
    private final JLabel statusLabel;
    private final JLabel countLabel;
    private JTextField sessionTitleField;
    private ScreenCapture screenCapture;
    private GlobalHotkeyListener hotkeyListener;
    private boolean isCapturing = true;
    
    public MainFrame() {
        setTitle("QA Evidence Capture Tool");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(900, 700);
        setMinimumSize(new Dimension(600, 500));
        setLocationRelativeTo(null);
        
        // Initialize screen capture
        try {
            screenCapture = new ScreenCapture();
        } catch (AWTException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to initialize screen capture: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Top toolbar
        add(createToolbar(), BorderLayout.NORTH);
        
        // Evidence panel (center)
        evidencePanel = new EvidencePanel();
        add(evidencePanel, BorderLayout.CENTER);
        
        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new EmptyBorder(5, 10, 5, 10));
        statusBar.setBackground(new Color(240, 240, 240));
        
        statusLabel = new JLabel("Ready - Press Ctrl+Shift+S to capture");
        statusLabel.setForeground(new Color(0, 120, 0));
        
        countLabel = new JLabel("Captures: 0");
        countLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(countLabel, BorderLayout.EAST);
        
        add(statusBar, BorderLayout.SOUTH);
        
        // Window close handler
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
        
        // Set app icon
        try {
            setIconImage(createAppIcon());
        } catch (Exception e) {
            // Ignore icon errors
        }
    }
    
    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBorder(new EmptyBorder(10, 10, 10, 10));
        toolbar.setBackground(new Color(250, 250, 250));
        
        // Left side - Session title
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setOpaque(false);
        
        leftPanel.add(new JLabel("Session Title:"));
        sessionTitleField = new JTextField(20);
        sessionTitleField.setToolTipText("Enter a title for this testing session");
        leftPanel.add(sessionTitleField);
        
        // Right side - Buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        rightPanel.setOpaque(false);
        
        JButton captureBtn = new JButton("📷 Capture Now");
        captureBtn.setToolTipText("Take a screenshot now (or press Ctrl+Shift+S)");
        captureBtn.addActionListener(e -> performCapture());
        
        JToggleButton pauseBtn = new JToggleButton("⏸ Pause");
        pauseBtn.setToolTipText("Pause/Resume hotkey capture");
        pauseBtn.addActionListener(e -> {
            isCapturing = !pauseBtn.isSelected();
            if (isCapturing) {
                pauseBtn.setText("⏸ Pause");
                statusLabel.setText("Ready - Press Ctrl+Shift+S to capture");
                statusLabel.setForeground(new Color(0, 120, 0));
            } else {
                pauseBtn.setText("▶ Resume");
                statusLabel.setText("Capture paused");
                statusLabel.setForeground(new Color(180, 120, 0));
            }
        });
        
        JButton clearBtn = new JButton("🗑 Clear All");
        clearBtn.setToolTipText("Clear all captured evidence");
        clearBtn.addActionListener(e -> {
            if (evidencePanel.getEvidenceCount() == 0) {
                return;
            }
            int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to clear all captures?",
                "Confirm Clear",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (result == JOptionPane.YES_OPTION) {
                evidencePanel.clearAll();
                updateCount();
            }
        });
        
        JButton exportPdfBtn = new JButton("📄 Export PDF");
        exportPdfBtn.setToolTipText("Export evidence to PDF document");
        exportPdfBtn.addActionListener(e -> exportToPdf());
        
        JButton exportWordBtn = new JButton("📝 Export Word");
        exportWordBtn.setToolTipText("Export evidence to Word document");
        exportWordBtn.addActionListener(e -> exportToWord());
        
        rightPanel.add(captureBtn);
        rightPanel.add(pauseBtn);
        rightPanel.add(Box.createHorizontalStrut(10));
        rightPanel.add(clearBtn);
        rightPanel.add(Box.createHorizontalStrut(10));
        rightPanel.add(exportPdfBtn);
        rightPanel.add(exportWordBtn);
        
        toolbar.add(leftPanel, BorderLayout.WEST);
        toolbar.add(rightPanel, BorderLayout.EAST);
        
        // Separator
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        return toolbar;
    }
    
    /**
     * Performs a screen capture.
     */
    public void performCapture() {
        if (!isCapturing) {
            return;
        }
        
        // Brief delay to allow the user to switch windows
        if (isVisible() && isFocused()) {
            // Minimize window temporarily for capture
            setState(Frame.ICONIFIED);
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Capture screenshot
        BufferedImage screenshot = screenCapture.captureFullScreen();
        
        // Restore window
        SwingUtilities.invokeLater(() -> {
            setState(Frame.NORMAL);
            toFront();
            
            // Add evidence
            Evidence evidence = new Evidence(screenshot);
            evidencePanel.addEvidence(evidence);
            updateCount();
            
            // Flash status
            statusLabel.setText("✓ Captured!");
            statusLabel.setForeground(new Color(0, 150, 0));
            
            // Play sound (optional beep)
            Toolkit.getDefaultToolkit().beep();
            
            // Reset status after delay
            Timer timer = new Timer(1500, e -> {
                if (isCapturing) {
                    statusLabel.setText("Ready - Press Ctrl+Shift+S to capture");
                    statusLabel.setForeground(new Color(0, 120, 0));
                }
            });
            timer.setRepeats(false);
            timer.start();
        });
    }
    
    /**
     * Updates the capture count display.
     */
    private void updateCount() {
        countLabel.setText("Captures: " + evidencePanel.getEvidenceCount());
    }
    
    /**
     * Exports evidence to PDF.
     */
    private void exportToPdf() {
        if (evidencePanel.getEvidenceCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "No evidence to export. Capture some screenshots first.",
                "No Evidence",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to PDF");
        fileChooser.setSelectedFile(new File(getDefaultFileName() + ".pdf"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Documents", "pdf"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            
            try {
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                PdfExporter exporter = new PdfExporter();
                exporter.export(evidencePanel.getEvidenceList(), file, sessionTitleField.getText());
                
                JOptionPane.showMessageDialog(this,
                    "PDF exported successfully!\n" + file.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Open the file
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Failed to export PDF: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
        }
    }
    
    /**
     * Exports evidence to Word document.
     */
    private void exportToWord() {
        if (evidencePanel.getEvidenceCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "No evidence to export. Capture some screenshots first.",
                "No Evidence",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to Word Document");
        fileChooser.setSelectedFile(new File(getDefaultFileName() + ".docx"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Word Documents", "docx"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".docx")) {
                file = new File(file.getAbsolutePath() + ".docx");
            }
            
            try {
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                WordExporter exporter = new WordExporter();
                exporter.export(evidencePanel.getEvidenceList(), file, sessionTitleField.getText());
                
                JOptionPane.showMessageDialog(this,
                    "Word document exported successfully!\n" + file.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Open the file
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Failed to export Word document: " + e.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            } finally {
                setCursor(Cursor.getDefaultCursor());
            }
        }
    }
    
    /**
     * Generates a default filename based on session title and date.
     */
    private String getDefaultFileName() {
        String title = sessionTitleField.getText().trim();
        if (title.isEmpty()) {
            title = "QA_Evidence";
        } else {
            title = title.replaceAll("[^a-zA-Z0-9]", "_");
        }
        
        String date = java.time.LocalDate.now().toString();
        return title + "_" + date;
    }
    
    /**
     * Handles application exit with confirmation.
     */
    private void handleExit() {
        if (evidencePanel.getEvidenceCount() > 0) {
            int result = JOptionPane.showConfirmDialog(this,
                "You have " + evidencePanel.getEvidenceCount() + " captures.\n" +
                "Would you like to export before exiting?",
                "Export Before Exit?",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (result == JOptionPane.YES_OPTION) {
                // Show export options
                String[] options = {"Export to PDF", "Export to Word", "Exit Without Saving"};
                int choice = JOptionPane.showOptionDialog(this,
                    "Choose export format:",
                    "Export",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);
                
                if (choice == 0) {
                    exportToPdf();
                } else if (choice == 1) {
                    exportToWord();
                }
                // Then exit
                shutdown();
            } else if (result == JOptionPane.NO_OPTION) {
                shutdown();
            }
            // Cancel - don't exit
        } else {
            shutdown();
        }
    }
    
    /**
     * Shuts down the application.
     */
    private void shutdown() {
        if (hotkeyListener != null) {
            hotkeyListener.unregister();
        }
        dispose();
        System.exit(0);
    }
    
    /**
     * Sets the hotkey listener.
     */
    public void setHotkeyListener(GlobalHotkeyListener listener) {
        this.hotkeyListener = listener;
    }
    
    /**
     * Creates a simple app icon.
     */
    private Image createAppIcon() {
        BufferedImage icon = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = icon.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillRoundRect(4, 4, 56, 56, 12, 12);
        
        // Camera icon
        g2d.setColor(Color.WHITE);
        g2d.fillRoundRect(14, 20, 36, 28, 6, 6);
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillOval(24, 26, 16, 16);
        g2d.setColor(Color.WHITE);
        g2d.fillOval(28, 30, 8, 8);
        
        // Flash
        g2d.setColor(Color.WHITE);
        g2d.fillRect(20, 14, 8, 6);
        
        g2d.dispose();
        return icon;
    }
}
