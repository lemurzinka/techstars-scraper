# INSTALL.md

## Requirements

- Java 17 (JDK)
- Maven
- Docker (optional, for PostgreSQL)
- Chrome + Chromedriver (for Selenium)

## Configuration

In the file src/main/resources/application.yml set:

spring:
datasource:
url: jdbc:postgresql://localhost:5432/techstars
username: postgres
password: your_password

## Start PostgreSQL

docker-compose up -d

(make sure the techstars database exists)

## Run the application

mvn spring-boot:run

## Scrape job postings

POST /scrape?function=Software%20Engineering&maxPages=5&limit=0

## Export SQL dump

GET /scrape/export/software

pg_dump -U postgres -d techstars -t software_jobs > software_jobs_dump.sql
