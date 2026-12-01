# Branching strategy

## 1. Branch model
- main: the stable main branch. It must pass `./gradlew build` at all times.
- All features are developed on `feature/<name>` branches. No direct commits to main.
- This project uses four feature branches, each merged through a pull request:
  - feature/domain-model (domain model)
  - feature/cli (command-line interface and argument parsing)
  - feature/persistence (CSV storage layer)
  - feature/tests (unit tests and coverage)

## 2. Workflow
- Create a new branch from main: `git switch -c feature/<name>`
- Make multiple small commits on the feature branch
- When finished, push the branch and open a Pull Request to merge into main on GitHub
- Start work on the next branch only after the PR is approved and merged

## 3. Commit message convention
- feat: new feature
- test: tests
- docs: documentation
- chore: build tooling or infrastructure
- fix: bug fixes
- Example: feat: add Book data class and tag index

## 4. Why this workflow
- The main branch stays buildable so we always have a working version of the project. Pull Requests let us review code before merging, which reduces mistakes and keeps the codebase clean.
