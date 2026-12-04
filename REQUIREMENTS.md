# CrisisSync – Requirements

---

## 1. Scope

This document defines the requirements for two operations of the CrisisSync system:

1. **Operation 1 – Reserve a resource package for a task, including reporting task completion** (sections 1–10).
2. **Operation 2 – Produce and display the timeliness and service level report** (sections 11–14).

Requirement identifiers: `FR-R#` / `NFR-R#` (Operation 1) and `FR-S#` / `NFR-S#` (Operation 2).
The number after the letter keeps the original section and item number (e.g., `NFR-R2.3` = section 2, item 3).

---

## 2. Operation 1 – Reserve Resource Package and Report Task Completion

Sections:
1. The system allows defining a resource package for a task.
2. The system allows reserving a resource package for a task.
3. The system allows checking resource availability.
4. The system allows handling a resource package reservation failure.
5. The system allows automatic resource allocation.
6. The system allows status updates following a resource reservation.
7. The system allows handling faults in reserved equipment.
8. The system allows reporting task completion.
9. The system allows synchronizing task and resource updates.
10. The system allows logging reservation and task completion actions.

### 2.1 Functional Requirements (FR)

| ID | Requirement |
|----|-------------|
| FR-R1.1 | The system shall allow the Dispatcher to define the resources required for a task. |
| FR-R2.1 | The system shall allow the Dispatcher to reserve a resource package for a task. |
| FR-R4.1 | The system shall allow cancelling (rolling back) the reservation transaction. |
| FR-R4.5 | The system shall allow displaying an error message to the Dispatcher. |
| FR-R5.1 | The system shall allow the Dispatcher to select a criterion for resource allocation. |
| FR-R5.3 | The system shall allow performing an alternative allocation attempt. |
| FR-R6.1 | The system shall allow updating the status of resources. |
| FR-R6.3 | The system shall allow updating the state of a task. |
| FR-R7.1 | The system shall allow reporting a fault in an equipment item. |
| FR-R7.5 | The system shall allow the Dispatcher to assign a replacement equipment item. |
| FR-R8.1 | The system shall allow a Field Commander to report task completion. |
| FR-R8.6 | The system shall allow releasing the resources reserved for a task. |
| FR-R8.9 | The system shall allow advancing tasks that depend on a completed task. |
| FR-R9.1 | The system shall allow transmitting task state updates to the workstations. |
| FR-R9.2 | The system shall allow transmitting resource status updates to the workstations. |
| FR-R10.1 | The system shall allow logging resource updates. |
| FR-R10.2 | The system shall allow logging task state transitions. |

### 2.2 Non-Functional Requirements (NFR)

| ID | Requirement |
|----|-------------|
| NFR-R1.2 | The resource package shall include exactly one Field Commander. |
| NFR-R2.2 | Reservation of a resource package shall be performed manually or automatically. |
| NFR-R2.3 | Resource reservation shall be allowed only for a task in the *Ready* state. |
| NFR-R2.4 | Resource reservation shall be allowed only for available resources. |
| NFR-R2.5 | Each resource shall be reserved for at most one task at any given time. |
| NFR-R2.6 | Reserving a Field Commander for a task shall not prevent them from continuing to work in the system. |
| NFR-R3.1 | The records of the requested resources shall be locked before their availability is checked. |
| NFR-R3.2 | The availability of all resources in the package shall be checked before the reservation is performed. |
| NFR-R3.3 | Reservation of the resource package shall be performed in a single SQL transaction. |
| NFR-R3.4 | The relational database shall be the single source of truth. |
| NFR-R3.5 | When the same resource is reserved by concurrent requests, only one reservation request shall succeed. |
| NFR-R4.2 | The reservation transaction shall be rolled back entirely if at least one resource in the package is not available. |
| NFR-R4.3 | No resource in the package shall be reserved if the reservation fails. |
| NFR-R4.4 | The task shall remain in the *Ready* state if the reservation fails. |
| NFR-R4.6 | The error message shall be displayed to the Dispatcher if the reservation fails. |
| NFR-R4.7 | The error message shall be clear to the Dispatcher. |
| NFR-R4.8 | The Dispatcher's screen shall be updated to the current state of the resources if the reservation fails. |
| NFR-R5.2 | Automatic resource allocation shall be performed according to the selected criterion. |
| NFR-R5.4 | An alternative allocation attempt shall be performed automatically when a resource allocation conflict occurs. |
| NFR-R5.5 | The alternative allocation shall use the next best available alternative. |
| NFR-R5.6 | The number of alternative allocation attempts shall not exceed two. |
| NFR-R5.7 | An alternative allocation attempt shall be performed without any additional request from the Dispatcher. |
| NFR-R5.8 | Alternative allocation attempts shall not delay the server for other users. |
| NFR-R5.9 | The allocation shall fail only if no alternative is available in the pool. |
| NFR-R5.10 | The system shall be extensible to support adding new resource allocation criteria. |
| NFR-R6.2 | The status of the resources shall be updated to *Reserved* after a successful reservation. |
| NFR-R6.4 | The task state shall be updated to *Active* after a successful reservation of the entire resource package. |
| NFR-R7.2 | Fault reporting shall be allowed to an operational team member or a Field Commander during an active task. |
| NFR-R7.3 | Fault reporting shall be performed in real time. |
| NFR-R7.4 | The status of the equipment item shall be updated to *Faulty* immediately after the report. |
| NFR-R7.6 | Assigning a replacement equipment item shall be required when an equipment fault occurs during an active task. |
| NFR-R8.2 | Reporting task completion shall be allowed only to the Field Commander assigned as the commander of that task. |
| NFR-R8.3 | Reporting task completion shall be performed from the event status screen. |
| NFR-R8.4 | The task state shall be updated to *Completed* after its completion is reported. |
| NFR-R8.5 | *Completed* shall be a final state of a task. |
| NFR-R8.7 | The resources shall be released immediately upon task completion. |
| NFR-R8.8 | The status of the released resources shall be updated to *Available*. |
| NFR-R8.10 | A dependent task shall automatically move to the *Ready* state after all of its prerequisite tasks are completed. |
| NFR-R9.3 | Updates shall be transmitted immediately to all relevant workstations. |
| NFR-R9.4 | Updates shall be transmitted using a Push Server. |
| NFR-R9.5 | Updates shall be transmitted without polling by the client. |
| NFR-R10.3 | Each logged action shall include the exact time it was performed. |
| NFR-R10.4 | Each logged action shall include the user who performed it. |

---

## 3. Operation 2 – Produce and Display the Timeliness and Service Level Report

Sections:

11. The system allows recording times for calculating handling times.
12. The system allows calculating event handling times.
13. The system allows producing the timeliness and service level report.
14. The system allows displaying the timeliness and service level report.

### 3.1 Functional Requirements (FR)

| ID | Requirement |
|----|-------------|
| FR-S11.1 | The system shall allow recording the opening time of an event. |
| FR-S12.1 | The system shall allow identifying the closing time of the last task in an event. |
| FR-S12.2 | The system shall allow calculating the handling duration of an event. |
| FR-S12.4 | The system shall allow calculating the average event handling time. |
| FR-S13.4 | The system shall allow the System Administrator to produce the report on demand. |
| FR-S13.5 | The system shall allow the System Administrator to select a month for producing the report. |
| FR-S14.1 | The system shall allow the System Administrator to view the timeliness and service level report. |

### 3.2 Non-Functional Requirements (NFR)

| ID | Requirement |
|----|-------------|
| NFR-S11.2 | The opening time of an event shall be recorded automatically. |
| NFR-S12.3 | The handling duration of an event shall be calculated from the opening time of the event until the closing time of its last task. |
| NFR-S12.5 | The average handling time shall be calculated separately for each event type. |
| NFR-S13.1 | The report shall be produced automatically or on demand. |
| NFR-S13.2 | Automatic production of the report shall be performed at the end of each month. |
| NFR-S13.3 | The time of automatic production shall be determined by the system clock. |
| NFR-S13.6 | Selecting a month for on-demand report production shall be allowed only for a past month. |
| NFR-S13.7 | Adding a new report of a similar nature shall require minimal development effort. |
| NFR-S14.2 | The average event handling times shall be displayed broken down by event type. |
