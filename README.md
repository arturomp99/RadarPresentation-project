# RadarPresentation-project

A Java desktop application that receives live air traffic (ADS-B) from a radar antenna and draws the aircraft on a map,
with a focus on the **Valencia TMA**

## Table of contents

- [About the project](#about-the-project)
- [Features](#features)
- [Installation, step by step](#installation-step-by-step)
- [Running the project](#running-the-project)
- [Using the map](#using-the-map)
- [Project structure](#project-structure)
- [Code standards and design patterns](#code-standards-and-design-patterns)
- [Known issues and troubleshooting](#known-issues-and-troubleshooting)
- [Roadmap](#roadmap)
- [License](#license)

## About the project

RadarPresentation connects to a **Beast** antenna. The antenna receives ADS-B messages (the position signals that
aircraft broadcast), the program decodes them, and each aircraft is drawn on a radar-style map.

- The course's live antenna is in the UPV lab (IP `158.42.40.45`, port `10003`). It only answers from the lab network or
  through the VPN.
- If the antenna is not reachable, the program can play back a recorded file of simulated traffic. **This simulated mode
  is the default**, so you can develop and test without the antenna.

## Features

- Aircraft are drawn as white squares that update as the data source reports them.
- Map layers: coastline, geographic regions, rivers and lakes, states and provinces, and urban areas with populated
  places.
- Each map layer can be shown or hidden from the **Layers** panel.
- Zoom and pan with the mouse. The map keeps its proportions when the window is resized.
- Simulated mode with recorded traffic (`trackfile.txt`), so no antenna is needed.
- TODO: ADD any more features which are implemented

## Installation, step by step

### Requirements

- **Java JDK 21.** The project needs this exact version. A JRE alone is not enough.
- **IntelliJ IDEA Community Edition.** Recommended, and required to run the main window
  (see [Known issues](#known-issues-and-troubleshooting)).

### Step 1: Download the project from GitHub

1. Open https://github.com/arturomp99/RadarPresentation-project in your browser.
2. Click the green **Code** button, then click **Download ZIP**.
3. Find the file `RadarPresentation-project-main.zip`, usually in your *Downloads* folder.
4. Extract it. On Windows, right-click the file and choose **Extract All…**. On macOS, double-click it.
5. Move the extracted folder `RadarPresentation-project-main` somewhere easy to find, such as *Documents*.

To get a newer version later, download the ZIP again and extract it.

### Step 2: Open the project in IntelliJ IDEA

1. Open IntelliJ and click **Open**. Select the `RadarPresentation-project-main` folder (the one that contains
   `pom.xml`) and click **OK**. If asked, click **Trust Project**.
2. If a message *Maven project detected* appears, click **Load Maven Project**. Wait for the progress bar at the bottom
   to finish. This needs internet the first time.
3. Check the Java version: **File → Project Structure → Project**. Under **SDK**, select **21**. Set **Language level**
   to **21**.

> **Using another IDE?** Eclipse, VS Code and NetBeans can open and compile the project. In Eclipse, use **File →
> Import → Maven → Existing Maven Projects**. In VS Code, install the *Extension Pack for Java* and use **File → Open
> Folder**. In NetBeans, use **File → Open Project**. The main window only runs from IntelliJ for now
> (see [Known issues](#known-issues-and-troubleshooting)).

## Running the project

### Run from IntelliJ IDEA

1. Open `src/main/java/org/example/Main.java`.
2. Click the green ▶ icon next to `main` and choose **Run 'Main.main()'**.
3. After a moment, white squares appear and move on the map. These are simulated aircraft. Close the window to stop.

### Other editors

It must be similar to IntelliJ IDEA => run the MAIN class

### Use the live antenna (UPV lab only)

By default the program uses simulated traffic. To use the real antenna:

1. Open `Main.java` and change line 15 to `private static final boolean IS_ANTENNA_EMULATED = false;`.
2. Make sure you are on the UPV lab network or the VPN, then run the project.
3. When you finish, set the value back to `true`.

Outside the lab, the window still opens, but no aircraft appear.

## Project structure

```
RadarPresentation-project/
├── pom.xml                              Maven file: Java version and libraries
├── lib/                                 Local JARs (lib1090, TrafficGenerator). Do not delete or rename.
├── docs/
│   └── TrafficGenerator.md              Reference for the TrafficGenerator library
├── src/main/
│   ├── java/org/example/
│   │   ├── Main.java                    Entry point: opens the window and starts the traffic source
│   │   ├── MainForm.java                The main window (singleton)
│   │   ├── MainForm.form                Window layout, edited with the IntelliJ GUI Designer
│   │   ├── GraphicalComponents/         Everything drawn on screen
│   │   │   ├── VisualizationCanvas.java Map area; stacks the traffic and map layers
│   │   │   ├── TrafficLayer.java        Receives aircraft and keeps one plot per aircraft
│   │   │   ├── TrafficPlot.java         Draws one aircraft
│   │   │   ├── MapLayer.java            Groups the map files into named layers
│   │   │   ├── MapPlot.java             Loads one GeoJSON map file and draws it
│   │   │   ├── LayerTree.java           Builds the Layers checkbox list
│   │   │   ├── LayerTreeRenderer.java   Draws each row of that list
│   │   │   └── LayerItem.java           Data of one row (name, layer, checked state)
│   │   └── utils/
│   │       ├── PositionGraphic.java     Converts latitude/longitude into screen pixels; zoom and pan state
│   │       └── MapNavigator.java        Mouse control: zoom, pan and reset
│   └── resources/                       Map data (Natural Earth GeoJSON, a raster .tif) and trackfile.txt
└── AGENTS.md                            Notes for AI coding assistants
```

### How the pieces work together

1. The **data source** (the antenna, or `trackfile.txt` in simulated mode) runs in its own thread. It calls
   `TrafficLayer` whenever an aircraft appears, moves or disappears.
2. `TrafficLayer` passes that work to the screen thread, then creates, moves or removes the matching `TrafficPlot`.
3. `PositionGraphic` converts each latitude/longitude into a pixel position. The map files use the same conversion, so
   the map and the aircraft line up.
4. `MapNavigator` handles zoom and pan. It then tells the layers to redraw at the new view.

## Code standards and design patterns

### Code standards

- **Language:** Java 21. Names of classes, methods and variables are in English. Comments may be in Spanish or English.
- **Naming:** `PascalCase` for classes, `camelCase` for methods and variables, `UPPER_SNAKE_CASE` for constants (for
  example `POINT_RADIUS`). One public class per file, and the file name matches the class name.
- **Packages:** drawing code goes in `GraphicalComponents`. Helpers and coordinate maths go in `utils`.
- **Threads:** Swing components may only be changed on the *Event Dispatch Thread* (EDT). Antenna callbacks arrive on
  another thread, so wrap UI work in `SwingUtilities.invokeLater(...)`.
- **Missing data:** aircraft do not send every field. Check `isPositioned()`, `Optional` values and `null` before using
  them.
- **Comments:** explain *why* the code does something, not *what* it does.
- **Do not hand-edit** the generated layout in `MainForm.form`. Use the IntelliJ GUI Designer instead. Do not edit
  `target/` or `.idea/`.
- **Do not change** the `<systemPath>` entries in `pom.xml` or the JARs in `lib/`.

## Roadmap

Planned features, taken from the TODO notes in `Main.java`. None of these are finished yet:

1. Draw the **Valencia TMA** on the map.
2. Draw the **entry points**.
3. Draw the **STAR routes** (aerovías) from the entry points to the IAFs.
4. Identify whether an aircraft is following a STAR route, and which one.
5. Identify each aircraft's destination.
6. Estimate the ETA from ground speed and sort the aircraft by arrival.

## License

This is an academic project. No license has been chosen yet.
