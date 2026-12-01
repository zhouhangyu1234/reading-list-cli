# Project log

## 2026-12-01
### Decision
- Topic: reading-list manager
- Reason: This topic has clear boundaries and can be delivered on time. I will use HashMap to build an inverted tag index so that data structures can be practically used.
### Progress
- Set up Gradle toolchain baseline: wrapper + locked dependencies, verified clean clone build passes
- Created remote GitHub repository and pushed the first commit
- Defined the branching model today (see BRANCHING.md)
### Toolchain status
- Build: `./gradlew build` passes
- Test: Not started yet (planned for 12/03)
- Static analysis: ktlint 1.5.0 integrated into the build via the ktlint Gradle plugin 14.2.0; runs as part of `./gradlew build` with zero unresolved findings. No suppressions were needed, so no justification is required.
### Next steps
- 12/02: Implement three CLI commands and CSV persistence through two pull requests
- 12/03: Unit tests, JaCoCo coverage report and the fourth PR, first draft of README
- 12/04: Finalize README, export PDF, tag release, and rehearse demo
