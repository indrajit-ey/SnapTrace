package com.qaevidence.ui;

import com.qaevidence.capture.Evidence;
import com.qaevidence.capture.ScreenCapture;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * A card component that displays a single evidence item with thumbnail and notes.
 */
public class CaptureCard extends JPanel {
    
    private static final int THUMBNAIL_WIDTH = 200;
    private static final int THUMBNAIL_HEIGHT = 150;
    
    private final Evidence evidence;
    private final JTextArea notesArea;
    private final JTextField stepField;
    private final Consumer<Evidence> onDelete;
    
    public CaptureCard(Evidence evidence, int index, Consumer<Evidence> onDelete) {
        this.evidence = evidence;
        this.onDelete = onDelete;
        
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        setBackground(Color.WHITE);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));
        
        // Header with step number and timestamp
        JPanel headerPanel = new JPanel(new BorderLayout(5, 0));
        headerPanel.setOpaque(false);
        
        JLabel indexLabel = new JLabel("Step " + (index + 1));
        indexLabel.setFont(indexLabel.getFont().deriveFont(Font.BOLD, 14f));
        
        JLabel timeLabel = new JLabel(evidence.getFormattedTime());
        timeLabel.setForeground(Color.GRAY);
        
        stepField = new JTextField(evidence.getStepNumber(), 10);
        stepField.setToolTipText("Custom step label (optional)");
        stepField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                evidence.setStepNumber(stepField.getText());
            }
        });
        
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftHeader.setOpaque(false);
        leftHeader.add(indexLabel);
        leftHeader.add(new JLabel(" | "));
        leftHeader.add(new JLabel("Label:"));
        leftHeader.add(stepField);
        
        headerPanel.add(leftHeader, BorderLayout.WEST);
        headerPanel.add(timeLabel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);
        
        // Center panel with thumbnail and notes
        JPanel centerPanel = new JPanel(new BorderLayout(10, 0));
        centerPanel.setOpaque(false);
        
        // Thumbnail
        BufferedImage thumbnail = ScreenCapture.createThumbnail(
            evidence.getScreenshot(), THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT);
        JLabel thumbnailLabel = new JLabel(new ImageIcon(thumbnail));
        thumbnailLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        thumbnailLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        thumbnailLabel.setToolTipText("Click to view full size");
        thumbnailLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showFullImage();
            }
        });
        
        centerPanel.add(thumbnailLabel, BorderLayout.WEST);
        
        // Notes area
        JPanel notesPanel = new JPanel(new BorderLayout(0, 5));
        notesPanel.setOpaque(false);
        
        JLabel notesLabel = new JLabel("Notes:");
        notesLabel.setFont(notesLabel.getFont().deriveFont(Font.BOLD));
        
        notesArea = new JTextArea(evidence.getNotes(), 5, 30);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            new EmptyBorder(5, 5, 5, 5)
        ));
        notesArea.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                evidence.setNotes(notesArea.getText());
            }
        });
        
        notesPanel.add(notesLabel, BorderLayout.NORTH);
        notesPanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);
        
        centerPanel.add(notesPanel, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);
        
        // Delete button
        JButton deleteBtn = new JButton("✕ Remove");
        deleteBtn.setForeground(new Color(180, 50, 50));
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(e -> {
            int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove this capture?",
                "Confirm Removal",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (result == JOptionPane.YES_OPTION) {
                onDelete.accept(evidence);
            }
        });
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(deleteBtn);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Shows the full-size image in a dialog.
     */
    private void showFullImage() {
        BufferedImage fullImage = evidence.getScreenshot();
        
        // Scale to fit screen if necessary
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int maxWidth = (int) (screenSize.width * 0.9);
        int maxHeight = (int) (screenSize.height * 0.9);
        
        BufferedImage displayImage;
        if (fullImage.getWidth() > maxWidth || fullImage.getHeight() > maxHeight) {
            displayImage = ScreenCapture.createThumbnail(fullImage, maxWidth, maxHeight);
        } else {
            displayImage = fullImage;
        }
        
        JDialog dialog = new JDialog(
            (Frame) SwingUtilities.getWindowAncestor(this),
            "Screenshot - " + evidence.getFormattedTime(),
            true
        );
        
        JLabel imageLabel = new JLabel(new ImageIcon(displayImage));
        JScrollPane scrollPane = new JScrollPane(imageLabel);
        
        dialog.add(scrollPane);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    /**
     * Saves the current notes to the evidence object.
     */
    public void saveNotes() {
        evidence.setNotes(notesArea.getText());
        evidence.setStepNumber(stepField.getText());
    }
    
    public Evidence getEvidence() {
        return evidence;
    }
}
