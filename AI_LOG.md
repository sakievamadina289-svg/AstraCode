# AI use log

OpenAI. (2026, December 20). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

## December 20, 2026 — Planning and setup

Prompt summary — Read the capstone brief, design AstraCode for five languages and turn the approved light and black prototype into a JavaFX desktop application. Explain implementation to a beginner.

Kept the approved home and lesson navigation. Changed the prototype approach to a local Java application with a separate Git history. Checked the Java 25 and Maven Wrapper versions and verified that the JDBC module is available. This log records assistant work. Student review and testing are still required.

## December 20, 2026 — Storage and account checks

Prompt summary — Implement the JavaFX application to the brief, explaining the work in plain language. Codex (GPT-6) created the DAO and encryption layers. Kept the separate salts and in-memory key. Replaced the design of copying an open file with a consistent snapshot and validated replacement. Verified lockout with an injected clock, CRUD with an apostrophe in the text, encrypted storage, backup recovery and rejection of a damaged copy in StorageTest.

## December 20, 2026 — JavaFX integration

Same task and model. Kept the approved navigation and two themes. Three issues found in generated work and corrected by the assistant during implementation, pending student verification.

1. The course buttons had different heights in the first screenshot. Bounded the tile heights and inspected the corrected home screenshot.
2. The first UI test changed user.home, causing Windows to lock native libraries in the temporary folder. An initial timing fix failed. Injected a temporary database directory instead. The UI test now exits cleanly.
3. The first note dialog could close on an unsuccessful save while in the notebook. Changed it to close only after saving and refreshing. The DAO tests verify persistence. Exercise this dialog manually as part of the demo.

## December 20, 2026 — Local packaging and verification

Continued the same request with Codex (GPT-6). Added a test of the note creation and edit dialogs, search and a second login. Captured the English screens from a temporary account. Built a Windows application image and an installer, opened the portable application and confirmed 15 lessons and no existing user on first launch. The installer still needs a clean-machine test. Generated the M1 proposal and an eight-page guide and checked the rendered pages. No student narration, publication or student verification is claimed.

## December 20, 2026 — Desktop design revision

OpenAI Codex (GPT-6). Prompt summary — Restore recognizable course logos, improve visual hierarchy and redesign the Windows icon around an aster flower. Removed the rejected letter placeholders and striped logo. Used the Devicon set with an included license. Created a vector aster with a terminal prompt in the centre. Added three in-app colour choices and a separate small icon with wider petals. Verified the app in both themes with an isolated test database. Confirmed all seven icon sizes in the packaged Windows executable. Updated the illustrated guide from the new screenshots. No profile or database migration was needed.

## December 20, 2026 — Sign-in and identity, version 1.0.2

OpenAI Codex (GPT-6). Prompt summary — Keep the five course cards, replace the flower icon and bracket graphic, and redesign sign-in. Created the folded swift mark and illustrated landscape, added field labels and a show-password control. Fixed a stretched sun after reviewing screenshots. Checked both themes, password visibility, five automated tests, seven Windows icon sizes and startup of the packaged app. Rebuilt the guide from isolated test data.

## December 20, 2026 — Navi and the capstone review

OpenAI. (2026, December 20). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Keep the cat covering its eyes, bring the approved animations and six A symbols into JavaFX, check Git history and follow the original capstone brief. Create a private GitHub repository and push the reviewed history.

Kept the five course cards and the existing account and storage model. Replaced the mountain graphics with layered artwork and JavaFX timelines. A login field focus change controls the paws. The greeting preview displays a string and runs no arbitrary code. The six symbols are selectable in Profile. The executable keeps the Navi symbol.

The assistant initially assumed a light theme after logout in ScreenCheck. The test failed because the previous screen had selected dark mode. Changed the test to assert the retained dark state. The first illustration export also clipped the paw at the SVG origin. Shifted the artwork into its canvas and compensated in JavaFX. Inspected the registration, covered eyes, home and profile screenshots. All four StorageTest cases and ScreenCheck passed. Built the Windows package, launched its bundled app and checked the eight guide pages.

The repository was first pushed on December 20. Local commit dates were preserved. A clean Windows installation, instructor access, personal review and the student-recorded demo remain pending.

## December 20, 2026 — Practice feedback

OpenAI. (2026, December 20). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Continue the capstone, prioritizing the original goal of helping beginners understand program logic. The assistant chose to improve practice feedback. Kept the existing line tracer and replaced the repeated hint with an explanation for each wrong choice. The rules use the selected answer and lesson data, without a network call.

Checked both language settings across 15 lessons, including strict equality at the discount threshold and the exclusive upper bound of Python range. Five model/storage tests and the JavaFX screen test passed. The first guide capture still showed Experiment on the practice page. Split the test into JavaFX events and verified the corrected page after selecting an incorrect answer, checking it and starting the trace. The Windows package was rebuilt locally.

## December 20, 2026 — Beginner curriculum and guided projects

OpenAI. (2026, December 20). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Expand all five courses from zero with gradual difficulty, hands-on practice and mini-projects that explain program logic to a beginner.

Kept original lesson IDs so notes and progress still refer to their original lessons. Separated display order from storage order, added bilingual guided programs, output prediction, three input variants and complete source export. Replaced the initial plan of identical final challenges with language-specific scoring, revenue, filtering, walking and reward tasks. These are authored token checks, not a general compiler. Authentication, grades and user credentials were not used in generating examples.

Verified all 195 guided examples in batches with javac/java, Python, Node.js, g++ and the Windows C# compiler. Each result matched the model. Seven model and storage tests plus the JavaFX screen test passed, including original backup restoration, the first program, a wrong prediction, checkout and the final quiz. The student still needs to try the courses personally.

The same session also produced a separate set of 20 self-study exercises and the 1.1.0 Windows installer. The nine guide pages were rendered and inspected. An isolated Windows installation without a preinstalled JDK remains a separate release check.

## December 20–21, 2026 — Local compiler and interpreter integration

OpenAI. (2026, December 21). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Add an editor for writing and running programs in all five course languages. Have Navi explain errors in beginner-friendly terms.

The assistant implemented explicit local execution with JDK source mode, Python, Node.js, g++ and the Windows .NET Framework compiler. The app supplies standard input, caps captured output, uses timeouts and supports manual cancellation. This is for trusted code only. No remote AI service is used. Navi maps recognized diagnostics to bilingual guidance and can select the reported source line.

The initial implementation lost Cyrillic C# output to the Windows code page. A separate UTF-8 console host corrected this. The first editor screenshot also showed unreadable light text on a light viewport, fixed by styling the nested scroll pane. RunnerCheck tested five toolchains, input, Cyrillic text, errors, stop, timeout and output limit. ScreenCheck tested a lesson handoff, a Python error, line selection and a successful retry. StorageTest passed independently. Student review and a clean Windows installer test remain separate.

## December 21, 2026 — Sign-in controls

OpenAI. (2026, December 21). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Remove the pause button and restart the app. Removed the FXML button and its controller handler, kept Navi animations, updated the guide and verified the control is absent on both account screens with ScreenCheck. Restarted the portable build and verified that the new window responds.

## December 21, 2026 — Syntax colors and code completion

OpenAI. (2026, December 21). *Codex* (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Improve the editor with VS Code-style highlighting and completion for Java, Python, JavaScript, C++ and C#.

Replaced the plain code field with RichTextFX, using a local scanner, keyword and method sets, snippets and current-file identifiers. Kept Navi line selection, drafts, file operations and the existing runners. Completion does not perform whole-project semantic analysis. The first RichTextFX dependency (0.11.5) failed at runtime because a JavaFX 25 text method was final. Switched to 0.11.8 and repeated the screen test. Maven dependency licenses are bundled in editor-licenses.txt.

Verified token categories, comments, quoted strings, local names and typical completions for all five languages. ScreenCheck exercised automatic opening, Escape, Ctrl + Space, arrow keys, Tab, paired quotes, error selection and Ctrl + Enter. The four runner tests and seven storage and lesson tests also passed. Updated the ten-page guide and Russian walkthrough. Student review is still pending.

## 2026-12-21 — Navi coaching and practice

Prompt summary — Combine local chat and guided explanations, support independent reasoning, keep all courses accessible and provide low-key rewards. The student approved the optional local model download.

Codex implemented a local llama.cpp adapter, temporary prompt cleanup, bilingual guidance, traces, drills and first-solve metrics. The first live test exposed suppressed output with --log-disable. Removed that switch and verified a Russian explanation for the score/scor mismatch in Python. AI can make mistakes or reveal answers despite the prompt. Deterministic hints work separately. Checked frames and outputs across 390 workshop variants, scoring, storage and all five runners. Student review pending.

ScreenCheck initially missed automatic suggestions after the new dialog. Waiting for focus, caret layout and the suggestions themselves resolved the timing issue. A live UI run in Russian confirmed that Navi explained division by zero, asked a follow-up question and removed its temporary file. All 18 tests passed across the runs.

## 2026-12-21 — From scratch across the five courses

Prompt summary — Explain the reasoning behind every line and gradually transition from reading to writing independent programs in all five languages.

Codex added WritingLesson and WritingPanel. The authored walkthrough includes entry points, branch decisions, loop history and braces. Guided input compares tokens to a specific example. The independent editor runs an entire student program after the local execution warning. It checks output for one task, so a matching output cannot certify the algorithm. Drafts are in memory until sign-out. No database schema change or additional model download.

Verified line coverage across the 80 lessons, three phases and both UI languages. WritingCheck ran 80 independent reference programs through the Windows toolchains. ScreenCheck exercised a missing semicolon, guided line entry, a different working Java solution and draft recovery across phases. Student review pending.

## 2026-12-21 — Single-language learning paths

Prompt summary — Make each language useful on its own, with accessible, deeper lessons and short interactive exercises that help a beginner understand code.

Codex extended each course from 16 to 32 lessons. IDs 0–79 keep their original meanings. Added text and collection exercises, native language features, data transformations, 48 concept questions in two languages, a focused course path and spaced reviews. Five additional final challenges exercise three cases each. User approved switching to the new build.

AdvancedCheck ran 240 examples in five language batches and tested the reference functions and constant-zero outputs. StorageTest restored copies of the 15- and 80-lesson catalogs, checked notes, bookmarks, progress and the review table. ScreenCheck covered switching languages, solving a Python scoreboard task and checking the home recommendation. Course path tests cover replay dates and language isolation. A UI test initially looked for Practice on a project. It was corrected to choose Project. Independent lesson checks still compare one output and final challenges compare three cases. These finite checks cannot establish general correctness. Student review of pedagogy is pending.

## 2026-12-21 — Chapter order, visual feedback and identity

Prompt summary — Make the topics easier to follow, change the mark and animate navigation, checking and revealing answers. The student was undecided about three proposed marks and approved a restart. Codex selected Navi Terminal as a reversible profile choice and the new executable icon.

Reorganized chapters without changing stored IDs. Added chapter goals, numbered phases, forward and backward navigation, short JavaFX transitions, animated feedback and a local motion preference. Added the three marks alongside the previous six. Tested on a temporary profile. The first UI run timed out because the test had not accepted the new session's execution warning for the supplied Python example. The test now accepts that prompt explicitly. The app still asks before running student code.

## 2026-12-21 — Top navigation motion (1.7.1)

The student requested visible animation on the five destinations in the main header. A persistent JavaFX navigation bar now moves a shared marker from its current bounds, including when interrupted. Transitions follow the visible tab order. ScreenCheck exercised rapid retargeting and verified position and width after settling. The optional -Ddemo.tabs=true capture recorded docs/tabs.gif from the temporary account. Maven checks and Windows packaging passed.

## 2026-12-21 — Daily goal and transitions (1.7.2)

The student reported a misaligned daily goal and uneven motion. StackPane previously centred the partial arc by its own bounds. Both strokes now share coordinates in a fixed pane. Navigation keeps the header and uses damped motion with continuous velocity. The old page stays behind the transition and lesson panes enter in sequence. The profile motion preference is respected.

GoalRingTest covers empty, partial and complete goals and overachievement. ScreenCheck now waits for the header to settle instead of assuming a fixed frame rate, checks the two lesson panels separately and compares the goal centres in scene coordinates. The UI test and Maven package checks passed. Test-account captures are in docs/tabs.gif and docs/goal.gif. GIF timing depends on the recording and viewer.

## 2026-12-21 — Navi and lesson completion (1.8.0)

The student requested different Navi reactions to correct answers and mistakes, plus an animation on lesson completion. The JavaFX character now raises a paw or tilts its head toward feedback. The first saved success shows course progress, the existing 10 XP award and a burst of code symbols. The overlay is mouse-transparent and clears on navigation or timeout. The profile preference disables motion. No change to the database or scoring rules.

Captured a completed project and inline feedback with ScreenCheck on a temporary account. Checked the placement in light and dark lesson screens. Removed a duplicate mascot from the project success panel during the celebration. The replay test initially searched the whole scene before the new label graphic was attached. It now inspects that graphic directly.

## 2026-12-21 — Trace player (1.9.0)

The student requested line-by-line animation, changing variable values and plain-language explanations. Added a JavaFX playback window with a moving line marker, step snapshots, Navi explanations, output, pause, restart, reverse stepping and three speeds. Lesson and experiment examples use the selected inputs. Practice shows the authored solution. No arbitrary editor code is executed during playback. Compound expressions and library operations are represented at the example line level.

TraceTest checked both interface languages across the course catalog, including the three workshop variants and basic parameters 0–8. Specific assertions cover loop state, branch skipping and C++ copy versus reference. ScreenCheck verified score 3 → 5, stepping back, playback at 2×, console output, reset and opening the solution after a mistake. The GIF is a capture of the temporary test account.

## 2026-12-21 — Personalized first sign-in (2.0)

The student requested language selection, self-placement and a time-based course plan. Existing accounts without a plan also enter setup. The optional local check suggests a level from three questions. It does not award credit. The selected level starts at chapter 1, 3 or 7. Plans use 7, 14 or 30 calendar days. Scheduled days and daily goals exclude earlier chapters and credit only actual lesson completions.

Tested 45 course, level and duration combinations, prior backup restoration, persisting and restoring a plan, and the first and subsequent sign-in flows. ScreenCheck covers overriding the suggestion and cancelling a plan edit. A sizing issue on the first cards was corrected after inspecting test-account screenshots. The placement check is a simple recommendation, not a proficiency assessment.

## 2026-12-21 — Animated choices, daily minutes and optional Gmail reminders (2.1)

The student requested automatic forward movement after each choice, a back arrow and 5, 10 or 15 minutes of daily practice. The old plan deadline survives edits to minutes only. Accounts with a saved plan and no daily time start on the new question. The final save is explicit. The optional email integration uses Gmail SMTP to the same address and a per-user scheduled Windows task. Device credentials are protected by Windows DPAPI, outside the SQLite backup and the repository. Disabling email removes the credential file and requests removal of the task.

ScreenCheck verified automatic navigation, placement answers, reverse navigation, changing 15 minutes to 10, opening the mail form without credentials, cancelling edits and signing in again. Tests cover the reminder decision, read-only database access with a temporary account, protected local settings, legacy backups and a disconnected mail transport. A local smoke check created an in-memory Windows task definition without registering it. The packaged reminder worker exited normally without configuration. No real Gmail authentication or email delivery was tested.

## 2026-12-23 — Active programming course

The student requested short examples of how each language is used, a clearer experience question and direct entry into the selected course. The saved plan now determines the lesson on sign-in, home chapter, course path, notebook, statistics and initial editor language. Profile allows course changes. Interface translation remains independent.

ScreenCheck used a temporary account to exercise onboarding, cancelling a course change, signing in again, switching from Java to Python and completing Python practice. The Windows build passed 31 regular tests and this UI scenario.

## 2026-12-23 — Course trail

The student requested a winding route with animated navigation and visible completed, current and upcoming lessons. CourseTrail renders the saved plan using existing lesson IDs. It groups steps into chapters, marks mini-projects, offers direct jumps and keeps review exercises and the final challenge accessible. Motion follows the profile preference. No changes to stored progress or the database schema were needed.

ScreenCheck covers the Java route with nonconsecutive completions, a fresh Python route, a jump to chapter seven and a return to the current step. A separate local layout check used five synthetic histories, including a completed plan, at 920 × 540 with motion disabled. The first preview revealed an oversized chapter button. The corrected layout limits each chapter row and ScreenCheck checks its height.

## 2026-12-23 — Navi on the course trail

The student asked for Navi beside the active lesson and a green check with a jump after a new solution. The controller records the last step that advanced the plan after a successful save. A shared JavaFX timeline animates the small reward and the return to the trail. The pending jump lasts for one visit in the current session. Changing the plan clears it. No extra progress records or XP are awarded for the animation.

The JavaFX scenario checks the jump and compares the mascot's landing height with the current lesson. Local previews used temporary histories across all five courses, including a chapter boundary and a completed course. The first full UI run passed the landing check but lost focus during the unrelated editor autocomplete check. The test now waits briefly for the editor window to receive focus.

The rerun passed, including editor autocomplete and the landing assertion. The optional demo.hop setting captures a GIF from the course viewport.

## 2026-12-23 — Automatic return to the trail

The student wanted to see the next jump without opening the course plan manually. After a first successful save the XP card now opens the trail when it finishes. Explicit navigation cancels the pending transition. The jump waits for the incoming page to finish sliding into position. The duplicate miniature jump was removed from the card. With motion disabled the transition still takes place and the map shows the final state.

ScreenCheck waits for the trail without clicking after a new project and a regular lesson. The first run uncovered a stale jump after a project completed out of sequence. Every new completion now replaces the previous jump origin, clearing it for out-of-order work.

The rerun passed. The project kept the current position, the next on-plan solution triggered a jump and reopening the trail did not replay it. The Windows package passed the regular test suite.

## 2026-12-23 — Next lesson above Navi

The student asked for a smooth prompt above Navi with the next lesson title and a Start button. The prompt shares the jump timeline, follows the mascot when the viewport changes and opens the planned lesson through the usual navigation. The last step offers the final challenge. Disabling animations preserves the Start action. An ordinary visit to the course map does not replay the prompt.

ScreenCheck verifies the next Java lesson title, position above Navi and the lesson selected by Start. It also checks that an out-of-order project and an ordinary return to the map do not show the prompt. Local 920 × 540 layout checks covered five courses, both themes, a chapter transition and the last step with motion disabled. The scroll margin was adjusted so the previous check mark remains visible at this size.

## 2026-12-23 — Explicit checks and step-by-step lessons

The student identified a numeric experiment that revealed the answer as soon as the value changed. Experiment controls now update the proposed code only. Check reveals the calculation and feedback, and any edit clears both. Review and placement questions also wait for confirmation. Selecting an answer in a regular graded exercise remains separate from recording the result.

The lesson guide uses the existing walkthrough for the active example, highlights the current source line and explains one operation at a time. The score example explains the initial value, the += update and printing. The lesson navigation arrows and editor action moved beside their context. Profile no longer offers a symbol gallery or motion switch. A single generated mark, bundled Golos Text, vector theme controls and a simplified Home view replace the previous presentation. Plan data still drives goals without showing dates on the course cards.

The Windows scenario checks the 3 + 7 experiment before and after Check, clears feedback after editing, checks a placement selection, navigates the score explanation, verifies the profile controls and exercises both themes. All 31 regular tests and the JavaFX scenario passed. The checks cover rendered examples and the existing course-wide walkthrough tests, not a manual pedagogical review of every lesson.
## 2.8.0 Personal profile and course motion

The local profile stores an optional nickname and a cropped photo separately from the sign-in name. The app reads a JPEG or PNG off the UI thread and stores a 256 × 256 thumbnail. Profile groups the course, reminders and data actions. Manrope, a simpler header and smaller password dots update the interface.

The experiment keeps its controls in place during edits. The trail combines wheel input into a single moving target. Navi pauses idle motion and reuses a cached image while moving between lessons.

All 33 regular tests and the Windows JavaFX scenario passed. Checks included photo conversion, profile persistence and restore, a nickname change across sign-in, a stationary experiment counter and repeated wheel events. The trail recording uses a temporary account. No frame rate benchmark was run.

## 2.9.0 Review of learning and editing workflows

Added session state for lesson steps, note filters, profile edits and per-language cursor positions. The editor now indicates unsaved changes and supports Ctrl + S for Save As. Restore checks for unsaved code. The progress chart shows seven days of first solves. A new rapid Java to Python to Java check exposed stale language selection. The editor now listens directly to selection changes.

Verified 33 regular tests and nine integration tests across ScreenCheck, RunnerCheck, CoachCheck, AdvancedCheck and WritingCheck. The final run passed including all 160 reference programs. UI checks used disposable data. Gmail delivery and clean-machine installation were not exercised.

## 2.10.0 Local learning memory and guided retries

Navi now keeps the latest checked difficulty per lesson and activity, counts matching errors and records recovery. The single-account SQLite database holds categories and positions only for this feature. Backups include the summary. New hints use a concept check, with separate transfer examples for score changes, comparisons and loops. Guided writing offers a reasoning prompt instead of a completed statement. The statistics page recommends retrying an outstanding difficulty in the active course. Examples and the separate walkthrough remain available for intentional study.

All 35 regular tests and the Windows JavaFX scenario passed. Checks included storage and restore, lesson questions across all courses in both languages, and an incorrect then correct answer to the new checkpoint. The free-form model is still probabilistic. Memory covers checked lesson activities, not arbitrary editor code or chat history.

## 2.11.0 Adaptive practice

A corrected task can now lead to a brief rule check and a new output prediction. Difficulties are counted per lesson. Main task success with no prior difficulties still completes the lesson immediately. Pending practice is stored alongside progress in one transaction. The completion reward waits for the final successful prediction. Users can revisit theory without losing the pending task.

All 39 regular tests, the Windows UI scenario and the adaptive execution check passed. The execution check compared the actual output of 320 snippets from five language courses against the expected values, using grouped runs and separate function examples. Storage checks covered backup and restore. The rules and thresholds have not been validated in a learner study.

## 2.12.1 Typography and Windows icon

Bundled Inter and JetBrains Mono and included their licenses. Loading font resources as streams supports development paths containing spaces. Updated the Windows mark with mirrored braces and an angled star on navy. Rebuilt eight native image sizes and checked the packaged executable icon. All 39 regular tests and the JavaFX screen scenario passed. Reviewed light and dark test-account screenshots and verified launch of the portable Windows build.

## 2.12.2 Pixel icon

Applied the selected navy Pixel design to the Windows launcher and JavaFX window. Regenerated all size variants, checked all seven ICO layers against the packaged app resources and verified the icon extracted from the executable. The 39 regular tests passed and the portable build launched.

## 2.12.3 Java icon and progress colors

Replaced bitmap scaling for the Java cup with native vector shapes. Switched the weekly chart and course progress bar to a blue palette with separate dark and light theme colors. Checked five icon sizes and both chart themes. All 39 regular tests and the Windows UI scenario passed.

## 2.13.0 Navy and sky blue

The two themes use shared accent colors from the statistics chart. Updated the navigation, lesson controls, course path, editor syntax colors, celebrations and profile. Regenerated all eight Navi layers with blue fur, rim light and laptop. Preserved the Pixel icon, Inter, language brand colors and success and error feedback. Checked both themes with disposable data, passed 39 regular tests and ScreenCheck, and launched the Windows build.

## 2026-12-24 · Reasoning feedback and earlier lesson checks

OpenAI. (2026). Codex (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Improve the learning experience, Navi, course content, visual design, motivation and verify Capstone requirements.

The 2.14–2.16 work added multi-input execution and separate independent milestones. A test initially relied on a fixed answer and an old message. Corrected the expected interaction and verified 48 tests and a separate screen run. This session adds optional local discussion, a cause-and-effect prompt and recall after a wrong prediction. Kept the student in charge of self-assessment since word overlap cannot establish correctness. Added ExplanationTest for the fallback. No learner prose is logged.

## 2026-12-24 · Extended course library

OpenAI. (2026). Codex (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Improve the learning experience, Navi, course content, visual design, motivation and verify Capstone requirements.

Added 48 more activities for each of five languages. The first order exercise on overriding had too few lines for its interaction. Separated the method call and return. PathLabTest executed every reference implementation on the installed runtimes. StorageTest checks course isolation, backup and spaced repetition.

## 2026-12-24 · JavaFX learning flow and motivation

OpenAI. (2026). Codex (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Improve the learning experience, Navi, course content, visual design, motivation and verify Capstone requirements.

Integrated the extended catalogue, source editor and prediction forms with new daily challenges, weekly comparisons, activity calendar and milestones. The first catalogue showed only one chapter on screen. After constraining card height and rechecking the screenshot, two sections fit. Verified with 51 tests including real toolchains and a separate JavaFX ScreenCheck using temporary data. The exercise model shares some concepts across all five languages. Classifying explanations remains advisory.

## 2026-12-24 · Capstone check and guide

OpenAI. (2026). Codex (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Improve the learning experience, Navi, course content, visual design, motivation and verify Capstone requirements.

Inspected the brief and the current repository. Removed obsolete instructions for avatar selection, one-case coding tasks and the initial course picker. Updated the guide with current test screenshots, rendered all ten pages and verified the page count. The ten-day history requirement is still unmet. The student must review the implementation and present it personally.

## 2026-12-24 · Final submission preparation

OpenAI. (2026). Codex (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Finalize AstraCode for tomorrow’s deadline, publish the installer and guide, and prepare a recording script.

Kept the tested 2.17.0 build and distinguished its product version from the required v1.0.0 capstone tag. Corrected a stale build directory in README after checking package.ps1. Reworked the timed demonstration and prepared ten defense slides from app screenshots. Reviewed the slide renders. The Maven run with lab execution enabled passed 51 tests with no skips. A separate launcher produced a fresh local study database for rehearsal. This does not verify installation on a clean Windows machine. The student still needs to review the material, record the demonstration and submit it.

## 2026-12-25 · Narrated demonstration and submission links

OpenAI. (2026). Codex (GPT-6) [AI coding assistant]. https://openai.com/codex/

Prompt summary — Record a demonstration using fictional data, prepare timed English narration, combine the student's recorded voice with the video, share it on Google Drive and update the README and submission links.

Used scripted UI actions and captured frames from the installed app, with edited timing and cursor motion. The student supplied the voice recording. Checked the demo note before deletion and after restore, decoded the final MP4 and tested playback in a private browser window without signing in. Only the final video was shared on Drive.
