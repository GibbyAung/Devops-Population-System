# Code Review 2 Demonstration Guide

This guide maps the Moodle Code Review 2 rubric to repository evidence and a short demonstration. The Moodle screenshot says Travis CI; this repository uses GitHub Actions, as specified by the coursework setup. Demonstrate the equivalent CI checks rather than adding a duplicate CI provider.

## Before the Review

- Merge the reviewed feature PR into `develop`; do not describe the local merge as released.
- Confirm the PR's GitHub Actions run is green, including unit tests, MySQL integration tests, Docker build, and report smoke tests.
- Record coverage from the CI JaCoCo report; do not use a local result where database tests were skipped.
- Confirm all five README badges render. After successful verification, CI generates and commits the branch-specific coverage SVG on pushes to `develop`, `release/**`, and `master`.
- Start Docker Desktop and rehearse the commands below before the meeting.

## Suggested 10-Minute Walkthrough

### 1. Unit-test quality and coverage (2 minutes)

Run `mvn clean verify` and open `target/site/jacoco/index.html`. Show tests for models, formatting, service validation, unknown input, database errors, and population edge cases. Discuss uncovered code and planned tests; coverage percentage alone is not proof of test quality.

### 2. Database integration tests (2 minutes)

Show `src/test/java/org/napier/com/repository/WorldDatabaseRepositoryIT.java` and `src/test/java/org/napier/com/MainCommandIT.java`, plus the Failsafe profile in `pom.xml`. They connect to the real MySQL `world` schema, test repository mapping/order and duplicate-city aggregation, exercise the CLI handlers, and roll back inserted test data. CI starts MySQL and runs `mvn clean verify -Pintegration-tests`. Without `DB_HOST`, the integration tests skip intentionally; use CI results to demonstrate them running against MySQL.

### 3. Continuous integration (1 minute)

Show `.github/workflows/main.yaml` and a successful PR run. It runs Maven verification, starts MySQL, builds the Docker image, runs the application and `scripts/integration-smoke.sh`, then uploads the JaCoCo report. GitHub Actions is the team's CI system; the rubric's Travis reference is not a reason to run two pipelines.

### 4. Deployment (1 minute)

Open a `build-<commit SHA>` release. Show the downloadable JAR and follow the link in the release notes to the successful `master` run that published it. Use `docker compose run --rm app language-population` to demonstrate the report against MySQL.

### 5. Bug reporting (1 minute)

Open the **Bug report** form to show the required fields and automatic `bug` label. Then show [issue #69](https://github.com/GibbyAung/Devops-Population-System/issues/69) and [fix PR #70](https://github.com/GibbyAung/Devops-Population-System/pull/70) as a real example.

### 6. Badges and requirements (2 minutes)

Show master build, develop build, coverage, latest release, and license badges in the root README. Explain that the coverage SVG is generated from the JaCoCo CSV report and committed on active branches after CI passes; the release badge reflects GitHub Releases. Show the `v0.6.0` requirement table: **32/32 (100%) implemented**, with screenshot evidence for all 32 requirements. Distinguish implementation from formal screenshot review.

### 7. GitHub/Kanban quality (1 minute)

Open the Zube Sprint 6 board and show the completed Requirement 32 card. Use the [Sprint and Kanban evidence in the README](../README.md#sprint-and-kanban-evidence) to walk through the closed issue, implementation PR, CI run, screenshot, Product Owner acceptance, and release to `master`. Show the board itself: a closed GitHub issue does not show the card's sprint or board status.

## Rubric Evidence Map

| Rubric item | Evidence |
|---|---|
| Unit tests and coverage | `src/test/java/`, `pom.xml`, `target/site/jacoco/`, CI artifact, master coverage badge |
| Integration tests | `WorldDatabaseRepositoryIT.java`, `MainCommandIT.java`, Failsafe profile, `scripts/integration-smoke.sh`, CI run |
| CI | `.github/workflows/main.yaml`, successful pull-request Actions run |
| Deployment | Automatic `master` build release with a downloadable JAR and a link to the publishing workflow run |
| Bug reporting | `.github/ISSUE_TEMPLATE/bug_report.yml`, GitHub `bug` label |
| Five badges | Root `README.md`; coverage badge generated on `develop`, release, and master pushes |
| Requirements met | Root README table and `evidence/README.md` review register |
| Kanban and commits | Zube Sprint 6 board and the [Requirement 32 delivery trail](../README.md#sprint-and-kanban-evidence) |

## Current Verification Notes

- The [verified `master` CI run](https://github.com/GibbyAung/Devops-Population-System/actions/runs/46177613411) passed 95 unit tests, six MySQL integration tests, and Compose smoke checks. Show the latest successful `master` run during the review.
- Human screenshot review is recorded for all 32 requirements in `evidence/README.md`. Requirement 32 shows all five result rows; its command is documented separately.
- Requirement 32 was integrated in PR #63, accepted by the Product Owner in issue #38, and shipped in [`v0.6.0`](https://github.com/GibbyAung/Devops-Population-System/releases/tag/v0.6.0).
