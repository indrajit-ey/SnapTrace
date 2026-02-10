package com.qaevidence.export;

import com.qaevidence.capture.Evidence;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exports evidence to PDF format.
 */
public class PdfExporter {
    
    private static final float MARGIN = 50;
    private static final float TITLE_FONT_SIZE = 24;
    private static final float HEADER_FONT_SIZE = 14;
    private static final float BODY_FONT_SIZE = 11;
    private static final float LINE_HEIGHT = 14;
    
    /**
     * Exports evidence list to a PDF file.
     */
    public void export(List<Evidence> evidenceList, File outputFile, String sessionTitle) throws IOException {
        try (PDDocument document = new PDDocument()) {
            
            // Title page
            addTitlePage(document, sessionTitle, evidenceList.size());
            
            // Evidence pages
            int stepNumber = 1;
            for (Evidence evidence : evidenceList) {
                addEvidencePage(document, evidence, stepNumber);
                stepNumber++;
            }
            
            document.save(outputFile);
        }
    }
    
    private void addTitlePage(PDDocument document, String sessionTitle, int evidenceCount) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        
        try (PDPageContentStream content = new PDPageContentStream(document, page)) {
            float pageHeight = page.getMediaBox().getHeight();
            float pageWidth = page.getMediaBox().getWidth();
            
            // Title
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, TITLE_FONT_SIZE);
            content.newLineAtOffset(MARGIN, pageHeight - 150);
            content.showText("QA Evidence Report");
            content.endText();
            
            // Session title
            if (sessionTitle != null && !sessionTitle.isEmpty()) {
                content.beginText();
                content.setFont(PDType1Font.HELVETICA, HEADER_FONT_SIZE);
                content.newLineAtOffset(MARGIN, pageHeight - 180);
                content.showText("Session: " + sessionTitle);
                content.endText();
            }
            
            // Date
            content.beginText();
            content.setFont(PDType1Font.HELVETICA, BODY_FONT_SIZE);
            content.newLineAtOffset(MARGIN, pageHeight - 210);
            content.showText("Generated: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            content.endText();
            
            // Count
            content.beginText();
            content.setFont(PDType1Font.HELVETICA, BODY_FONT_SIZE);
            content.newLineAtOffset(MARGIN, pageHeight - 230);
            content.showText("Total Evidence Items: " + evidenceCount);
            content.endText();
            
            // Separator line
            content.setLineWidth(1);
            content.moveTo(MARGIN, pageHeight - 250);
            content.lineTo(pageWidth - MARGIN, pageHeight - 250);
            content.stroke();
        }
    }
    
    private void addEvidencePage(PDDocument document, Evidence evidence, int stepNumber) throws IOException {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        
        float pageHeight = page.getMediaBox().getHeight();
        float pageWidth = page.getMediaBox().getWidth();
        float usableWidth = pageWidth - 2 * MARGIN;
        
        try (PDPageContentStream content = new PDPageContentStream(document, page)) {
            float yPosition = pageHeight - MARGIN;
            
            // Step header
            String stepLabel = evidence.getStepNumber().isEmpty() 
                ? "Step " + stepNumber 
                : evidence.getStepNumber();
            
            content.beginText();
            content.setFont(PDType1Font.HELVETICA_BOLD, HEADER_FONT_SIZE);
            content.newLineAtOffset(MARGIN, yPosition);
            content.showText(stepLabel);
            content.endText();
            yPosition -= 20;
            
            // Timestamp
            content.beginText();
            content.setFont(PDType1Font.HELVETICA, BODY_FONT_SIZE);
            content.newLineAtOffset(MARGIN, yPosition);
            content.showText("Captured: " + evidence.getFormattedTime());
            content.endText();
            yPosition -= 30;
            
            // Screenshot
            BufferedImage screenshot = evidence.getScreenshot();
            PDImageXObject pdImage = LosslessFactory.createFromImage(document, screenshot);
            
            // Scale image to fit page width
            float imageWidth = usableWidth;
            float scale = imageWidth / screenshot.getWidth();
            float imageHeight = screenshot.getHeight() * scale;
            
            // Limit height to leave room for notes
            float maxImageHeight = pageHeight - 250;
            if (imageHeight > maxImageHeight) {
                imageHeight = maxImageHeight;
                scale = imageHeight / screenshot.getHeight();
                imageWidth = screenshot.getWidth() * scale;
            }
            
            content.drawImage(pdImage, MARGIN, yPosition - imageHeight, imageWidth, imageHeight);
            yPosition -= (imageHeight + 20);
            
            // Notes
            if (!evidence.getNotes().isEmpty()) {
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_BOLD, BODY_FONT_SIZE);
                content.newLineAtOffset(MARGIN, yPosition);
                content.showText("Notes:");
                content.endText();
                yPosition -= LINE_HEIGHT;
                
                content.beginText();
                content.setFont(PDType1Font.HELVETICA, BODY_FONT_SIZE);
                content.newLineAtOffset(MARGIN, yPosition);
                
                // Handle multi-line notes
                String[] lines = evidence.getNotes().split("\n");
                for (String line : lines) {
                    // Word wrap long lines
                    List<String> wrappedLines = wrapText(line, usableWidth, PDType1Font.HELVETICA, BODY_FONT_SIZE);
                    for (String wrappedLine : wrappedLines) {
                        content.showText(wrappedLine);
                        content.newLineAtOffset(0, -LINE_HEIGHT);
                    }
                }
                
                content.endText();
            }
        }
    }
    
    /**
     * Wraps text to fit within a specified width.
     */
    private List<String> wrapText(String text, float maxWidth, PDType1Font font, float fontSize) throws IOException {
        List<String> lines = new java.util.ArrayList<>();
        
        if (text == null || text.isEmpty()) {
            lines.add("");
            return lines;
        }
        
        String[] words = text.split(" ");
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            String testLine = currentLine.length() == 0 ? word : currentLine + " " + word;
            float textWidth = font.getStringWidth(testLine) / 1000 * fontSize;
            
            if (textWidth > maxWidth && currentLine.length() > 0) {
                lines.add(currentLine.toString());
                currentLine = new StringBuilder(word);
            } else {
                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            }
        }
        
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        return lines;
    }
}
