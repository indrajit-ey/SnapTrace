package com.qaevidence.export;

import com.qaevidence.capture.Evidence;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Exports evidence to Word document format (.docx).
 */
public class WordExporter {
    
    private static final int MAX_IMAGE_WIDTH = 500; // Maximum width in pixels for the document
    
    /**
     * Exports evidence list to a Word document.
     */
    public void export(List<Evidence> evidenceList, File outputFile, String sessionTitle) throws IOException {
        try (XWPFDocument document = new XWPFDocument()) {
            
            // Title
            addTitle(document, "QA Evidence Report");
            
            // Session info
            if (sessionTitle != null && !sessionTitle.isEmpty()) {
                addParagraph(document, "Session: " + sessionTitle, false, true);
            }
            
            addParagraph(document, "Generated: " + LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), false, false);
            addParagraph(document, "Total Evidence Items: " + evidenceList.size(), false, false);
            
            // Separator
            addHorizontalLine(document);
            
            // Evidence items
            int stepNumber = 1;
            for (Evidence evidence : evidenceList) {
                addEvidenceSection(document, evidence, stepNumber);
                stepNumber++;
            }
            
            // Write to file
            try (FileOutputStream out = new FileOutputStream(outputFile)) {
                document.write(out);
            }
        }
    }
    
    private void addTitle(XWPFDocument document, String title) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);
        paragraph.setSpacingAfter(200);
        
        XWPFRun run = paragraph.createRun();
        run.setText(title);
        run.setBold(true);
        run.setFontSize(24);
        run.setFontFamily("Arial");
    }
    
    private void addParagraph(XWPFDocument document, String text, boolean bold, boolean large) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingAfter(100);
        
        XWPFRun run = paragraph.createRun();
        run.setText(text);
        run.setBold(bold);
        run.setFontSize(large ? 14 : 11);
        run.setFontFamily("Arial");
    }
    
    private void addHorizontalLine(XWPFDocument document) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setBorderBottom(Borders.SINGLE);
        paragraph.setSpacingAfter(200);
    }
    
    private void addEvidenceSection(XWPFDocument document, Evidence evidence, int stepNumber) throws IOException {
        // Step header
        String stepLabel = evidence.getStepNumber().isEmpty() 
            ? "Step " + stepNumber 
            : evidence.getStepNumber();
        
        XWPFParagraph headerPara = document.createParagraph();
        headerPara.setSpacingBefore(300);
        headerPara.setStyle("Heading2");
        
        XWPFRun headerRun = headerPara.createRun();
        headerRun.setText(stepLabel);
        headerRun.setBold(true);
        headerRun.setFontSize(14);
        headerRun.setFontFamily("Arial");
        
        // Timestamp
        XWPFParagraph timePara = document.createParagraph();
        XWPFRun timeRun = timePara.createRun();
        timeRun.setText("Captured: " + evidence.getFormattedTime());
        timeRun.setItalic(true);
        timeRun.setFontSize(10);
        timeRun.setColor("666666");
        timeRun.setFontFamily("Arial");
        
        // Screenshot
        addImage(document, evidence.getScreenshot());
        
        // Notes
        if (!evidence.getNotes().isEmpty()) {
            XWPFParagraph notesHeaderPara = document.createParagraph();
            notesHeaderPara.setSpacingBefore(100);
            
            XWPFRun notesHeaderRun = notesHeaderPara.createRun();
            notesHeaderRun.setText("Notes:");
            notesHeaderRun.setBold(true);
            notesHeaderRun.setFontSize(11);
            notesHeaderRun.setFontFamily("Arial");
            
            // Handle multi-line notes
            String[] lines = evidence.getNotes().split("\n");
            for (String line : lines) {
                XWPFParagraph notesPara = document.createParagraph();
                XWPFRun notesRun = notesPara.createRun();
                notesRun.setText(line);
                notesRun.setFontSize(11);
                notesRun.setFontFamily("Arial");
            }
        }
        
        // Separator between evidence items
        addHorizontalLine(document);
    }
    
    private void addImage(XWPFDocument document, BufferedImage image) throws IOException {
        XWPFParagraph imagePara = document.createParagraph();
        imagePara.setAlignment(ParagraphAlignment.CENTER);
        imagePara.setSpacingBefore(100);
        imagePara.setSpacingAfter(100);
        
        XWPFRun imageRun = imagePara.createRun();
        
        // Convert BufferedImage to byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        byte[] imageBytes = baos.toByteArray();
        
        // Calculate scaled dimensions
        int width = image.getWidth();
        int height = image.getHeight();
        
        if (width > MAX_IMAGE_WIDTH) {
            double scale = (double) MAX_IMAGE_WIDTH / width;
            width = MAX_IMAGE_WIDTH;
            height = (int) (height * scale);
        }
        
        // Add image to document
        try (InputStream is = new ByteArrayInputStream(imageBytes)) {
            imageRun.addPicture(
                is,
                XWPFDocument.PICTURE_TYPE_PNG,
                "screenshot.png",
                Units.toEMU(width),
                Units.toEMU(height)
            );
        } catch (Exception e) {
            throw new IOException("Failed to add image to document", e);
        }
    }
}
