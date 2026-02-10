# QA Evidence Capture Tool

A Java GUI application for capturing manual QA testing evidence. Take screenshots during your testing sessions and export them as professional PDF or Word documents with notes and timestamps.

## Features

- **Global Hotkey Capture**: Press `Ctrl+Shift+S` or `Ctrl+PrintScreen` to capture screenshots from any application
- **Evidence Gallery**: View all captured screenshots in a scrollable panel
- **Add Notes**: Add descriptions and notes to each capture
- **Custom Labels**: Label each step for better organization
- **Export to PDF**: Generate professional PDF reports with all evidence
- **Export to Word**: Generate .docx documents that can be edited
- **Session Management**: Name your testing session for better organization

## Requirements

- Java 11 or higher
- Windows OS (for global hotkey support)
- Maven 3.6+ (for building)

## Building

```bash
cd qa-evidence-capture
mvn clean package
```

This creates a fat JAR with all dependencies at:
```
target/qa-evidence-capture-1.0.0.jar
```

## Running

```bash
java -jar target/qa-evidence-capture-1.0.0.jar
```

Or on Windows, you can double-click the JAR file if Java is properly configured.

## Usage

1. **Start the application** - A welcome dialog explains the basic usage
2. **Enter a session title** (optional) - This will appear in your exported documents
3. **Browse your application** - Navigate to the pages/screens you want to test
4. **Capture screenshots** - Press `Ctrl+Shift+S` to capture the current screen
5. **Add notes** - Click on each capture and add relevant notes
6. **Export** - When done, click "Export PDF" or "Export Word" to generate your evidence document

## Keyboard Shortcuts

| Shortcut | Action |
|----------|--------|
| `Ctrl+Shift+S` | Capture screenshot |
| `Ctrl+PrintScreen` | Capture screenshot (alternative) |

## Project Structure

```
qa-evidence-capture/
├── pom.xml                          # Maven build configuration
├── README.md                        # This file
└── src/main/java/com/qaevidence/
    ├── QAEvidenceCapture.java       # Main entry point
    ├── capture/
    │   ├── Evidence.java            # Evidence data model
    │   ├── GlobalHotkeyListener.java # Global keyboard hook
    │   └── ScreenCapture.java       # Screenshot functionality
    ├── export/
    │   ├── PdfExporter.java         # PDF export
    │   └── WordExporter.java        # Word export
    └── ui/
        ├── CaptureCard.java         # Individual capture display
        ├── EvidencePanel.java       # Gallery of captures
        └── MainFrame.java           # Main application window
```

## Dependencies

- **JNativeHook** - Global keyboard hook support
- **Apache PDFBox** - PDF generation
- **Apache POI** - Word document generation
- **FlatLaf** - Modern look and feel

## Troubleshooting

### Global hotkeys not working
- Make sure no other application is using the same hotkey
- Try running the application as administrator
- Use the "Capture Now" button as an alternative

### Large screenshots
- The tool automatically scales images to fit in documents
- For multi-monitor setups, all screens are captured

## License

This tool is provided as-is for QA testing purposes.
