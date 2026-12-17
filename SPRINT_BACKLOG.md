# CrisisSync Sprint Backlog

**Group:** 16  
**Course:** 61756 – Software Engineering Methods  
**Submission:** Assignment 2, Part C

## Team and responsibilities

| Full name | Student ID | College email | Scrum role | Main responsibilities |
| --- | --- | --- | --- | --- |
| Kossai Habiballah | 318487519 | kossai.habiballah@e.braude.ac.il | Scrum Master | OCSF, UML  |
| Seren Amoun | 215081084 | seren.amoun@e.braude.ac.il | Product Owner | UML, Testing |
| Leen Abusalah | 212920672 | leen.abusalah@e.braude.ac.il | Development Team | UML, JavaFX |
| Shada Dabah | 326447000 | shada.dabah@e.braude.ac.il | Development Team | UML, DB |


## Product Backlog

| ID | Backlog item | Requirement or deliverable |
| --- | --- | --- |
| PB-01 | Model the resource reservation and task completion activity. | Operation 1 |
| PB-02 | Model the SLA report generation and viewing activity. | Operation 2 |
| PB-03 | Define the ECB architecture and model package dependencies. | Assignment 2 Part A |
| PB-04 | Complete the ECB class diagram and document the selected design pattern. | Assignment 2 Part A |
| PB-05 | Model the reservation sequence, including success, race conflict, cancellation, and task completion. | Assignment 2 Part A, Operation 1 |
| PB-06 | Model the SLA report sequence, including on-demand generation for a past month. | Assignment 2 Part A, Operation 2 |
| PB-07 | Create and seed the MySQL equipment schema and implement JDBC access. | Assignment 2 Part B |
| PB-08 | Implement the OCSF server and equipment update protocol. | Assignment 2 Part B |
| PB-09 | Prevent competing prototype reservations and return a conflict to each losing client. | Assignment 2 Part B, NFR-R3.5 |
| PB-10 | Build the JavaFX client for connection, equipment viewing and updates, and success or conflict feedback. | Assignment 2 Part B |
| PB-11 | Broadcast successful updates and refresh connected clients automatically. | Assignment 2 Part B, FR-R9.2, NFR-R9.3–NFR-R9.5 |
| PB-12 | Build the server monitor for client connections and the live request log. | Assignment 2 Part B |
| PB-13 | Package both runnable JARs and test one server and three client computers. | Assignment 2 Part B |
| PB-14 | Combine the UML diagrams, finalize GitHub documentation, and assemble the Assignment 2 submission. | Assignment 2 Parts A and C |
| PB-15 | Implement task resource package definition and validate the Field Commander requirement. | FR-R1.1, NFR-R1.2 |
| PB-16 | Implement manual and automatic package reservations, availability checks, allocation criteria, and alternative attempts. | FR-R2.1, FR-R5.1, FR-R5.3, NFR-R2.2–NFR-R2.6, NFR-R5.2–NFR-R5.10 |
| PB-17 | Implement atomic package reservation, status changes, conflict rollback, and dispatcher feedback. | NFR-R3.1–NFR-R3.5, FR-R4.1, FR-R4.5, NFR-R4.2–NFR-R4.8, FR-R6.1, FR-R6.3, NFR-R6.2, NFR-R6.4 |
| PB-18 | Implement equipment fault reporting and replacement assignment for active tasks. | FR-R7.1, FR-R7.5, NFR-R7.2–NFR-R7.4, NFR-R7.6 |
| PB-19 | Implement authorized task completion, resource release, and advancement of dependent tasks. | FR-R8.1, FR-R8.6, FR-R8.9, NFR-R8.2–NFR-R8.5, NFR-R8.7, NFR-R8.8, NFR-R8.10 |
| PB-20 | Synchronize task and resource updates across workstations and record the user and timestamp for audit events. | FR-R9.1, FR-R9.2, NFR-R9.3–NFR-R9.5, FR-R10.1, FR-R10.2, NFR-R10.3, NFR-R10.4 |
| PB-21 | Record event opening times, identify the final task closing time, and calculate average handling time by event type. | FR-S11.1, NFR-S11.2, FR-S12.1, FR-S12.2, FR-S12.4, NFR-S12.3, NFR-S12.5 |
| PB-22 | Generate SLA reports automatically at month end and on demand for a selected past month. Display results by event type and support adding similar reports. | FR-S13.4, FR-S13.5, NFR-S13.1–NFR-S13.3, NFR-S13.6, NFR-S13.7, FR-S14.1, NFR-S14.2 |
| PB-23 | Test both end-to-end operations and prepare the final Assignment 3 deliverables. | Operations 1 and 2, Assignment 3 |

## Sprint Backlog

### Sprint 1 (20–26 November 2026)

**Sprint Goal:** Model both workflows and establish the ECB architecture and package structure.

| Backlog ID | Selected task | Estimated hours | Owner | End-of-sprint status |
| --- | --- | --- | --- | --- |
| PB-01 | Create the resource reservation activity diagram. | 9 | Seren | Done |
| PB-02 | Create the SLA report activity diagram. | 6 | Leen | Done |
| PB-03 | Define ECB responsibilities and create the package diagram. | 10 | Shada | Done |

### Sprint 2 (27 November–3 December 2026)

**Sprint Goal:** Complete the ECB class model and align the two sequence diagrams with it.

| Backlog ID | Selected task | Estimated hours | Owner | End-of-sprint status |
| --- | --- | --- | --- | --- |
| PB-04 | Complete the class diagram and annotate the design pattern. | 34 | Kossai & Shada | Carried over |
| PB-05 | Create the resource reservation sequence diagram. | 14 | Seren | Carried Over |
| PB-06 | Create the SLA report sequence diagram. | 6 | Leen | Carried Over |

### Sprint 3 (4–10 December 2026)

**Sprint Goal:** Build the MySQL and OCSF server foundation and implement reservation conflict handling.

| Backlog ID | Selected task | Estimated hours | Owner | End-of-sprint status |
| --- | --- | --- | --- | --- |
| PB-04 | Complete the class diagram and annotate the design pattern. | 6 | Kossai & Shada | Done |
| PB-05 | Create the resource reservation sequence diagram. | 2 | Seren | Done |
| PB-06 | Create the SLA report sequence diagram. | 3 | Leen | Done |
| PB-07 | Create the MySQL schema, seed equipment, and implement the equipment DAO. | 6 | Kossai & Shada | Done |
| PB-08 | Implement the OCSF protocol and route equipment requests on the server. | 5 | Kossai & Shada | Done |
| PB-09 | Implement and verify the chosen concurrency mechanism. | 4 | Kossai & Shada | Done |

### Sprint 4 (11–17 December 2026)

**Sprint Goal:** Integrate JavaFX, verify live updates on four computers, and prepare Assignment 2 for submission.

| Backlog ID | Selected task | Estimated hours | Owner | End-of-sprint status |
| --- | --- | --- | --- | --- |
| PB-10 | Complete the JavaFX client interface and update feedback. | 6 | Leen | Done |
| PB-11 | Broadcast equipment updates and verify refresh on all clients. | 3 | All | Done |
| PB-12 | Complete the server connection monitor and request log. | 4 | Kossai | Done |
| PB-13 | Build both JARs and run connection, read, write, and concurrent reservation checks on four computers. | 5 | Shada | Done |
| PB-14 | Combine the UML diagrams, finalize the Markdown files, and assemble the submission ZIP. | 4 | Seren | Done |
