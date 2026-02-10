package com.qaevidence.ui;

import com.qaevidence.capture.Evidence;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * A scrollable panel that displays all captured evidence items.
 */
public class EvidencePanel extends JPanel {
    
    private final JPanel cardsContainer;
    private final List<Evidence> evidenceList;
    private final List<CaptureCard> cardList;
    private final JLabel emptyLabel;
    
    public EvidencePanel() {
        evidenceList = new ArrayList<>();
        cardList = new ArrayList<>();
        
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        
        // Cards container
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setBackground(new Color(245, 245, 245));
        
        // Empty state label
        emptyLabel = new JLabel(
            "<html><center>" +
            "<h2>No captures yet</h2>" +
            "<p>Press <b>Ctrl+Shift+S</b> to capture a screenshot</p>" +
            "<p>or use <b>Ctrl+PrintScreen</b></p>" +
            "</center></html>",
            SwingConstants.CENTER
        );
        emptyLabel.setForeground(Color.GRAY);
        
        // Scroll pane
        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        
        add(scrollPane, BorderLayout.CENTER);
        
        updateEmptyState();
    }
    
    /**
     * Adds a new evidence item to the panel.
     */
    public void addEvidence(Evidence evidence) {
        evidenceList.add(evidence);
        
        CaptureCard card = new CaptureCard(evidence, evidenceList.size() - 1, this::removeEvidence);
        cardList.add(card);
        
        cardsContainer.add(card);
        cardsContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        
        updateEmptyState();
        
        // Scroll to the new card
        SwingUtilities.invokeLater(() -> {
            cardsContainer.revalidate();
            cardsContainer.repaint();
            
            // Scroll to bottom
            JScrollPane scrollPane = (JScrollPane) getComponent(0);
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
    
    /**
     * Removes an evidence item from the panel.
     */
    public void removeEvidence(Evidence evidence) {
        int index = evidenceList.indexOf(evidence);
        if (index >= 0) {
            evidenceList.remove(index);
            CaptureCard card = cardList.remove(index);
            
            // Remove card and its spacer
            int componentIndex = index * 2;
            if (componentIndex < cardsContainer.getComponentCount()) {
                cardsContainer.remove(componentIndex); // Remove card
                if (componentIndex < cardsContainer.getComponentCount()) {
                    cardsContainer.remove(componentIndex); // Remove spacer
                }
            }
            
            // Re-index remaining cards
            refreshCards();
            updateEmptyState();
            
            cardsContainer.revalidate();
            cardsContainer.repaint();
        }
    }
    
    /**
     * Clears all evidence items.
     */
    public void clearAll() {
        evidenceList.clear();
        cardList.clear();
        cardsContainer.removeAll();
        
        updateEmptyState();
        cardsContainer.revalidate();
        cardsContainer.repaint();
    }
    
    /**
     * Refreshes all cards (re-creates them with updated indices).
     */
    private void refreshCards() {
        cardsContainer.removeAll();
        cardList.clear();
        
        for (int i = 0; i < evidenceList.size(); i++) {
            CaptureCard card = new CaptureCard(evidenceList.get(i), i, this::removeEvidence);
            cardList.add(card);
            cardsContainer.add(card);
            cardsContainer.add(Box.createRigidArea(new Dimension(0, 10)));
        }
    }
    
    /**
     * Updates the empty state display.
     */
    private void updateEmptyState() {
        if (evidenceList.isEmpty()) {
            cardsContainer.add(emptyLabel);
        } else {
            cardsContainer.remove(emptyLabel);
        }
    }
    
    /**
     * Saves all notes in the cards.
     */
    public void saveAllNotes() {
        for (CaptureCard card : cardList) {
            card.saveNotes();
        }
    }
    
    /**
     * Gets all evidence items.
     */
    public List<Evidence> getEvidenceList() {
        saveAllNotes();
        return new ArrayList<>(evidenceList);
    }
    
    /**
     * Gets the count of evidence items.
     */
    public int getEvidenceCount() {
        return evidenceList.size();
    }
}
