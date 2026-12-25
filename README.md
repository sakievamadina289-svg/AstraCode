# AstraCode

[Windows download](https://github.com/sakievamadina289-svg/AstraCode/releases/tag/v1.0.0) · [User guide](docs/AstraCode-Guide.pdf) · [Demo plan](DEMO.md)

The capstone tag is v1.0.0. The product version is 2.17.0. The installer includes the Java runtime for the interface. Student programs use external language tools.

[Watch the narrated AstraCode demo on Google Drive (7 min 16 sec)](https://drive.google.com/file/d/1MUqMrJ4DvKU7LPqMZeI-vP_optAkQYrz/view?usp=sharing)

Offline Windows learning app for five languages. Each course has 32 basic lessons and 48 additional activities across 12 modules. The modules share goals across languages with language-specific code. Choose Lessons 33–80 from Home or Lessons. Each module has a prediction, ordering task, debugging task and independent project. The last two run as functions over 18 inputs. Beginner plans start at First output. Switch stages in Lessons. In the guided workshops, compare three inputs, complete numbered code fragments, predict the output and copy the full program after solving. One completed unit counts once even when repeated. The 20 project slots include shared learning tasks across languages. Final challenges cover a quiz score, order revenue, popular posts, missed step goals and game rewards. Guided exercises still use an authored lesson model. The separate Editor compiles or interprets full single-file programs locally. Navi matches common diagnostics using local rules. No remote AI service receives your source.

Choose **Trace code** in a lesson or experiment to follow the active example. In Predict, **Trace solution** becomes available after an attempt. Use Next and Back (arrow keys), Play and Pause (Space), Restart or 0.5× / 1× / 2× speed. The highlighted line shows which instruction produced the current variables. The console fills at the print step. The walkthrough uses authored snapshots for the five courses. It does not execute student input or debug arbitrary Editor programs.

![Tracing a variable with Navi](docs/walkthrough.gif)

### Adaptive practice

For an unfinished lesson, Navi uses the larger of the number of unsuccessful graded attempts and the sum of remembered error counts for that lesson. A first success with no recorded difficulties completes the lesson immediately. One difficulty triggers an independent prediction on a different input after the main task is solved. Two or more first trigger a short rule check. Correcting a prediction after a miss requires applying the rule to another input. Each lesson alternates between two transfer examples.

Use **Review theory** to revisit the explanation and **Resume practice** to return. Pending checks survive sign-out and backups. The main task and independent predictions count towards accuracy. Guided concept questions do not. Only completing the last required step awards lesson credit. Previously completed units keep their credit. The learning path still permits manual navigation. These are rules based on checked work, not an assessment of a learner's overall ability.

### Navi learning memory

Checked mistakes in practice, recall, guided statements and independent writing output are summarized in the local database. Each lesson and activity keeps its most recent difficulty, its consecutive count and whether it was corrected. Changing an answer without checking it does not count. This memory contains no answers, source code or conversation transcripts. It is included in database backups. Older backups start with empty memory.

Use **Progress → Try again** to revisit an unresolved difficulty for your current course. In a lesson, open Navi and choose **Give me a hint** for a short concept question. The checkpoint provides feedback without awarding lesson credit. For variable updates, conditions and loop bounds, the checkpoint uses a different scenario. Worked examples remain available in the separate walkthrough. Free-form chat uses a local language model and can make mistakes.

### Returning to your work

During a session the theory guide remembers the last step of each lesson. Notes keep a separate search and selection for each programming language. Searches match lesson titles as well as note titles and text. Progress shows first solves by day for the selected course over the last seven days.

Editor remembers the selection and caret for each language. Ctrl + S opens Save As. Save any source you want to keep before signing out. Program input and editor drafts stay in memory only. Profile changes follow you between tabs until saved, cancelled or signed out.

### Personal profile

Open the avatar at the top right and select Edit profile. Choose a nickname of up to 32 characters and an optional PNG or JPEG up to 15 MB. The preview uses a centered square crop. Save updates the profile and header. The original login stays the same. When no photo is set, the first letter of your nickname appears instead.

Only the 256 × 256 thumbnail and nickname are saved in the local database. These are readable in backups. The original image and its path are not stored. Use Profile → Data to back up or restore. Keep your original password to access encrypted notes. Restoring a backup made before profiles were added uses the login as the default nickname.

### First sign-in

Choose one language, a starting level, a 7, 14 or 30-day plan and 5, 10 or 15 minutes per day. Each answer advances automatically. Use the back arrow to revise an answer before saving. The optional three-question check uses code from your selected course and recommends a starting point. The result is a suggestion. Beginner starts at chapter 1, Intermediate at chapter 3, Advanced at chapter 7. Skipped lessons stay available and earn no credit. Existing accounts see setup once if no plan is saved.

One correct checked step or review meets the daily goal. Attempts can extend a streak without meeting the goal. Minutes are a planning aid, not a timer. Finish opens a summary and offers optional email setup. Course path shows chapter progress. Longer plans can include review days. An expired plan remains usable. Saving a plan or signing in opens the next unfinished lesson, or the final challenge when the plan is complete. Home shows the current chapter. To change the course or pace, open Profile → Change programming language. Select the same language to adjust the pace. Notes, bookmarks, solutions and statistics stay with each course. RU/EN only changes the interface language.

### Variables and transfer

Explore → Change → Predict → Write. A completed prediction is a lesson milestone, not proof of independent work. The Variables writing task runs learner statements with a supplied starting line for 6, 0 and 20. The transfer task uses battery levels 40, 0 and 20. Output checks cannot enforce a particular algorithm. A second prediction distinguishes a copy from an updated value. Numbers are checked automatically. Learners compare their own explanation with a model. The other 155 course slots use three separate runs with supplied input declarations, then require two predictions and a learner explanation. The function lesson accepts only a function body. A few tasks also use source checks for the requested technique. These checks are heuristics and may miss equivalent techniques. Independent completions persist separately from prediction milestones. Older progress is retained without inventing past independent work. All five final challenges test three inputs.

### Optional email reminders on Windows

Use Profile → Set up Gmail in the packaged Windows app. Choose a local time, enter your own Gmail address and a separate [Google app password](https://support.google.com/accounts/answer/185833), then select Enable email. Do not use your regular Google password. If your Google account does not support app passwords, skip this option. Lessons work without email.

After Gmail authentication, Windows Task Scheduler runs the packaged launcher with the reminder flag under the current signed-in user. The app can be closed. Delivery requires a running computer, an active Windows session and internet access. A successful delivery is recorded locally to avoid a second reminder that day. Review days, completed plans and days with a completed step are skipped. Offline delivery is not guaranteed.

Mail is sent through Gmail SMTP from your address to itself. It includes the course, next lesson and chosen minutes. The device stores the connection using Windows DPAPI separately from the study backup. Profile → Set up Gmail → Disable removes the saved connection and task. Disable before uninstalling or moving the portable folder. After a move, configure it again. You can also revoke the app password in Google.

![Choose daily minutes](docs/plan-minutes.png)

![Choose a language](docs/plan-language.png)

![Choose a level](docs/plan-level.png)

![Animated section navigation](docs/tabs.gif)

![AstraCode home](docs/english-home.png)

Navi reacts to answers and line checks. The first successful completion of a lesson or project shows a short overlay with course progress and the existing 10 XP award. Replaying a solved lesson does not grant a second reward.

![First project completion](docs/reward.gif)

![Practice workspace](docs/english-practice.png)

[20 independent exercises in Russian](PRACTICE-RU.md)

## Local editor

Choose Editor, select a language, write a full single-file program and press Ctrl + Enter.

RichTextFX provides the text editor and line numbers. Type a prefix or press Ctrl + Space to open completion. Select with the arrow keys and accept with Enter, Tab or a click. Escape dismisses the list. Try System.out.pr in Java, pri in Python, console.l in JavaScript, std::co in C++ and Console.Wr in C#. The editor recognizes common library calls, names in the open file and basic receiver types. Snippets include if, for and while. Suggestions are local heuristics without a language server or project-wide type analysis.

![Completion in the editor](docs/completion.png)

Choose Edit code in a lesson to load a complete example. Enter stdin before running. Run starts a fresh process. Stop or leaving the Editor cancels execution. Save as writes a UTF-8 source file outside the database. Drafts are in memory until sign-out. Do not put passwords or keys in sample code or input.

The installer includes a runtime for AstraCode itself. Running user programs additionally needs the selected tool on the Windows computer. The current implementation uses the JDK 25 source launcher, Python 3 in isolated UTF-8 mode, Node.js with CommonJS, g++ with C++20 or the .NET Framework C# compiler with a conventional static Main. Modern C# top-level statements and .NET SDK projects are outside this runner. JavaFX lessons remain available without the external tools.

Programs are **not sandboxed**. They run with the current Windows user permissions, including access to files and the network. Only use code you trust. Each run uses a temporary working directory and a reduced environment. Execution is limited to 10 seconds and 64 KiB of combined output. Separate build stages have a 30-second timeout each. Stop requests termination of the process and visible descendants. These limits do not isolate malicious code. Files created by programs outside the working folder or in subfolders may remain.

![Navi in the editor](docs/english-editor.png)

Run the optional Windows integration suite with all five tools installed using `mvnw.cmd "-Dtest=RunnerCheck,ScreenCheck,StorageTest,LanguageSupportTest" test`.

## Course data

The extended_work table stores practice history, first completion and review dates. daily_steps tracks the daily goal and independent_work stores successful basic coding milestones. Drafts and explanation text are not stored in these tables.

The 15 original lesson IDs keep their original meaning. Existing databases and valid legacy backups gain the extra 65 records on open or restore. Back up your database before upgrading. Older builds cannot interpret new lesson IDs. The guided checker compares specific tokens and the expected output. It does not grade equivalent arbitrary programs.

To export the 195 guided examples for toolchain checks after compilation, run `javac -cp target/classes -d target tools/ExportExamples.java` and `java -cp "target;target/classes" ExportExamples` from the repository root on Windows. The programs and expected outputs are in target/examples.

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

The build uses jpackage and the Launcher entry point. Keep the portable AstraCode folder intact. Its executable depends on app and runtime subdirectories. The installer and the portable build are generated in dist/Learn217. Repeated builds create a dated subfolder. A clean Windows 10/11 install and uninstall without a separate JDK remains a manual verification step.

## Visual assets

The interface shares the progress chart palette. Primary actions use navy (#112D56) on light backgrounds and sky blue (#A2D2FF) on dark ones. Success, warning and error colors retain their meaning. To regenerate just the animated Navi layers, run `node tools/navi.cjs --layers-only` with playwright-core and Edge.


The AstraCode Pixel mark is used for the Windows executable and window icon. The in-app header contains navigation and profile controls. Run `java tools/Brand.java` to regenerate its PNG layers. The Windows package assembles them into an ICO. [Inter](src/main/resources/fonts/Inter-OFL.txt) and [JetBrains Mono](src/main/resources/fonts/JetBrainsMono-OFL.txt) are bundled under the SIL Open Font License. The compact Java cup is drawn with JavaFX vector paths. Other language marks are from [Devicon v2.17.0](https://github.com/devicons/devicon/tree/v2.17.0/icons) under the [included MIT license](src/main/resources/icons/LICENSE-Devicon.txt). The marks identify their respective languages. They are bundled for offline use. Source SVG files are in tools/devicon. The committed PNGs require no additional tools at runtime. To regenerate them, run tools/graphics.cjs followed by tools/navi.cjs with Node, playwright-core and Edge. Run tools/Brand.java last to refresh the app icon.

## Data and features

A single local account per Windows user. The file is `%USERPROFILE%\.astracode\study.db`. All SQL lives in the db package. The schema and columns are in [the proposal](PROPOSAL.md).

| Table | Purpose | Links |
|---|---|---|
| users | Account verifier, key salt, lockout and display settings | id = 1 |
| lessons | 15 stable topic identifiers | primary key id |
| notes | Encrypted title and body, date | users and lessons |
| daily_minutes | Chosen daily study time | one preference per user |
| study_plan | Language, level, duration and start date | one active plan per user |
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

The repository and Windows release are public. The video is available to anyone with the link. Testing installation on a clean Windows PC without Java and submitting the files on Moodle remain separate checks.

## Navi in 1.4

Choose Ask Navi for a question, hint or worked example. Step through follows the selected lesson inputs, including skipped branches and loop updates. Drill fixes an output typo and reconstructs multiline examples in their original order. Use Editor for custom programs. Progress awards 10 XP per distinct first solution, counts projects and shows consecutive days with new solutions through today or yesterday. Review suggestions prioritize unresolved mistakes by total misses. All stages remain open.

### Optional local chat on Windows x64

Run .\tools\setup-navi.ps1 once with internet access. This installs [llama.cpp b13559](https://github.com/ggml-org/llama.cpp/releases/tag/b13559) and [Qwen3 4B Instruct 2507 Q4_K_M](https://huggingface.co/unsloth/Qwen3-4B-Instruct-2507-GGUF) under %LOCALAPPDATA%\AstraCode\Navi and checks downloads against SHA-256 hashes. Allow about 3 GB. These files are separate from Git and the installer. Lessons, walkthroughs, rule-based diagnostics and practice work without them.

Use Ask in Editor or the lesson chat. The local process sees the first 1,450 characters of context (language, goal or diagnostic, code), up to 650 characters from the previous exchange and a 500-character question. The app deletes the temporary prompt file after completion, cancellation or handled failure. Keep secrets out of prompts and code. Chat stays in the window. Stop or close to cancel. Answers can take tens of seconds, contain mistakes or get cut off. Check suggestions with small examples.

Run .\mvnw.cmd "-Dtest=CoachCheck" test to exercise the local model.

[Lesson coach](docs/coach.png) and [sample live response](docs/live-chat.png). Use the Maven properties -Dtest=ScreenCheck and -Dnavi.live=true to include the local editor chat in the UI test.

## From scratch in 1.5

Choose Lessons → From scratch in any of the 160 units.

1. Select a line of the complete program and explain why it exists. Predict the output before choosing Show values. Prepared examples include loop updates and skipped branches.
2. With Navi changes the inputs. Type one statement at a time. The checker expects the example's tokens. The app supplies indentation, closing braces and entry points.
3. Write a complete program for the displayed case in an empty editor. Use the given values directly. Run only trusted programs. The check compares the trimmed console output for that case and accepts alternative implementations. It cannot detect hard-coded answers. Successful runs count toward the same lesson. Changing stages preserves drafts in memory until sign-out. Copy code you want to keep before leaving.

[Walkthrough](docs/writing.png) · [Guided entry](docs/writing-guided.png) · [Independent run](docs/writing-blank.png)

WritingLessonTest checks both languages of instruction. Run .\mvnw.cmd "-Dtest=WritingCheck" test on Windows with all five toolchains to execute the 160 independent examples.

## Course paths in 1.6

Open Course path from Home or the lesson sidebar. The trail opens at the first unfinished lesson in the saved plan. Check marks show completed lessons, a blue ring marks the current step and stars mark upcoming mini-projects. Skipped chapters remain available for review. Every step opens directly, including later lessons.

Use the chapter list to move along the trail, Show current lesson to return to your position and the current lesson node to open the lesson. Each of the eight chapters ends with a guided project. The optional final challenge appears at the end of the trail.

Navi stands beside the current lesson. The first time you complete a lesson, a brief XP card appears and the course trail opens automatically. Once the map is visible, Navi jumps from the newly completed step to the first unfinished lesson or to the final challenge. As Navi lands, a speech bubble shows the next lesson title. Choose Start to open that lesson or, when the plan is complete, the final challenge. Completing a later lesson early leaves Navi beside your current goal. Replaying a completed lesson does not trigger the jump.

![Navi jumping to the next lesson](docs/navi-hop.gif)

[Full course trail](docs/java-trail.png)

| Course | Language practice | Final challenge |
| --- | --- | --- |
| Java | Collections, HashMap, streams | Café loyalty |
| Python | Tuples, dictionaries, f-strings, comprehensions | Study planner |
| JavaScript | Objects, nullish coalescing, arrow functions, array methods | Post analytics |
| C++ | Vectors, copies, references, STL algorithms | Battery monitor |
| C# | Anonymous types, nullable values, dictionaries, LINQ | Team ranking |

In Theory, predict the output, check your reasoning and answer a short concept question. In Experiment compare three inputs. The course path offers up to three due topics at once. A first solve schedules tomorrow’s review. Correct review answers advance to 3, 7 and 14 days. Mistakes reset the interval to one day. The SQLite reviews table stores the lesson ID, due date and level. Existing IDs, notes and first-solve history remain intact. Keep a backup if returning to a previous release.

Final challenges supply a starter function. Replace its return statement and press Run. Three calls cover a normal list, a threshold and an empty list. This extra practice gives feedback without extra XP. The editor draft lasts until sign-out. Use only trusted code. Run .\mvnw.cmd "-Dtest=AdvancedCheck" test for the five toolchains.

[Course path](docs/python-route.png) · [Python project](docs/python-board.png) · [Three-case check](docs/python-final.png)

## Chapter navigation and motion in 1.7

The first chapters group arithmetic with remainder, then conditions, loops and lists, functions and filtering, and text processing. Titles and positions can change while stored lesson IDs stay stable. In Lessons choose a chapter in the sidebar or return to Course path to switch languages. Follow Theory → Experiment → Practice or Project → From scratch. Open Quick check from Theory for a concept question. In Experiment, predict an output before revealing the reasoning.

Transitions are always enabled. The theory card highlights the active line and shows one explanation at a time. Use the step arrows to move forward or back. Numeric experiments, placement questions and review questions wait for Check before evaluating an answer. Adjusting the number clears the previous result without counting an attempt.

Run .\mvnw.cmd "-Dtest=ScreenCheck" "-Ddemo.motion=true" test on a graphical Windows desktop to capture a feedback animation in target/answer.gif using the temporary test account.
