# Population Report Command Reference

This document contains application commands for Requirements 1–32 included in `v0.6.0`.

Run every command from the repository root, where `pom.xml` and `docker-compose.yaml` are located.

## Build and Start MySQL

Package the dependency-inclusive JAR before building the application image:

```shell
mvn clean test
mvn clean package
docker compose up -d mysql
docker compose build app
docker compose ps
```

After changing Java code, repeat both `mvn clean package` and `docker compose build app`. Otherwise Docker may run an older JAR.

## Country Reports

### Requirement 1: Countries in the World

Requirement 1 uses no application argument. With Compose MySQL running and port `3306` available, execute the JAR locally:

```shell
DB_HOST=localhost java -jar target/*-jar-with-dependencies.jar
```

### Requirements 2-6

```shell
# Requirement 2: countries in a continent
docker compose run --rm app Asia

# Requirement 3: countries in a region
docker compose run --rm app region "Eastern Asia"

# Requirement 4: Top-N countries in the world
docker compose run --rm app top-n 10

# Requirement 5: Top-N countries in a continent
docker compose run --rm app continent-top-n Asia 10

# Requirement 6: Top-N countries in a region
docker compose run --rm app region-top-n "Eastern Asia" 10
```

## City Reports

```shell
# Requirement 7: all cities in the world
docker compose run --rm app city-world

# Requirement 8: cities in a continent
docker compose run --rm app city-continent Asia

# Requirement 9: cities in a region
docker compose run --rm app city-region "Eastern Asia"

# Requirement 10: cities in a country (ISO country code)
docker compose run --rm app city-country CHN

# Requirement 11: cities in a district
docker compose run --rm app city-district California

# Requirement 12: Top-N cities in the world
docker compose run --rm app city-top-world 10

# Requirement 13: Top-N cities in a continent
docker compose run --rm app city-top-continent Asia 10

# Requirement 14: Top-N cities in a region
docker compose run --rm app city-top-region "Eastern Asia" 10

# Requirement 15: Top-N cities in a country (ISO country code)
docker compose run --rm app city-top-country CHN 10

# Requirement 16: Top-N cities in a district
docker compose run --rm app city-top-district California 10
```

## Capital-City Reports

Requirements 17-22 report capital cities only. Their columns are Name, Country, and Population; results are ordered by capital-city population descending.

```shell
# Requirement 17: all capital cities in the world
docker compose run --rm app capital-world

# Requirement 18: capital cities in a continent
docker compose run --rm app capital-continent Asia

# Requirement 19: capital cities in a region
docker compose run --rm app capital-region "Southeast Asia"

# Requirement 20: Top-N capital cities in the world
docker compose run --rm app capital-top-world 10

# Requirement 21: Top-N capital cities in a continent
docker compose run --rm app capital-top-continent Asia 10

# Requirement 22: Top-N capital cities in a region
docker compose run --rm app capital-top-region "Southeast Asia" 10
```

## Population Breakdown Reports

Requirements 23 and 24 take no arguments; each aggregates every continent or region in the database:

```shell
# Requirement 23: total, city, and non-city population by continent
docker compose run --rm app continent-population

# Requirement 24: total, city, and non-city population by region
docker compose run --rm app region-population
```

Each row shows four data points: the continent or region name, its total population, its city population with the exact percentage of the total (for example `1,234,567 (45.67%)`), and its non-city population with its percentage. Non-city population is calculated as total population minus the sum of city populations, and zero-population rows report `0.00%` instead of dividing by zero.

### Requirements 25-26

```shell
# Requirement 25: total, city, and non-city population by country
docker compose run --rm app country-population

# Requirement 26: total population of all countries
docker compose run --rm app world-population
```

Requirement 25 uses a `LEFT JOIN` so countries without city records remain in the output. Requirement 26 displays the world total as a 64-bit integer and returns a clear zero result when the country table is empty.

### Requirements 27-31

```shell
# Requirement 27: total population of a continent
docker compose run --rm app continent-total-population Asia

# Requirement 28: total population of a region
docker compose run --rm app region-total-population "Southeast Asia"

# Requirement 29: total population of a country
docker compose run --rm app country-total-population "United Kingdom"

# Requirement 30: total population of a district
docker compose run --rm app district-total-population California

# Requirement 31: total population of a city (world dataset spelling)
docker compose run --rm app city-total-population "Rangoon (Yangon)"
```

### Requirement 32

```shell
docker compose run --rm app language-population
```

The report shows estimated speaker counts and shares of world population for Chinese, English, Hindi, Spanish, and Arabic, ordered by descending speaker count.

## Controlled Checks

Use these examples to demonstrate validation and empty-result handling:

```shell
# Unknown scope returns an empty report without crashing
docker compose run --rm app city-continent Atlantis

# Invalid Top-N value returns an error and a non-zero exit
docker compose run --rm app city-top-world 0

# Extra arguments on a no-argument report return a usage error
docker compose run --rm app continent-population extra

# Invalid capital-city Top-N value returns an error and a non-zero exit
docker compose run --rm app capital-top-world 0
```

## Stop Docker

```shell
docker compose down
```

Do not use `docker compose down -v` unless intentionally deleting and rebuilding the local MySQL volume.
