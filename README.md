
EventLook is a standalone JavaFX Maven application that allows you to look up Windows Event Codes. Simply enter an event code, and the app displays the event type and detailed description.

Features:
- Lookup Windows Event Codes quickly.
- Displays event type and detailed description.
- Built with Java + JavaFX using Maven.
- Lightweight, standalone, and easy to run.

Project Structure:
eventlook/
├── src/
│   ├── main/java/
│   │   └── com/example/eventlook/
│   │       ├── Main.java        # JavaFX entry point
│   │       └── EventLookup.java # Lookup logic
│   ├── main/resources/         # Any images or config files
│   └── test/java/              # Optional test classes
├── pom.xml                     # Maven configuration
├── .gitignore                  # Files/folders to ignore
└── README.md

Dependencies:
- Java 17+
- JavaFX 20 (managed via Maven)

How to Run:
Since this is a Maven JavaFX project, you should run it using the JavaFX Maven plugin:

1. **Using Maven from command line:**
<code>mvn clean javafx:run</code>

2. **Using Eclipse:**
- Right-click the project → Run As → Maven Build…
- Set Goals to <code>javafx:run</code>
- Click Run

This ensures all JavaFX modules are correctly included at runtime.

Future Improvements:
- Add search history for event codes.
- Include event categories (System, Security, Application).
- Add export feature to save results to CSV.
- Improve GUI design and user experience.

