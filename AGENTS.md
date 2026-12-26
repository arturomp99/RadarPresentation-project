# AGENTS.md — Project Instructions

Instructions for AI coding agents (OpenCode, etc.) working in this repository. **Edit this file freely** — it is the
single source of truth for project context.

---

## 1. What this project is

**RadarPresentation** is a Java Swing desktop application that receives live air traffic (ADS-B) from a remote "Beast"
antenna and plots aircraft on a radar-like map, with a focus
on **Valencia TMA** (entry points, STAR routes, arrival sequencing).

Academic project for the *Sistemas de Gestión de Vuelo* (Flight Management Systems) course.

## 2. Tech stack

| Item        | Value                                            |
|-------------|--------------------------------------------------|
| Language    | Java 21                                          |
| Build tool  | Maven (no plugins configured yet — run from IDE) |
| UI          | Swing + IntelliJ GUI Designer (`.form` files)    |
| Domain libs | Local JARs under `lib/` (Maven `system` scope)   |

### Local JARs (`lib/`)

- `lib1090-4.1.1-fat.jar` — ADS-B / Mode-S decoding (`antenna.*`, `traffic.*` packages).
- `TrafficGenerator-beast-v6.jar` — traffic source/generator (Beast protocol).
- These are **not** in any repository: do not delete or replace them, and keep the
  `<systemPath>` entries in `pom.xml` pointing at `lib/`.

## 3. Build & run

```bash
mvn -q compile        # compile
mvn -q clean package  # build jar
mvn -q clean          # remove target/
```

- The app is normally **run from the IDE** (IntelliJ): run `org.example.Main`.
- Entry point: `Main.main()` — creates the `MainForm` singleton and connects the antenna:
  `new AntennaBeast("158.42.40.45", 10003, "TCP", null, plotTrafficListener)`.
  That IP is the UPV lab antenna (TCP port 10003). If unreachable (outside lab/VPN),
  the app still opens but receives no traffic — consider `TrafficGenerator` as a local
  fallback source for development.

## 4. Architecture / current state

```
Main
 ├─ MainForm (SINGLETON, IntelliJ GUI Designer: MainForm.form)
 │   ├─ MainPanel (JSplitPane)
 │   │   ├─ SideMenu
 │   │   └─ MapVisualization  ── BorderLayout ── MapCanvas (center)
 │   └─ frame (JFrame)
 ├─ PlotTrafficListener (implements traffic.TrafficListener)
 │   ├─ putTraffic(Traffic)      → TODO: draw new aircraft
 │   ├─ updateTraffic(Traffic)   → TODO: redraw aircraft
 │   ├─ removeTraffic(Traffic)   → TODO: erase aircraft
 │   └─ stop()
 └─ AntennaBeast (from lib1090) — feeds traffic callbacks
```

- `MapCanvas extends JPanel` — currently only paints a black background; all map
  drawing (traffic plots, TMA, routes) goes here via `paintComponent(Graphics g)`.
- `TrafficCollection` — empty stub, intended as the live-traffic store keyed by aircraft ID.

## 5. Domain context

- Traffic data model: `traffic.Traffic` holds all common aircraft attributes;
  `traffic.TrafficBeast` adds Beast-antenna-specific fields. **Not every aircraft
  transmits every field** — always null-check attributes.
- Key domain concepts: TMA Valencia, entry points, aerovías (STAR routes) from entry
  points to IAFs, aircraft-to-route identification, ETA estimation from ground speed.
- Useful data sources mentioned in `Main.java`: AENA/AENAire AIP (ENR 3.2 — e.g.
  https://aip.enaire.es/AIP/#ENR%203), NOAA maps, Eurocontrol, https://insignia.enaire.es/.
  Contact person for maps: **Ángel Rodas**.

## 6. Roadmap / TODO (from notes in Main.java)

1. Draw the **Valencia TMA** on the map.
2. Draw the **entry points**.
3. Draw **aerovías (STAR routes)** from entry points to the IAFs.
4. Identify whether an aircraft follows an aerovía, and which one.
5. Identify each aircraft's destination.
6. From ground speed, estimate ETA and sort aircraft by arrival.

## 7. Conventions & rules for agents

- **Language**: code identifiers in English; comments may be in Spanish or English.
- **`.form` files**: `MainForm.form` is managed by the IntelliJ GUI Designer. Do not
  hand-edit generated layout code; make GUI changes through the designer or keep them
  minimal and consistent with the existing pattern (see how `VisualizationCanvas` is injected into
  `MapVisualization` from Java).
- `MainForm` is a **singleton** — always get it via `MainForm.getInstance()`.
- Keep new UI drawing code inside `GraphicalComponents`, traffic handling inside
  `Traffic`, respecting the existing package layout.
- Swing rule: UI updates must happen on the EDT (`SwingUtilities.invokeLater`); traffic
  callbacks from the antenna arrive on a **non-EDT thread** — bridge carefully (e.g. buffered positions + `repaint()`).
- `target/` and `.idea/` are generated — never edit them, never commit them.

## 8. Free-form context (write anything here)

<!-- Add anything an agent should know: course deadlines, exam notes, teacher
     preferences, hardware constraints, screenshots, terminology, etc. -->

- _(empty — add your own notes)_
