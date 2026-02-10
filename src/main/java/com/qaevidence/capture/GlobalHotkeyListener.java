package com.qaevidence.capture;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Listens for global keyboard shortcuts to trigger screen captures.
 * Default hotkey: Ctrl+Shift+Space
 */
public class GlobalHotkeyListener implements NativeKeyListener {
    
    private final Runnable onCaptureTriggered;
    private boolean ctrlPressed = false;
    private boolean shiftPressed = false;
    
    public GlobalHotkeyListener(Runnable onCaptureTriggered) {
        this.onCaptureTriggered = onCaptureTriggered;
    }
    
    /**
     * Registers the global hotkey listener.
     */
    public void register() throws NativeHookException {
        // Disable JNativeHook logging
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.OFF);
        logger.setUseParentHandlers(false);
        
        GlobalScreen.registerNativeHook();
        GlobalScreen.addNativeKeyListener(this);
    }
    
    /**
     * Unregisters the global hotkey listener.
     */
    public void unregister() {
        GlobalScreen.removeNativeKeyListener(this);
        try {
            GlobalScreen.unregisterNativeHook();
        } catch (NativeHookException e) {
            // Ignore on shutdown
        }
    }
    
    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_CONTROL) {
            ctrlPressed = true;
        }
        if (e.getKeyCode() == NativeKeyEvent.VC_SHIFT) {
            shiftPressed = true;
        }
        
        // Check for Ctrl+Shift+Space
        if (ctrlPressed && shiftPressed && e.getKeyCode() == NativeKeyEvent.VC_SPACE) {
            onCaptureTriggered.run();
        }
        
        // Alternative: PrintScreen key
        if (e.getKeyCode() == NativeKeyEvent.VC_PRINTSCREEN) {
            if (ctrlPressed) { // Ctrl+PrintScreen
                onCaptureTriggered.run();
            }
        }
    }
    
    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        if (e.getKeyCode() == NativeKeyEvent.VC_CONTROL) {
            ctrlPressed = false;
        }
        if (e.getKeyCode() == NativeKeyEvent.VC_SHIFT) {
            shiftPressed = false;
        }
    }
    
    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {
        // Not used
    }
}
