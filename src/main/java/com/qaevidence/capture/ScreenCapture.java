package com.qaevidence.capture;

import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Handles screen capture functionality.
 */
public class ScreenCapture {
    
    private final Robot robot;
    
    public ScreenCapture() throws AWTException {
        this.robot = new Robot();
    }
    
    /**
     * Captures the entire screen.
     */
    public BufferedImage captureFullScreen() {
        Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        return robot.createScreenCapture(screenRect);
    }
    
    /**
     * Captures a specific rectangle area of the screen.
     */
    public BufferedImage captureArea(Rectangle area) {
        return robot.createScreenCapture(area);
    }
    
    /**
     * Captures all screens in a multi-monitor setup.
     */
    public BufferedImage captureAllScreens() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] screens = ge.getScreenDevices();
        
        // Calculate the total bounds of all screens
        Rectangle totalBounds = new Rectangle();
        for (GraphicsDevice screen : screens) {
            Rectangle bounds = screen.getDefaultConfiguration().getBounds();
            totalBounds = totalBounds.union(bounds);
        }
        
        return robot.createScreenCapture(totalBounds);
    }
    
    /**
     * Captures the primary screen only.
     */
    public BufferedImage capturePrimaryScreen() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice primaryScreen = ge.getDefaultScreenDevice();
        Rectangle bounds = primaryScreen.getDefaultConfiguration().getBounds();
        return robot.createScreenCapture(bounds);
    }
    
    /**
     * Creates a thumbnail of an image.
     */
    public static BufferedImage createThumbnail(BufferedImage original, int maxWidth, int maxHeight) {
        double widthRatio = (double) maxWidth / original.getWidth();
        double heightRatio = (double) maxHeight / original.getHeight();
        double ratio = Math.min(widthRatio, heightRatio);
        
        int newWidth = (int) (original.getWidth() * ratio);
        int newHeight = (int) (original.getHeight() * ratio);
        
        BufferedImage thumbnail = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = thumbnail.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return thumbnail;
    }
}
