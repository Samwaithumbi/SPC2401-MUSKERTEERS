# MUSKERTEERS — KYUCampusGrade

**Course:** SPC 2401 – Distributed Operating Systems  
**Institution:** Kirinyaga University  
**Project:** KYUCampusGrade  
**Version:** 1.0.0  
**Technology:** Java 17, Java RMI, Maven, JUnit 5

## 1. Project Overview

KYUCampusGrade is a distributed student grading system developed using Java Remote Method Invocation (RMI). It enables lecturers to submit and publish student marks while allowing students to retrieve their marks and receive notifications when results are published.

The system demonstrates distributed object communication, remote method invocation, concurrency management, subscription-based notifications and basic fault handling.

## 2. System Features

- **Mark submission:** Lecturers can submit marks for students.
- **Mark retrieval:** Students can remotely retrieve their marks using their student ID and unit code.
- **Mark publication:** Lecturers can initiate publication of marks for a unit.
- **Student notifications:** Students can subscribe to receive notifications when marks are published.
- **Subscription management:** Student subscriptions are maintained using leases and can be renewed or cancelled.
- **Concurrent processing:** The server supports concurrent requests and protects shared mark data.
- **Fault handling:** Remote communication failures are handled using exceptions, bounded retries and request identifiers for idempotent submissions.
- **Automated testing:** Unit tests cover the grading service, mark storage, concurrency and notification functionality.

## 3. Technologies and Requirements

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| Java RMI | Distributed communication |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| Git and GitHub | Version control and collaboration |

### Prerequisites

Install the following before running the application:

1. JDK 17 or later.
2. Apache Maven 3.8 or later.
3. Git.
4. A terminal such as PowerShell or Command Prompt.

Verify the installations:

```powershell
java -version
javac -version
mvn -version
git --version
```

## 4. Project Structure

```text
SPC2401-MUSKERTEERS/
│
├── src/
│   └── main/
│       └── java/
│           └── grade/
│               ├── client/
│               │   ├── LecturerClient.java
│               │   └── StudentClient.java
│               │
│               ├── interfaces/
│               │   ├── GradeService.java
│               │   └── StudentListener.java
│               │
│               ├── model/
│               │   ├── GradeNotFoundException.java
│               │   └── Subscription.java
│               │
│               ├── notification/
│               │   └── NotificationManager.java
│               │
│               └── server/
│                   ├── GradeServer.java
│                   ├── GradeServiceImpl.java
│                   └── MarksStore.java
│
├── tests/
│   └── grade/
│       ├── notification/
│       └── server/
│
├── docs/
├── evidence/
├── scripts/
├── .gitignore
├── pom.xml
├── README.md
└── TEAM.md
```

## 5. Building the Application

Clone the repository:

```powershell
git clone https://github.com/Samwaithumbi/SPC2401-MUSKERTEERS.git
```

Navigate into the project:

```powershell
cd SPC2401-MUSKERTEERS
```

Compile the application:

```powershell
mvn clean compile
```

Run the automated tests:

```powershell
mvn clean test
```

Build the application:

```powershell
mvn clean package
```

## 6. Running the Application

Open separate terminal windows for the server, lecturer client and student client.

### Step 1: Start the RMI server

From the project root:

```powershell
mvn exec:java "-Dexec.mainClass=grade.server.GradeServer"
```

The server starts the RMI registry, exports the grading service and binds it for remote access.

Keep this terminal running.

### Step 2: Start the lecturer client

Open another terminal in the project directory:

```powershell
mvn exec:java "-Dexec.mainClass=grade.client.LecturerClient"
```

The lecturer client provides options to:

1. Submit student marks.
2. Publish marks for a unit.
3. Exit the application.

### Step 3: Start the student client

Open another terminal:

```powershell
mvn exec:java "-Dexec.mainClass=grade.client.StudentClient" "-Dexec.args=2323"
```

Replace `2323` with the required student ID.

The student client allows students to:

1. Retrieve their marks.
2. Renew their notification subscription.
3. Unsubscribe and exit.

### Important operational notes

- The default RMI registry port is `1099`.
- The default service port is `1100`.
- The default server host is `localhost`.
- The server must be running before clients connect.
- For different machines, configure the RMI server hostname and network/firewall settings appropriately.
- Students must maintain an active subscription to receive publication notifications. Subscriptions use a lease that expires unless renewed.

## 7. Configuration

The server supports the following Java system properties:

| Property | Default | Description |
|---|---|---|
| `rmi.registry.port` | `1099` | RMI registry port |
| `rmi.service.port` | `1100` | Exported service port |
| `rmi.server.host` | `localhost` | Server hostname |
| `rmi.response.timeout` | `5000` | Client response timeout where configured |

Example:

```powershell
mvn exec:java "-Dexec.mainClass=grade.server.GradeServer" "-Drmi.registry.port=1099" "-Drmi.service.port=1100"
```

Use the same host and registry configuration when connecting remote clients.

## 8. Testing

Automated tests are located in the `tests/` directory.

Run all automated tests:

```powershell
mvn clean test
```

The test suite covers:

- Mark submission and retrieval.
- Validation of invalid marks.
- Handling unknown students.
- Request identifier validation and duplicate submissions.
- Mark storage and retrieval.
- Concurrent submissions.
- Student notification and subscription behaviour.

Test execution reports are generated under:

```text
target/surefire-reports/
```

Additional testing evidence is maintained in the `evidence/` directory.

## 9. Distributed System Design

The application uses Java RMI to support remote communication between lecturer/student clients and the grading server.

The main remote service is defined by `GradeService`, while `StudentListener` provides the remote callback interface used for student notifications.

The server separates responsibilities into:

- `GradeServiceImpl`: Implements the remote grading operations.
- `MarksStore`: Maintains student marks.
- `NotificationManager`: Manages subscriptions and notification delivery.
- `Subscription`: Represents an individual student subscription and its lease.

Shared data structures use concurrent collections, and notification callbacks are dispatched using a separate thread pool.

## 10. Known Limitations

- Marks and request-idempotency records are maintained in memory and are not durable across server restarts.
- The system is a demonstration implementation and does not provide a production database.
- Authentication, authorization and encrypted communication require further implementation before deployment in a real university environment.
- Network failures may interrupt remote operations, although the client includes bounded retry handling.

## 11. Version Control and Collaboration

The project is maintained using Git and GitHub.

Repository: https://github.com/Samwaithumbi/SPC2401-MUSKERTEERS

The team workflow includes:

1. Feature branches for individual development tasks.
2. Meaningful and focused commits.
3. Pull requests for reviewing changes.
4. Merging approved changes into the main branch.
5. Maintaining project documentation and testing evidence.

See `TEAM.md` for team membership and responsibilities.

## 12. Academic Information

**Course:** SPC 2401 – Distributed Operating Systems  
**Institution:** Kirinyaga University  
**Group:** MUSKERTEERS  
**Project:** KYUCampusGrade  
**Submission version:** 1.0.0
