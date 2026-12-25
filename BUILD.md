# Build Guide — SwingX Modern

## Prerequisites / Pré-requisitos

- **JDK 17, JDK 21, or JDK 26** (Oracle JDK, Eclipse Temurin, OpenJDK, Zulu, Corretto, etc.).
- **No pre-installed Maven required**: the project includes the official Apache Maven Wrapper (`mvnw` / `mvnw.cmd`) pinned to Maven `3.9.9`.
- Internet access on the first build to download Maven plugins and dependencies into your local `~/.m2/repository`.

---

## Standard Maven Commands / Comandos Maven Padrão

All commands are executed from the project root using relative paths:

```bash
# Clean and compile all modules (Java 17 bytecode release)
./mvnw clean compile

# Run unit tests (in environments with a GUI display)
./mvnw test

# Run unit tests in headless environments (CI/containers without X11/Wayland)
./mvnw -Pheadless test

# Package all JARs, -sources.jar, and -javadoc.jar
./mvnw clean package

# Install all artifacts into local Maven repository (~/.m2/repository)
./mvnw clean install

# Optional: Format Java/POM files with Spotless (opt-in only; never runs automatically)
./mvnw -Pformat verify
```

On Windows, replace `./mvnw` with `mvnw.cmd`.

---

## Automated Build Scripts / Scripts Automatizados

| Script | Platform | Action |
|---|---|---|
| `scripts/build-linux.sh` (or `./build-linux.sh`) | Linux / macOS | Verifies JDK >= 17, runs `./mvnw clean package`, populates `dist/` |
| `scripts/build-all.sh` (or `./build-all.sh`) | Linux / macOS | Runs full build, tests, populates `dist/`, and installs to `~/.m2` |
| `scripts\build-windows.bat` (or `build-windows.bat`) | Windows | Verifies `JAVA_HOME` / JDK >= 17, runs `mvnw.cmd clean package`, populates `dist\` |
| `scripts\build-all.bat` (or `build-all.bat`) | Windows | Runs full build, tests, populates `dist\`, and installs to local `.m2` |

---

## Output Directory Structure (`dist/`)

After running any build script, artifacts are organized into:

```text
dist/
├── jars/             # Individual module JARs + swingx-flatlaf + swingx-all
├── sources/          # Source JARs (-sources.jar) for IDE debugging
├── javadoc/          # Javadoc JARs (-javadoc.jar) for IDE hover docs
├── examples/         # Compiled SwingX demo JARs
└── documentation/    # Markdown manuals and LGPL license
```

---

## Headless vs. Visual Tests

Tests that require a desktop display are tagged with `@Visual` (JUnit 5 `@Tag("visual")`).
- **Desktop (with GUI)**: `./mvnw test` executes all automated tests.
- **Headless (CI / SSH / Docker)**: `./mvnw -Pheadless test` automatically sets `-Djava.awt.headless=true` and excludes `@Visual` tests (`-DexcludedGroups=visual`).

---

## Developing New Components

1. Create your component under `org.jdesktop.swingx` (in `swingx-core`) or in a new module.
2. Provide a **public no-argument constructor** and JavaBeans getters/setters firing `firePropertyChange(...)`.
3. Annotate the class with `@org.jdesktop.beans.JavaBean` so `JavaBeanProcessor` registers it in `META-INF/MANIFEST.MF`.
4. Add a matching `<ComponentName>BeanInfo` extending `BeanInfoSupport` in `swingx-beaninfo`, plus 16x16 and 32x32 PNG icons under `swingx-beaninfo/src/main/resources/org/jdesktop/swingx/resources/`.
5. Add FlatLaf defaults in `FlatLookAndFeelAddons` (in `swingx-flatlaf`) deriving all colors via `FlatThemeColors` (never hardcoded colors).
6. Add JUnit 5 tests verifying construction, bound properties, accessibility, and FlatLaf theme switching.
