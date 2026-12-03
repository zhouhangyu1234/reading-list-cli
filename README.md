# Reading List CLI

## Purpose

A small command-line application for tracking books you want to read, are reading, or have read.
Books can be tagged, listed by tag, and marked with a new status. Data is stored in a local CSV
file so the reading list survives restarts. The project exists to demonstrate a complete,
single-developer toolchain: Gradle build, automated tests, coverage, static analysis, and a
GitHub pull-request workflow.

## Build and run

Requirements: a JDK of version 21 or newer (the compiler targets JVM 21). The Gradle wrapper is
committed, so no separate Gradle installation is needed.

```bash
./gradlew build                       # compile, test, analyse, and generate reports
./gradlew test                        # run tests and generate the JaCoCo report
./gradlew run --args="add 'Clean Code' 'Robert Martin' kotlin,design"
./gradlew run --args="list"
./gradlew run --args="list --tag kotlin"
./gradlew run --args="mark 'Clean Code' READ"
```

On machines where the project path contains spaces, `gradlew run` can fail to locate the JAR.
The packaged launcher avoids this problem:

```bash
./gradlew installDist
./build/install/reading-list-cli/bin/reading-list-cli add "Clean Code" "Robert Martin" kotlin
```

On Windows use the corresponding `bat` script under `build\install\reading-list-cli\bin`.

Commands and validation:

| Command | Syntax | Behaviour |
| --- | --- | --- |
| `add` | `add <title> <author> [tags...]` | Rejects too few arguments and duplicate titles. Tags are comma-separated. |
| `list` | `list [--tag <tag>]` | Lists all books or only books with the given tag. |
| `mark` | `mark <title> <status>` | Status must be `WANT_TO_READ`, `READING`, or `READ` (case-insensitive). |

Invalid arguments produce a clear message rather than an exception. The data file `books.csv`
is created next to the launcher's working directory and is excluded from version control.

## Architecture note

The code is deliberately split into four responsibilities:

- `Book.kt` and `Status.kt` — the immutable domain model. `Book` is a `data class`, so copies
  with a changed status are cheap and equality is value-based.
- `ReadingList.kt` — domain logic and two non-trivial data structures. A `HashMap<String, Book>`
  indexed by title gives O(1) title lookup and duplicate detection. A
  `HashMap<String, MutableSet<Book>>` acts as an inverted tag index: each tag maps to the set of
  books carrying it, so `listByTag` does not scan all books. `mark()` replaces the book in both
  indexes so the two views never disagree.
- `CsvStore.kt` — persistence. Each line is `title;author;STATUS;tag1,tag2;yyyy-MM-dd`. Loading
  skips malformed lines and returns an empty list when the file does not yet exist.
- `Main.kt` — command-line parsing, validation, explicit error messages, and orchestration.
  Changes are saved only after a successful `add` or `mark`.

## Tests and analysis results

- Test suite: 16 tests, all passing. `ReadingListTest` covers domain logic (add, duplicate
  rejection, lookup, tag index, status changes, aggregate queries), `CsvStoreTest` covers the
  persistence layer (missing file, round trip, malformed input), and `CliTest` covers command-line
  parsing and error paths, including captured console output.
- Coverage: JaCoCo reports 105 of 119 lines covered (88%). Reports are generated as build tasks:
  `build/reports/jacoco/test/html/index.html` and `build/reports/jacoco/test/jacocoTestReport.xml`.
- Static analysis: ktlint 1.5.0 is applied by the ktlint Gradle plugin and runs as part of the
  `check` task, so `./gradlew build` fails on any unresolved finding. The final build reports
  zero findings. No suppressions were used, so no suppression justification is necessary.
- The Gradle wrapper is committed and dependency versions are pinned in `build.gradle.kts`;
  a clean clone builds successfully with `./gradlew build`.

## Workflow evidence

The repository contains a written branching model in `BRANCHING.md` and a weekly record in
`PROJECT_LOG.md`. Four feature branches were merged through pull requests: `feature/domain-model`,
`feature/cli`, `feature/persistence`, and `feature/tests`. Final documentation and CLI tests were
merged through a further pull request. Each merge was followed by a clean build on `main`.

## Reflection

The toolchain changed the way the work was done in three concrete ways. First, Gradle made the
build reproducible: committing the wrapper and pinning versions meant the same commands worked
on a fresh clone, so progress did not depend on a locally configured machine. Second, writing
tests before merging each branch made regressions obvious at the point of change; the inverted
tag index is a good example, because a status change must update two structures and a test now
protects that invariant. Third, putting static analysis inside `check` turned style into a build
gate rather than a subjective review comment, so formatting was settled before a pull request
was opened. Keeping a weekly project record made the decisions and their reasons visible
alongside the commit history.

## References

- Kotlin documentation — <https://kotlinlang.org/docs/home.html>
- Gradle user manual (wrapper, application plugin, JVM toolchains) — <https://docs.gradle.org/current/userguide/userguide.html>
- JUnit 5 user guide — <https://junit.org/junit5/docs/current/user-guide/>
- JaCoCo documentation — <https://www.jacoco.org/jacoco/trunk/doc/>
- ktlint documentation — <https://pinterest.github.io/ktlint/latest/>
- GitHub Docs: about pull requests — <https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/proposing-changes-to-your-work-with-pull-requests/about-pull-requests>
- Markdown specification — <https://commonmark.org/>
