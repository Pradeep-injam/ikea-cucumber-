IKEA Automation Testing (BDD Cucumber + TestNG) Automated end-to-end UI testing for the IKEA India website using Selenium WebDriver, BDD Cucumber, TestNG, and Apache POI. The suite validates pincode behavior, scrapes menu items to Excel (by sheets), navigates bottom sections (Beds, Electronics & TV, Sofas, etc.) to export product names per sheet, and verifies the Gift Card form with both invalid and valid inputs (captures error screenshots and completes a successful submission).

What This Project Does (Scope)

Pincode Validation

Enters a pincode Verifies the validation popup/response

Products Mega‑Menu → Excel

Opens Products Extracts category/menu contents Writes each category into separate Excel sheets Each item appears on its own row

Bottom Sections Navigation → Excel

Scrolls to bottom sections (e.g., Beds, Electronics & TV, Sofas, etc.) Opens links for each section Captures product names Writes each section into its own Excel sheet

Gift Card Form Validation

Opens Gift Card Enters invalid details → captures error message screenshot Re‑enters valid details → verifies successful behavior

The suite follows BDD (Cucumber) best practices with Feature files, Step Definitions, Hooks, POM (Page Objects), Utilities, and Test Data. Execution is through a TestNG runner, generating default Cucumber HTML/JSON reports.

 Tech Stack

Language: Java (JDK 17+) Automation: Selenium WebDriver 4 BDD Framework: Cucumber (Gherkin) Test Runner: TestNG Reporting: Default Cucumber Reports (HTML/JSON) Excel I/O: Apache POI (.xlsx) Build Tool: Maven (recommended)

Prerequisites

Java 17+ (works with JDK 25 too) Maven 3.9+ Chrome (latest) IDE: IntelliJ IDEA (recommended)

Selenium Manager auto‑resolves ChromeDriver; no manual driver binary setup needed.
