# TIPlus Document Processor

This Java web application validates credentials in an Oracle (or H2) database, accepts TIPlus documents from a specific folder, updates the database with document details and a timestamp, and generates an ISO20022 XML response file.

## Features
- **Credential Validation**: Validates username and password against a `USERS` table.
- **Folder Watching**: Periodically scans `tiplus_folder` for new documents.
- **Database Integration**: Stores document history and status in `TIPLUS_DOCUMENTS`.
- **ISO20022 Response**: Generates `pain.002.001.10` compliant XML responses.
- **AI Labeling (New)**: Weighted consensus algorithm for data labeling quality control, inspired by Scale AI.

## AI Labeling System
The application now includes a backend for AI data labeling:
- **Weighted Consensus**: Final labels are determined by worker reputation.
- **Reputation Tracking**: Workers gain or lose reputation based on their agreement with the crowd.
- **REST API**: Endpoints for managing workers, tasks, and annotations.

See [WALKTHROUGH.md](WALKTHROUGH.md) for detailed documentation.

## Setup

### Prerequisites
- Java 17+
- Maven 3.6+

### Database Configuration
By default, the application uses an in-memory H2 database for demonstration. To use Oracle, update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:oracle:thin:@//localhost:1521/XEPDB1
spring.datasource.driverClassName=oracle.jdbc.OracleDriver
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
spring.jpa.database-platform=org.hibernate.dialect.OracleDialect
```

### Running the Application
1.  **Clone the repository.**
2.  **Build the project**:
    ```bash
    mvn clean install
    ```
3.  **Run the application**:
    ```bash
    mvn spring-boot:run
    ```

### REST API - Credentials Validation
The application provides a REST endpoint to validate credentials:
- **URL**: `POST /api/auth/login`
- **Body**:
  ```json
  {
    "username": "admin",
    "password": "secretpassword"
  }
  ```

### Workflow
1.  Place a document (e.g., `doc1.txt`) in the `tiplus_folder`.
2.  The application will automatically pick up the file, save its details to the database, and move it to `archive_folder`.
3.  An ISO20022 response file (e.g., `RESP_doc1.txt.xml`) will be generated in the `response_folder`.

## Testing
Run automated JUnit tests using:
```bash
mvn test
```
