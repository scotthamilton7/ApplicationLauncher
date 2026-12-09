# Application Launcher

A clean, modern desktop application launcher built with Java Swing and styled using FlatLaf. It organises programs and shell commands into categorised cards with custom icons and launch arguments.

## Table of Contents

- [Features](#features)
- [Supported Languages](#supported-languages)
   - [Contributing a Translation](#contributing-a-translation)
- [Command-Line Arguments](#command-line-arguments)
- [Configuration](#configuration)
   - [CSV Structure](#csv-structure)
   - [Custom Icons](#custom-icons)
- [Prerequisites & Building](#prerequisites--building)
   - [Compiling and Running via Maven](#compiling-and-running-via-maven)
- [System Support](#system-support)
- [Attributions & Licenses](#attributions--licenses)
- [Disclaimers](#disclaimers)

## Features

- **Modern Flat UI:** Sleek, consistent look and feel using the FlatLaf Light theme.
- **Category Organisation:** Categorise apps into dedicated views accessible via the sidebar navigation.
- **Responsive Layout:** Dynamic grid wrapping using `WrapLayout`, ensuring app cards reflow smoothly when the window is resized.
- **HiDPI-Ready Icons:** Custom `SharpImageIcon` implementation scales icons cleanly on high-resolution screens using display-level affine transformations.
- **Cross-Platform Path Support:** Standard configuration and cache path resolution across Linux/Unix, Windows, and macOS.
- **Simple CSV Configuration:** Populate and edit launcher items easily through an `apps.csv` configuration file.
- **In-App Configuration:** Configuration dialog to create, edit, and delete apps from the launcher.
- **Read-Only Mode:** Optionally lock down editing controls at startup using command-line arguments.

## Supported Languages

The display language can be configured in the application settings and currently supports:

- English
- Dutch
- French
- German
- Italian
- Spanish

Translation files are stored in `src/main/resources/i18n/` as `.properties` files.

> **Disclaimer:** Translations were generated using [DeepL](https://www.deepl.com/translator) and may contain inaccuracies. Corrections and additional language contributions are welcome.

### Contributing a Translation

To add another language or improve an existing translation:

1. Copy `src/main/resources/i18n/messages.properties` to `messages_<lang>.properties` (e.g., `messages_pt.properties` for Portuguese) and translate the values.
2. Add the language to the `Language` enum in `src/main/java/io/github/scotthamilton7/applicationlauncher/i18n/Language.java` and open a pull request.

## Command-Line Arguments

| Argument    | Description                                                                                                                 | Default                    |
|-------------|-----------------------------------------------------------------------------------------------------------------------------|----------------------------|
| `--no-edit` | Launches the application in read-only mode, hiding the **New App** sidebar button and individual app configuration buttons. | Editing enabled            |

## Configuration

The application reads its launch entries from an `apps.csv` file located in your platform-specific config directory:

- **Linux/Unix:** `~/.config/io.github.scotthamilton7.applicationlauncher/apps.csv` (or `$XDG_CONFIG_HOME/...`)
- **Windows:** `%APPDATA%\io.github.scotthamilton7.applicationlauncher\apps.csv`
- **macOS:** `~/Library/Application Support/io.github.scotthamilton7.applicationlauncher/apps.csv`

### CSV Structure

The `apps.csv` file uses a header row followed by comma-separated records with **7 fields**:

```
id,name,description,command,arguments,icon,category
```

|Column|Description|Example|
|---|---|---|
|`id`|Unique string identifier|`firefox`|
|`name`|Application name shown on the card|`Firefox Web Browser`|
|`description`|Brief subtitle or summary|`Browse the World Wide Web`|
|`command`|Executable or binary command|`firefox`|
|`arguments`|Semicolon (`;`) separated CLI arguments|`--new-window;https://github.com`|
|`icon`|Cached icon file name (in the icon cache dir) or absolute file path|`firefox.png`|
|`category`|Category name under which the app appears|`Internet`|

Example `apps.csv`:
```
id,name,description,command,arguments,icon,category
firefox,Firefox Web Browser,Browse the World Wide Web,firefox,--new-window;https://github.com,firefox.png,Internet
```

### Custom Icons

To use custom icons:

1. Place the icon in the application's icon cache directory:
   - **Linux/Unix:** `~/.local/share/io.github.scotthamilton7.applicationlauncher/icons/` (or `$XDG_DATA_HOME/...`)
   - **Windows:** `%LOCALAPPDATA%\io.github.scotthamilton7.applicationlauncher\icons\`
   - **macOS:** `~/Library/Caches/io.github.scotthamilton7.applicationlauncher/icons/`
2. Reference the filename directly in the `icon` column of your `apps.csv`.
3. Alternatively, supply an absolute path to the image file. If left blank or unfound, a default play icon is used.



## Prerequisites & Building

- **Java Development Kit (JDK):** JDK 21 or later
- **Apache Maven:** 3.8 or later

### Compiling and Running via Maven

1. Build the project:
   ```bash
   mvn clean package
   ```

2. Run the application:
   ```bash
   mvn exec:java -Dexec.mainClass="io.github.scotthamilton7.applicationlauncher.Main"
   ```

3. To run with command-line arguments (such as `--no-edit`):
   ```bash
   mvn exec:java -Dexec.mainClass="io.github.scotthamilton7.applicationlauncher.Main" -Dexec.args="--no-edit"
   ```

**Note:** When running the application on a Linux desktop with a high resolution display with scaling set above 100%, I found it was better to run:
```bash
   mvn exec:java -Dexec.mainClass="io.github.scotthamilton7.applicationlauncher.Main" -Dsun.java2d.uiScale=2
```
Which scales the application GUI to 200%. Change the `uiScale=2` as required. (E.g. `uiScale=1.5` sets the scaling to 150%).

(If using an IDE like IntelliJ IDEA, open or import the root `pom.xml` as a Maven project. Dependencies and `src/main/resources` will be configured automatically. Then run `io.github.scotthamilton7.applicationlauncher.Main`.)


## System Support

Process launching (`Launcher.java`) is currently only set up for **Linux**.
Support for Windows and macOS will be added in the future.



## Attributions & Licenses

- **[FlatLaf](https://formdev.com):** Licensed under Apache License 2.0.
- **[WrapLayout](https://github.com/tips4java/tips4java):** Created by Rob Camick, licensed under the MIT License.
- **Icons:** Provided by [Icons8](https://icons8.com).

Full license terms can be viewed within the application under **About > View third-party licenses** or in the `NOTICE.txt` and `LICENSE.txt` files.



## Disclaimers

Some of this documentation has been partially generated using AI. All commands have been verified to work correctly.
