# SwingX Modern (2.3-SNAPSHOT)

**SwingX Modern** is a modernized, multi-module Java Swing component library preserving the `org.jdesktop.swingx` API and component ecosystem while adding full compatibility with **Java 17, 21, and 26**, **Apache NetBeans**, **Eclipse IDE**, **Windows and Linux**, **optional FlatLaf theming**, **NetBeans Palette & GUI Builder metadata**, **JUnit 5 testing**, and reproducible **Maven Wrapper** builds.

> Para documentação em Português (Brasil), consulte [`README-PT-BR.md`](README-PT-BR.md).

---

## Key Features

- **Java 17 Bytecode Compatibility Across Modern JDKs**: Compiles with `maven.compiler.release = 17` and builds cleanly on **JDK 17, JDK 21, and JDK 26**.
- **Full API Preservation**: Keeps original `org.jdesktop.swingx.*` packages, classes, constructors, events, and JavaBeans properties intact.
- **Optional FlatLaf Integration (`swingx-flatlaf`)**: Supports `FlatLightLaf`, `FlatDarkLaf`, `FlatIntelliJLaf`, and `FlatDarculaLaf` with automatic `ServiceLoader` discovery, HiDPI vector icons, theme-derived colors, and live runtime theme switching without restart.
- **NetBeans Palette & GUI Builder Ready**: Fixed JAR `META-INF/MANIFEST.MF` Java-Bean paths, complete `BeanInfo` classes, 16x16 & 32x32 icons, and verified no-argument constructors across all core components.
- **Modern `java.time` Calendar Interoperability**: `JavaTimeDateAdapter` plus `LocalDate`/`LocalDateTime` helpers on `JXDatePicker` and `JXMonthView` without breaking existing `java.util.Date` APIs.
- **Cross-Platform & Multi-IDE**: Opens directly from the root `pom.xml` in Apache NetBeans and Eclipse IDE; includes Maven Wrapper (`mvnw` / `mvnw.cmd`) and Linux/Windows build scripts.
- **Complete Distribution Artifacts**: Generates module JARs, `-sources.jar`, `-javadoc.jar`, aggregated `swingx-all`, and enterprise demo applications organized in `dist/`.

---

## Modules

| Module | Artifact ID | Responsibility |
|---|---|---|
| Commons | `swingx-common` | Base beans, graphics/paint/shape/OS utilities |
| AutoComplete | `swingx-autocomplete` | Auto-completion decorators for `JComboBox` and text components |
| Action | `swingx-action` | `ActionManager`, `BoundAction`, `TargetableAction` framework |
| Painters | `swingx-painters` | Composable `Painter` rendering hierarchy and effects |
| Graphics | `swingx-graphics` | Blend composites, color utilities, geometric shapes |
| PLAF | `swingx-plaf` | `LookAndFeelAddons`, `UIManagerExt`, LAF addon SPI |
| Core | `swingx-core` | `JXTable`, `JXTreeTable`, `JXDatePicker`, `JXMonthView`, `JXTaskPane`, `JXSearchField`, `JXStatusBar`, etc. |
| Traversal | `swingx-traversal` | Tree/hierarchy traversal iterators |
| BeanInfo | `swingx-beaninfo` | JavaBeans metadata, property editors, and 16x16/32x32 Palette icons |
| FlatLaf | `swingx-flatlaf` | Optional FlatLaf integration (`FlatLookAndFeelAddons`, `FlatSwingXSupport`, modern UI delegates) |
| Complete | `swingx-all` | Aggregated single library JAR with merged `META-INF/services` and Java-Bean manifest |
| Demos | `swingx-demos` | Enterprise `JXTable`, `JXTreeTable` Chart of Accounts, Calendar, Panels, and FlatLaf Showcase |
| Maven Support | `swingx-mavensupport` | `@JavaBean` annotation processor generating compliant `MANIFEST.MF` entries |
| Test Support | `swingx-testsupport` | Internal JUnit 5 test utilities and `@Visual` / `@Issue` tags |

---

## Quick Start

### 1. Build Locally

Linux / macOS:
```bash
./scripts/build-linux.sh
# or build + install into local ~/.m2 repository:
./scripts/build-all.sh
```

Windows:
```bat
scripts\build-windows.bat
REM or build + install into local .m2 repository:
scripts\build-all.bat
```

### 2. Use in Another Maven Project

After installing locally (`./mvnw install`), declare SwingX Core (and optionally `swingx-flatlaf` + FlatLaf):

```xml
<dependencies>
  <!-- Core SwingX components -->
  <dependency>
    <groupId>com.github.wumpz.swingx</groupId>
    <artifactId>swingx-core</artifactId>
    <version>2.3-SNAPSHOT</version>
  </dependency>

  <!-- Optional: FlatLaf integration -->
  <dependency>
    <groupId>com.github.wumpz.swingx</groupId>
    <artifactId>swingx-flatlaf</artifactId>
    <version>2.3-SNAPSHOT</version>
  </dependency>
  <dependency>
    <groupId>com.formdev</groupId>
    <artifactId>flatlaf</artifactId>
    <version>3.8</version>
  </dependency>
</dependencies>
```

Or use the single aggregated artifact (`swingx-all`) if you prefer one JAR containing all core modules and BeanInfo:

```xml
<dependency>
  <groupId>com.github.wumpz.swingx</groupId>
  <artifactId>swingx-all</artifactId>
  <version>2.3-SNAPSHOT</version>
</dependency>
```

### 3. Quick Code Example (FlatLaf + JXTable + JXDatePicker with `LocalDate`)

```java
import java.time.LocalDate;
import javax.swing.SwingUtilities;
import org.jdesktop.swingx.JXDatePicker;
import org.jdesktop.swingx.JXTable;
import org.jdesktop.swingx.plaf.flatlaf.FlatSwingXSupport;

public class Example {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            FlatSwingXSupport.installDark();

            JXTable table = new JXTable(10, 4);
            FlatSwingXSupport.configureEnterpriseTable(table);

            JXDatePicker picker = new JXDatePicker();
            picker.setLocalDate(LocalDate.now());
        });
    }
}
```

---

## Documentation Index

- [`README-PT-BR.md`](README-PT-BR.md) — Documentação principal em Português
- [`BUILD.md`](BUILD.md) — Complete Maven build, test, and artifact packaging guide
- [`BUILD-LINUX.md`](BUILD-LINUX.md) — Linux build instructions
- [`BUILD-WINDOWS.md`](BUILD-WINDOWS.md) — Windows build instructions
- [`NETBEANS.md`](NETBEANS.md) — Opening, compiling, testing, and running demos in Apache NetBeans
- [`PALETTE-NETBEANS.md`](PALETTE-NETBEANS.md) — Adding SwingX Modern components to the NetBeans GUI Builder Palette
- [`ECLIPSE.md`](ECLIPSE.md) — Importing and building in Eclipse IDE
- [`FLATLAF.md`](FLATLAF.md) — FlatLaf integration and live theme switching guide
- [`MIGRATION.md`](MIGRATION.md) — Migration guide from legacy SwingX 1.6 / 2.x
- [`CHANGELOG.md`](CHANGELOG.md) — Summary of all modernization changes

## License

Licensed under the **GNU Lesser General Public License (LGPL) v2.1** — see [`COPYING`](COPYING).
