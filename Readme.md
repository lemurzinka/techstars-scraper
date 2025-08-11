# Techstars Job Scraper

## Description

This project scrapes job listings from the Techstars job board, filters them by function (e.g., Software Engineering), saves them in PostgreSQL, and allows table export.

## Architecture

- Scraper: Jsoup + Selenium (dynamic pages)
- Service: filtering & normalization logic
- Repository: Spring Data JPA
- Web: REST API (Spring Boot)

## Endpoints

POST /scrape?function=Software%20Engineering&maxPages=5&limit=0 — scrape jobs  
GET /jobs — retrieve all jobs  
GET /scrape/export/software — create software_jobs table  
GET /jobs/search?function=Software Engineering — search by function

## Example requests

curl -X POST "http://localhost:8080/scrape?function=Software%20Engineering&maxPages=5"  
curl "http://localhost:8080/jobs"

## SQL Dump

Download dump: https://drive.google.com/file/d/1RvgqRXhw5YBXt7MEZpiMxjy2BbQoMXlI/view?usp=sharing

## Google Sheets Export

### Prerequisites
1. Enable Google Sheets API in your Google Cloud project.
2. Create a Service Account and share your Google Sheet with its email (e.g. `sheet-writer@your-project-id.iam.gserviceaccount.com`) — set role to **Editor**.
3. Download the JSON key and define the credentials path in your environment or application config.

Exported columns: `Position`, `Company`, `Job URL`, `PostedAt`, `Locations`, `Tags`

---

### Run the Export

```bash
# Set environment variables
export SHEETS_SPREADSHEET_ID=your_spreadsheet_id
export GOOGLE_APPLICATION_CREDENTIALS=/absolute/path/to/credentials.json

# Start the application
mvn spring-boot:run

# Trigger export via HTTP (adjust repository method if needed)
curl -X POST "http://localhost:8080/export/sheets?spreadsheetId=${SHEETS_SPREADSHEET_ID}&sheetName=SoftwareJobs&header=true"
```

### ✅ Example Google Sheet (Live)

[🟢 Preview result](https://docs.google.com/spreadsheets/d/1UHpWITkSSB9Q4XqsE8wuGzIzaE3qgirT4JurTs-KWpU/edit?usp=sharing)

This sheet displays exported job listings using the system's scraper and export pipeline.
