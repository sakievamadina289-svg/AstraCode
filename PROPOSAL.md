# AstraCode | M1 proposal

**Purpose**  A Windows study app for beginners. Learners choose Java, Python, JavaScript, C++ or C#, trace short programs, change a value, predict the result and keep a private notebook. English and Russian work offline.

**Screens**  First account, sign in, course overview, lesson (theory, experiment, practice), searchable notebook and editor, progress, settings with backup and restore.

**Data model**  SQLite in the user's home directory. Users have many notes and progress records. Each note and progress record refers to a lesson. The notebook joins notes to lessons to display the course and topic.

- users — id, name, verifier, key_salt, failures, locked_until, goal, dark, english
- lessons — id, language, topic
- notes — id, user_id, lesson_id, title, body, updated
- progress — user_id, lesson_id, attempts, hits, solved, bookmark, last_wrong, last_seen

**Privacy**  Note titles and bodies are separate AES-GCM encrypted fields. PBKDF2 verifies passwords. A separate salt derives the session key. Backup preserves encryption. Losing the password means losing access.

**Delivery**  Java 25, JavaFX 25 with FXML, JDBC, Maven Wrapper, a Windows installer with a Java runtime and a live demonstration of the learning workflow and backup recovery.
