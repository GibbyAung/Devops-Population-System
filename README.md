# DevOps Population Reporting System

[![Master build](https://github.com/GibbyAung/Devops-Population-System/actions/workflows/main.yaml/badge.svg?branch=master)](https://github.com/GibbyAung/Devops-Population-System/actions/workflows/main.yaml?query=branch%3Amaster)
[![Develop build](https://github.com/GibbyAung/Devops-Population-System/actions/workflows/main.yaml/badge.svg?branch=develop)](https://github.com/GibbyAung/Devops-Population-System/actions/workflows/main.yaml?query=branch%3Adevelop)
[![Code coverage](.github/badges/jacoco.svg)](https://github.com/GibbyAung/Devops-Population-System/actions/workflows/main.yaml?query=branch%3Amaster)
[![Latest release](https://img.shields.io/github/v/release/GibbyAung/Devops-Population-System?include_prereleases)](https://github.com/GibbyAung/Devops-Population-System/releases)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

## Project Purpose

This Java application generates population reports from the MySQL `world` database. Maven builds and tests the application, packages a dependency-inclusive JAR, and supplies that JAR to the application Docker image. Docker Compose runs the application with MySQL, while GitHub Actions repeats the build and container checks in continuous integration.

## Current Status

**32 of 32 requirements have been implemented (100%).**

- Requirements 1-6: country reports and Top-N country reports.
- Requirements 7-16: city reports for the world, continent, region, country, and district, including every required Top-N city variant.
- Requirements 17-22: capital-city reports for the world, continent, and region, including the required Top-N variants.
- Requirements 23-25: population breakdowns by continent, region, and country.
- Requirements 26-31: world, continent, region, country, district, and city population totals.
- Requirement 32: estimated speakers of Chinese, English, Hindi, Spanish, and Arabic and their shares of the world population.

The `v0.6.0` release includes Requirements 1–32.

## Technology

Built with Java 25, Maven, JUnit 5, MySQL 8.4, Docker Compose, and GitHub Actions.

## Clone the Repository

```shell
git clone https://github.com/GibbyAung/Devops-Population-System.git
cd Devops-Population-System
```

## Build and Test

```shell
mvn clean verify
```

The dependency-inclusive executable JAR is generated under `target/` with `jar-with-dependencies` in its filename.

`mvn clean verify` runs the unit tests and writes JaCoCo HTML, XML, and CSV reports under `target/site/jacoco/`. To also run the MySQL-backed repository and CLI integration tests locally, start the Compose database and run `mvn clean verify -Pintegration-tests` with `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, and `DB_PASSWORD` set. CI starts MySQL and runs this profile automatically.

## Start MySQL and Build the Application Image

Run Maven before building the Docker image because the Dockerfile copies the dependency-inclusive JAR from `target/`:

```shell
mvn clean package
docker compose up -d mysql
docker compose build app
docker compose ps
```

After changing Java code, repeat both `mvn clean package` and `docker compose build app`. Otherwise Docker may run an older JAR.

## Run Reports

The complete command reference for Requirements 1–32, validation checks, regression checks, and shutdown instructions is in [`docs/REPORT_COMMANDS.md`](docs/REPORT_COMMANDS.md).

## Report Output Formats

| Requirements | Report | Columns or output |
|---|---|---|
| 1–6 | Country | `Code`, `Name`, `Continent`, `Region`, `Population`, `Capital` |
| 7–16 | City | `Name`, `Country`, `District`, `Population` |
| 17–22 | Capital city | `Name`, `Country`, `Population` |
| 23–25 | Population breakdown | `Continent`, `Region`, or `Country` (depending on the report), followed by `Total Population`, `City Population` (count and %), and `Non-City Population` (count and %) |
| 26 | World population total | `World total population:` followed by the total |
| 27–31 | Population total for a place | `Continent`, `Region`, `Country`, `District`, or `City` (depending on the report), followed by `Total Population` |
| 32 | Language population | `Language`, `Total Speakers`, `Percentage of World Population` |

Country, city, and capital-city reports rank rows by descending population. Top-N commands require a positive whole number. The language report ranks the five languages by estimated speaker count using the MySQL `world` dataset.

## GitFlow Workflow

The project uses:

```text
short-lived branch -> develop -> release -> master
```

- Do not commit directly to `master` or `develop`.
- Develop features and documentation on short-lived branches.
- Open pull requests into `develop`, request peer review, and require green GitHub Actions.
- Move accepted releases from `develop` through `release` to `master`.
- See [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) for team rules and the Definition of Done.

## Sprint and Kanban Evidence

The team completed Sprints 1–6 on the Zube Kanban board. **Sprint 6 closed the final product requirement: the global language speakers report.** The [closed GitHub issue #38](https://github.com/GibbyAung/Devops-Population-System/issues/38) records the acceptance criteria. Follow it through [implementation PR #63](https://github.com/GibbyAung/Devops-Population-System/pull/63), [passing `develop` CI](https://github.com/GibbyAung/Devops-Population-System/actions/runs/46171814190), [the report screenshot](evidence/requirements/requirement-32.png), and [Product Owner acceptance](https://github.com/GibbyAung/Devops-Population-System/issues/38#issuecomment-7251219436). [Release PR #64](https://github.com/GibbyAung/Devops-Population-System/pull/64) moved the feature to `master` for [`v0.6.0`](https://github.com/GibbyAung/Devops-Population-System/releases/tag/v0.6.0).

## Continuous Integration

The [GitHub Actions workflow](.github/workflows/main.yaml) verifies pull requests into `develop` and pushes to `develop`, `master`, and `release/**`. It:

1. Checks out the repository, sets up Java 25, and starts MySQL with Docker Compose.
2. Runs `mvn clean verify -Pintegration-tests` to build the executable JAR, run unit and MySQL-backed integration tests, and generate JaCoCo reports.
3. Uploads the JaCoCo reports, builds the Docker image, and runs the application and report smoke tests with Docker Compose.
4. Shows application logs and cleans up the Compose environment, even if a check fails.

After successful verification, CI updates branch-specific coverage badges on qualifying pushes.

On each successful push to `master`, the workflow creates a [GitHub Release](https://github.com/GibbyAung/Devops-Population-System/releases) tagged `build-<commit SHA>` and attaches the JAR from that run. The release notes link to the run that built and tested the JAR. Numbered releases such as `v0.6.0` keep their own tags. When a numbered release is published, the workflow verifies the tagged commit before attaching its JAR.

## Project Documentation

- Report commands: [`docs/REPORT_COMMANDS.md`](docs/REPORT_COMMANDS.md)
- Code Review 1 demonstration guide: [`docs/CODE_REVIEW_1_GUIDE.md`](docs/CODE_REVIEW_1_GUIDE.md)
- Code Review 2 demonstration guide: [`docs/CODE_REVIEW_2_GUIDE.md`](docs/CODE_REVIEW_2_GUIDE.md)
- Use-case specifications:
  - [UC1: Country Reports](use-cases/UC1-CountryReports.md) (Requirements 1–6)
  - [UC2: City Reports](use-cases/UC2-CityReports.md) (Requirements 7–16)
  - [UC3: Capital City Reports](use-cases/UC3-CapitalCityReports.md) (Requirements 17–22)
  - [UC4: Population Demographics](use-cases/UC4-PopulationDemographics.md) (Requirements 23–31)
  - [UC5: Language Statistics](use-cases/UC5-LanguageStatistics.md) (Requirement 32)
- Use-case diagram: [`use-case-diagram.drawio.svg`](use-cases/use-case-diagram.drawio.svg)
- Requirement evidence register: [`evidence/README.md`](evidence/README.md)
- Team working agreement: [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md)
- Continuous integration workflow: [`.github/workflows/main.yaml`](.github/workflows/main.yaml)
- GitHub Issues: [Project issues](https://github.com/GibbyAung/Devops-Population-System/issues)

## Releases

Published versions are available on the [GitHub Releases page](https://github.com/GibbyAung/Devops-Population-System/releases).

The release badge identifies the latest published version; it does not imply that unmerged development work has already been released.

## Requirement Evidence

All 32 requirements have implementation and screenshot evidence. Requirements with long output may use a second image to show the final row count and total population. Human screenshot review status is recorded in the [evidence register](evidence/README.md).

| ID | Name | Met | Screenshot |
|---:|---|:---:|---|
| 1 | All countries in the world by population | Yes | ![Requirement 1](evidence/requirements/requirement-01.png) |
| 2 | All countries in a continent by population | Yes | ![Requirement 2](evidence/requirements/requirement-02.png) |
| 3 | All countries in a region by population | Yes | ![Requirement 3](evidence/requirements/requirement-03.png) |
| 4 | Top-N countries in the world | Yes | ![Requirement 4](evidence/requirements/requirement-04.png) |
| 5 | Top-N countries in a continent | Yes | ![Requirement 5](evidence/requirements/requirement-05.png) |
| 6 | Top-N countries in a region | Yes | ![Requirement 6](evidence/requirements/requirement-06.png) |
| 7 | All cities in the world by population | Yes | ![Requirement 7](evidence/requirements/requirement-07.png)<br>![Requirement 7 total](evidence/requirements/requirement-07-total.png) |
| 8 | All cities in a continent by population | Yes | ![Requirement 8](evidence/requirements/requirement-08.png)<br>![Requirement 8 total](evidence/requirements/requirement-08-total.png) |
| 9 | All cities in a region by population | Yes | ![Requirement 9](evidence/requirements/requirement-09.png)<br>![Requirement 9 total](evidence/requirements/requirement-09-total.png) |
| 10 | All cities in a country by population | Yes | ![Requirement 10](evidence/requirements/requirement-10.png)<br>![Requirement 10 total](evidence/requirements/requirement-10-total.png) |
| 11 | All cities in a district by population | Yes | ![Requirement 11](evidence/requirements/requirement-11.png)<br>![Requirement 11 total](evidence/requirements/requirement-11-total.png) |
| 12 | Top-N cities in the world | Yes | ![Requirement 12](evidence/requirements/requirement-12.png) |
| 13 | Top-N cities in a continent | Yes | ![Requirement 13](evidence/requirements/requirement-13.png) |
| 14 | Top-N cities in a region | Yes | ![Requirement 14](evidence/requirements/requirement-14.png) |
| 15 | Top-N cities in a country | Yes | ![Requirement 15](evidence/requirements/requirement-15.png) |
| 16 | Top-N cities in a district | Yes | ![Requirement 16](evidence/requirements/requirement-16.png) |
| 17 | All capital cities in the world | Yes | ![Requirement 17](evidence/requirements/requirement-17.png)<br>![Requirement 17 total](evidence/requirements/requirement-17-total.png) |
| 18 | All capital cities in a continent | Yes | ![Requirement 18](evidence/requirements/requirement-18.png)<br>![Requirement 18 total](evidence/requirements/requirement-18-total.png) |
| 19 | All capital cities in a region | Yes | ![Requirement 19](evidence/requirements/requirement-19.png) |
| 20 | Top-N capital cities in the world | Yes | ![Requirement 20](evidence/requirements/requirement-20.png) |
| 21 | Top-N capital cities in a continent | Yes | ![Requirement 21](evidence/requirements/requirement-21.png) |
| 22 | Top-N capital cities in a region | Yes | ![Requirement 22](evidence/requirements/requirement-22.png) |
| 23 | Population, city population, and non-city population by continent | Yes | ![Requirement 23](evidence/requirements/requirement-23.png) |
| 24 | Population, city population, and non-city population by region | Yes | ![Requirement 24](evidence/requirements/requirement-24.png) |
| 25 | Population, city population, and non-city population by country | Yes | ![Requirement 25](evidence/requirements/requirement-25.png) |
| 26 | Population of the world | Yes | ![Requirement 26](evidence/requirements/requirement-26.png) |
| 27 | Population of a continent | Yes | ![Requirement 27](evidence/requirements/requirement-27.png) |
| 28 | Population of a region | Yes | ![Requirement 28](evidence/requirements/requirement-28.png) |
| 29 | Population of a country | Yes | ![Requirement 29](evidence/requirements/requirement-29.png) |
| 30 | Population of a district | Yes | ![Requirement 30](evidence/requirements/requirement-30.png) |
| 31 | Population of a city | Yes | ![Requirement 31](evidence/requirements/requirement-31.png) |
| 32 | Five language populations and world percentages | Yes | ![Requirement 32](evidence/requirements/requirement-32.png) |

Detailed evidence rules and the verification register are in [`evidence/README.md`](evidence/README.md).

## Team and Scrum Roles

| Name | Scrum role |
|---|---|
| Saw Zwel Myat Tow | Product Owner |
| Win Myat Aung | Scrum Master |
| Ye Win Htet | Developer / Team Member |
| La Min No No | Developer / Team Member |
| Wai Yan Aung | Developer / Team Member |
| Htet Htet Oo Wai | Developer / Team Member |
| May Thukha Chit | Developer / Team Member |

Private contribution percentages, matriculation numbers, and personal contact details are intentionally not published.

## License

This project is licensed under the [Apache License 2.0](LICENSE).

## Bug Reporting

Use the **Bug report** template in [GitHub Issues](https://github.com/GibbyAung/Devops-Population-System/issues) to describe how to reproduce a problem and what you expected to happen. [Issue #69](https://github.com/GibbyAung/Devops-Population-System/issues/69) and [its fix in PR #70](https://github.com/GibbyAung/Devops-Population-System/pull/70) show an example.
