# CLAUDE.md

Read `AGENTS.md` first for the project context.

## Rules (must follow)

1. Read the rest of `AGENTS.md` before changing code. Also read the @README.md to have an overall picture of the
   project.
2. Do not delete or rename the JARs in `lib/`, and do not change the `<systemPath>` entries in `pom.xml`.
3. Change Swing components only on the EDT (`SwingUtilities.invokeLater`). Antenna callbacks run on another thread.
4. Get `MainForm` only through `MainForm.getInstance()`.
5. Compile with `mvn -q compile` before you finish. Fix any error you introduced.
6. Do not commit or push unless the user asks. Never commit `target/` or `.idea/`.

### MainForm.form

- Never hand-edit MainForm.form, use IntelliJ GUI Designer, `target/`, or `.idea/`
- If you are working outside of IntelliJ keep in mind that any changes made to MainForm.form or MainForm.java have to be
  compatible with IntelliJ GUI Designer

### Clean Code

- Keep a clean package structure
- Names of files, packages and variables have to be self-explanatory
- Keep classes and functions self-contained and apply separation of concerns
- We preferred short functions over big ones doing multiple things
- Add packages and subpackages if needed but always keep a logical folder structure

## Language

Write code in English unless specifically prompted the contrary

## Exceptions

- Unless prompted otherwise there is no need to write code that takes into account every possible exception
- Only consider the most relevant cases if the user doesn't specify the contrary
- Null-check aircraft data: not every aircraft sends every field.

## README

- After working on a new feature, update **only** the section "Features" of the @README.md
- Do not change anything else unless explicitly asked to