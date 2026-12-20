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
