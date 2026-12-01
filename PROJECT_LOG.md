# Project log

## 2026-12-01
### Decision
- Topic: reading-list manager
- Reason: This topic has clear boundaries and can be delivered on time. We will use HashMap to build an inverted tag index so that data structures can be practically used.
### Progress
- Set up Gradle toolchain baseline: wrapper + locked dependencies, verified clean clone build passes
- Created remote GitHub repository and pushed the first commit
- Defined the branching model today (see BRANCHING.md)
### Toolchain status
- Build: `./gradlew build` passes
- Test: Not started yet (planned on 12/03)
- Static analysis: Not integrated due to time constraints. This will be noted in README.
### Next steps
- 12/02: Implement three CLI commands, CSV persistence, and create the second PR
- 12/03: Unit tests, JaCoCo coverage report, first draft of README
- 12/04: Finalize README, export PDF, tag release, and rehearse demo
