# SmartHomeHub

SmartHomeHub is a database-driven smart home management application
developed as a Database Management Systems (DBMS) course project.

The application provides a centralized management interface for
smart home devices, events, automation rules, customers, and
subscription plans. It also provides analytical reports generated
directly from relational database queries.

## Features

### Dashboard

- System-wide statistics.
- Device category distribution.
- Online and offline device statistics.
- Recent device events.

### Device and Event Management

- Create, view, update, and delete devices.
- Search and filter devices by name, category, and status.
- View device connectivity status and associated hub.
- Manage category-specific device information.
- View and filter device event history.
- Support for smart cameras, smart locks, and thermostats.

### Rule and Automation Management

- Create, view, update, and delete automation rules.
- Create and manage rule triggers and actions.
- Associate and disassociate existing triggers and actions.
- View automation rules by customer.
- Enforce hub-level consistency between rules and devices.

### Customer and Subscription Management

- Create, view, update, and delete customers.
- Search and filter customers by account status.
- View customer-owned hubs and subscription plans.
- Register hubs and assign subscription plans.
- Change subscription plans.
- Calculate customer monthly subscription costs.

### Reporting

- Events per device category per month.
- Average number of readings per device.
- Top 10 devices by number of events.
- Customers with highest monthly subscription cost.
- Number of automation rules per customer.
- Interactive charts and detailed report tables.

## Technology Stack

| Component | Technology |
|-----------|------------|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot |
| Web Framework | Spring MVC |
| Database | MySQL 8.4 |
| Database Access | Spring JDBC (JdbcClient) |
| Database Migration | Flyway |
| Template Engine | Thymeleaf |
| Frontend | HTML, CSS, JavaScript |
| UI Framework | Bootstrap 5 |
| Icons | Bootstrap Icons |
| Data Visualization | Chart.js |
| Build Tool | Maven |
| Database Container | Docker Compose |

## Application Architecture

The application follows a modular monolithic architecture
with a three-layer structure.

```text
Browser
   |
   v
Controller Layer
   |
   v
Service Layer
   |
   v
Repository Layer
   |
   v
MySQL Database
```

- Controller: Handles HTTP requests and renders views.
- Service: Implements business logic and validation.
- Repository: Executes SQL queries and database operations.
- Database: Stores application data and enforces integrity
  constraints.

The application uses server-side rendering with Thymeleaf
and direct SQL queries through Spring JdbcClient.

## Project Structure

```text
smart-home-hub/
├── src/
│   ├── main/
│   │   ├── java/com/smarthomehub/
│   │   │   ├── SmartHomeHubApplication.java
│   │   │   ├── dashboard/
│   │   │   ├── device/
│   │   │   ├── event/
│   │   │   ├── automation/
│   │   │   ├── customer/
│   │   │   └── reporting/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── db/migration/
│   │       │   ├── V1__create_tables.sql
│   │       │   └── V2__insert_sample_data.sql
│   │       ├── static/
│   │       │   ├── css/
│   │       │   └── js/
│   │       └── templates/
│   │           ├── fragments/
│   │           ├── dashboard/
│   │           ├── device/
│   │           ├── event/
│   │           ├── automation/
│   │           ├── customer/
│   │           ├── subscription/
│   │           └── reporting/
│   └── test/
├── .env.example
├── .gitignore
├── compose.yaml
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Database Design

The relational database contains 14 application tables.

| Table | Description |
|-------|-------------|
| customer | Customer information |
| plan | Subscription plans |
| hub | Smart home hubs |
| device | General device information |
| reading | Device sensor readings |
| event | Recorded device events |
| s_camera | Smart camera attributes |
| s_lock | Smart lock attributes |
| thermostat | Thermostat attributes |
| rule | Automation rules |
| action | Automation actions |
| device_trigger | Automation triggers |
| executes | Rule-action relationships |
| is_activated_by | Rule-trigger relationships |

Database integrity is maintained through:

- Primary keys.
- Foreign keys.
- Composite primary keys.
- Unique constraints.
- Check constraints.
- NOT NULL constraints.
- Referential integrity constraints.
- Transactional database operations.

Device specialization is implemented using a superclass table
and separate subclass tables for smart cameras, smart locks,
and thermostats.

## Installation Instructions

### Prerequisites

Install the following software before running the application:

- Java Development Kit (JDK) 21 or a compatible newer version.
- Docker Desktop or Docker Engine with Docker Compose.
- Git.
- A modern web browser.

A separate Maven installation is not required because the
project includes the Maven Wrapper.

Verify the installed software:

```bash
java -version
docker --version
docker compose version
git --version
```

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd smart-home-hub
```

Replace `<repository-url>` with the actual Git repository URL.

### Step 2: Configure Environment Variables

Create a `.env` file from the provided example.

macOS and Linux:

```bash
cp .env.example .env
```

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Configure the `.env` file:

```dotenv
MYSQL_ROOT_PASSWORD=local_root_password
MYSQL_DATABASE=smarthomehub
MYSQL_USER=smarthomehub_app
MYSQL_PASSWORD=local_app_password
MYSQL_HOST=127.0.0.1
MYSQL_PORT=3307
```

These credentials are intended for local development only.

The `.env` file must not be committed to version control.

### Step 3: Start the Database

Ensure Docker is running, then execute:

```bash
docker compose up -d
```

Verify the database container:

```bash
docker compose ps
```

Wait until the MySQL container reports a healthy status.

The database is accessible using the following configuration:

| Property | Value |
|----------|-------|
| Host | 127.0.0.1 |
| Port | 3307 |
| Database | smarthomehub |
| Username | smarthomehub_app |
| Password | Value of MYSQL_PASSWORD |

### Step 4: Start the Application

macOS and Linux:

```bash
./mvnw spring-boot:run
```

If the Maven Wrapper does not have execution permission:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

On the first startup, Maven downloads the required dependencies.

Flyway automatically executes the database migration scripts:

- V1__create_tables.sql
- V2__insert_sample_data.sql

These scripts create the database tables, establish integrity
constraints, and populate the database with sample records.

No manual SQL import is required.

### Step 5: Access the Application

Open the following URL in a web browser:

http://localhost:8080

The dashboard will display the current database statistics.

An internet connection is required to download Maven
dependencies and load frontend libraries from their CDNs.

## Application Navigation

| Page | URL |
|------|-----|
| Dashboard | / |
| Device Management | /devices |
| Event Management | /events |
| Rule and Automation Management | /automation |
| Customer Management | /customers |
| Subscription Management | /subscriptions |
| Reporting | /reports |

## Sample Data

The initial database migration inserts the following records:

| Table | Initial Records |
|-------|----------------:|
| customer | 10 |
| plan | 4 |
| hub | 15 |
| device | 60 |
| reading | 533 |
| event | 1,187 |
| s_camera | 20 |
| s_lock | 20 |
| thermostat | 20 |
| rule | 24 |
| action | 36 |
| device_trigger | 36 |
| executes | 36 |
| is_activated_by | 36 |
| Total | 2,037 |

These records provide sample data for demonstrating CRUD
operations, relational queries, database constraints, and
analytical reports.

The application statistics change as records are created,
updated, or deleted.

## Database Access

To access the MySQL command-line interface:

```bash
docker compose exec mysql mysql -u smarthomehub_app -p smarthomehub
```

Enter the password configured in the `.env` file.

List the database tables:

```sql
SHOW TABLES;
```

Verify database migrations:

```sql
SELECT
    installed_rank,
    version,
    description,
    success
FROM flyway_schema_history
ORDER BY installed_rank;
```

## Build the Application

macOS and Linux:

```bash
./mvnw clean package
```

Windows PowerShell:

```powershell
.\mvnw.cmd clean package
```

Ensure the database is running before executing tests that
require database connectivity.

The packaged application is generated in the `target/` directory.

## Stop the Application

Press `Ctrl+C` in the terminal running Spring Boot.

Stop the database container:

```bash
docker compose down
```

Database records are preserved in the Docker volume.

## Reset the Database

Stop the Spring Boot application before resetting the database.

WARNING: The following command permanently deletes all
application database records stored in the Docker volume.

```bash
docker compose down -v
docker compose up -d
```

Wait for the database to become healthy, then restart the
Spring Boot application.

Flyway recreates the database schema and inserts the original
sample data.

## Troubleshooting

### Docker Is Not Running

Start Docker Desktop and execute:

```bash
docker compose up -d
```

### Database Connection Failed

Verify that:

- The MySQL container is running and healthy.
- The `.env` file exists in the project root.
- Database credentials are correct.
- The configured database port is available.

Inspect the database logs:

```bash
docker compose logs mysql
```

### Database Port Already in Use

The application uses host port 3307 to avoid conflicts with
existing MySQL installations using port 3306.

If port 3307 is unavailable, change `MYSQL_PORT` in `.env`
and recreate the database container:

```bash
docker compose down
docker compose up -d
```

Restart the Spring Boot application afterward.

### Application Port Already in Use

The default application port is 8080.

Change `server.port` in:

```text
src/main/resources/application.yml
```

Restart the application and access the new port.

### Flyway Migration Validation Failed

Do not modify previously applied migration scripts.

For a disposable local development database, the database
reset procedure can be used to recreate the schema.

Do not reset a database containing important records.

### Charts or Frontend Styling Not Loading

Bootstrap, Bootstrap Icons, and Chart.js are loaded through
external CDNs.

Verify that the browser has an internet connection.

Report tables remain accessible if Chart.js fails to load.

## Project Assumptions and Limitations

- Customer status is derived from hub ownership.
- Customers with at least one hub are considered active.
- Subscription plans are assigned to individual hubs.
- Subscription plan costs are treated as monthly costs.
- Subscription management does not process actual payments.
- Automation management stores rule, trigger, and action
  configurations but does not execute physical IoT operations.
- Device readings and events are stored database records.
- The application does not communicate with physical IoT devices.
- Authentication and authorization are outside the scope
  of this course project.
- The application is intended for local demonstration and
  educational purposes, not production deployment.

## Academic Purpose

This project demonstrates the practical application of
relational database concepts, including:

- Relational schema implementation.
- Entity specialization.
- Primary and foreign keys.
- Referential integrity.
- Many-to-many relationships.
- CRUD operations.
- SQL joins and aggregation.
- Transaction management.
- Database migration.
- Database-driven web application development.

Developed as a Database Management Systems course project.