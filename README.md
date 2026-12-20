# AstraCode

Offline Windows learning app for five languages. Each course has three introductory topics with step-by-step explanations, adjustable simulations and prediction exercises. The examples are authored snippets and the evaluator uses a fixed lesson model. There is no general-purpose compiler or remote AI service.

![AstraCode home](docs/english-home.png)

![Practice workspace](docs/english-practice.png)

## Run and build

Use Windows x64, JDK 25 and the Maven wrapper. Open this folder in VS Code. Double-click `run.cmd` or use PowerShell.

```powershell
.\mvnw.cmd test
.\mvnw.cmd javafx:run
.\mvnw.cmd "-Dtest=ScreenCheck" test
```

ScreenCheck opens JavaFX on the local desktop with an isolated temporary database. It saves screenshots in target. Internet access is needed for uncached Maven dependencies. Set JAVA_HOME to the JDK folder for packaging, put WiX Toolset 3.14 on PATH, and run the following from PowerShell.

```powershell
.\package.ps1
```

The build uses jpackage and the Launcher entry point. Keep the portable AstraCode folder intact. Its executable depends on app and runtime subdirectories. The installer and the portable build are generated in dist/Navi. Repeated builds create a dated subfolder. Before publishing, install and uninstall on a clean Windows 10/11 machine without Java, then attach the verified installer to a v1.0.0 GitHub Release.

## Visual assets

Navi and the six A symbols are rendered into transparent layers using tools/navi.cjs. The app animates these layers directly with JavaFX. On the login screen, click the play button to preview the output of a greeting. No user code is executed. Select a logo in Profile. The executable and Windows shortcut keep the Navi mark. Language marks are from [Devicon v2.17.0](https://github.com/devicons/devicon/tree/v2.17.0/icons) under the [included MIT license](src/main/resources/icons/LICENSE-Devicon.txt). The marks identify their respective languages. They are bundled for offline use. Source SVG files are in tools/devicon. The committed PNGs require no additional tools at runtime. To regenerate them, run tools/graphics.cjs followed by tools/navi.cjs with Node, playwright-core and Edge. The second step replaces legacy branding.

## Data and features

A single local account per Windows user. The file is `%USERPROFILE%\.astracode\study.db`. All SQL lives in the db package. The schema and columns are in [the proposal](PROPOSAL.md).

| Table | Purpose | Links |
|---|---|---|
| users | Account verifier, key salt, lockout and display settings | id = 1 |
| lessons | 15 stable topic identifiers | primary key id |
| notes | Encrypted title and body, date | users and lessons |
| progress | Answers, first solution date, bookmarks and last visit | unique user and lesson pair |

Opening Notes joins notes to lessons. The table supports add, edit, confirmed delete and local search after decryption. The Progress report counts unique first solutions by date and calculates correct attempts divided by total attempts. Backups use SQLite VACUUM INTO. Restore checks the copied database and schema before replacing the local file. Only note titles and bodies are encrypted. Identity, course metadata and progress remain readable. Keep the original password.

## Project materials

- [Repository](https://github.com/sakievamadina289-svg/AstraCode)
- [Capstone status and evidence](CAPSTONE.md)

- [M1 proposal](docs/AstraCode-M1.pdf)
- [Illustrated Windows guide](docs/AstraCode-Guide.pdf)
- [AI log](AI_LOG.md)
- [Russian walkthrough for code review](WALKTHROUGH-RU.md)
- [Demo and presentation outline](DEMO.md)

The student-narrated screencast, final slides, clean Windows installation check, instructor access and the GitHub Release and Moodle submission are outstanding. No screencast URL is available yet.
