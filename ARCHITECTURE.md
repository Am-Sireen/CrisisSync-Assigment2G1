# CrisisSync – Architecture

**Group:** 16  
**Course:** 61756 – Software Engineering Methods  
**Submission:** Assignment 2

## 1. Team and responsibilities

| Full name | Student ID | College email | Scrum role | Main responsibilities |
| --- | --- | --- | --- | --- |
| Kossai Habiballah | 318487519 | kossai.habiballah@e.braude.ac.il | Scrum Master | OCSF, UML |
| Seren Amoun | 215081084 | seren.amoun@e.braude.ac.il | Product Owner | UML, Testing |
| Leen Abusalah | 212920672 | leen.abusalah@e.braude.ac.il | Development Team | UML |
| Shada Dabah | 326447000 | shada.dabah@e.braude.ac.il | Development Team | UML, DB |

The task-level split per sprint is in [SPRINT_BACKLOG.md](SPRINT_BACKLOG.md).

## 2. UML diagrams

All diagrams are modelled in one Visual Paradigm project, [G16_Assignment2.vpp](diagrams/G16_Assignment2.vpp). The images below are exported from it. The PlantUML source of each diagram is in [diagrams/](diagrams/).

### 2.1 Activity diagrams

**Operation 1 – Reserve a resource package and report task completion.** All-or-nothing reservation of the whole package, rollback when one resource is unavailable, completion by the assigned Field Commander, release of resources and promotion of dependent tasks. Source: [Activity_Reservation.puml](diagrams/Activity_Reservation.puml)

![Activity diagram – Operation 1](diagrams/Activity_Reservation_Diagram.png)

**Operation 2 – Produce and display the SLA report.** Triggered by the month-end clock or by the System Administrator for a past month, average handling time per event type. Source: [Activity_SLA_Report.puml](diagrams/Activity_SLA_Report.puml)

![Activity diagram – Operation 2](diagrams/Activity_SLA_Report.png)

### 2.2 ECB class diagram

Every class is stereotyped as `<<boundary>>`, `<<control>>` or `<<entity>>` and placed in its client, server or common package. Source: [class_diagram_ecb.puml](diagrams/class_diagram_ecb.puml)

![ECB class diagram](diagrams/CrisisSync_ECB_Class_Diagram.png)

### 2.3 Sequence diagrams

**Operation 1 – Reservation.** Success, race conflict, cancellation and task completion. Source: [Sequence_Reservation.puml](diagrams/Sequence_Reservation.puml)

![Sequence diagram – Reservation](diagrams/Sequence_Reservation_Diagram.png)

**Operation 2 – SLA report.** On-demand generation for a past month and the automatic month-end run. Source: [Sequence_SLA_Report.puml](diagrams/Sequence_SLA_Report.puml)

![Sequence diagram – SLA report](diagrams/Sequence_SLA_Report_VP_Import.png)

### 2.4 Package diagram

Dependencies between the client, server and common layers, the course OCSF library, JavaFX and JDBC. Source: [package_diagram.puml](diagrams/package_diagram.puml)

![Package diagram](diagrams/CrisisSync_Package_Diagram.png)

## 3. Design pattern: Observer

**Problem.** Every workstation (dispatchers, logistics officers, field commanders) must see a change to a task or a resource as soon as it is committed, without pressing Refresh and without polling the server.

**Solution in the class diagram.**

| Role in the pattern | Class |
| --- | --- |
| Subject | `NotificationControl` – `subscribe(observer)`, `unsubscribe(observer)`, `publish(event)` |
| Observer interface | `StatusObserver` – `update(event: StatusEvent)` |
| Concrete observer | `CrisisSyncServer` – receives the event and pushes it to the relevant clients |
| Publishers | `ReservationControl`, `TaskControl`, `ResourceControl`, `IncidentControl` |

After a transaction commits, the control publishes a `StatusEvent`. `NotificationControl` notifies every subscribed observer, and `CrisisSyncServer` pushes the change over OCSF to the stations of that incident. The controls do not know who listens, so a new kind of listener (for example an audit or log view) is a new `StatusObserver` with no change to the controls.

**In the prototype.** The same idea runs live: after a successful update the server pushes the saved row to all connected clients with OCSF `sendToAllClients` (`EQUIPMENT_UPDATED`), and every client table updates without a refresh.

**Other patterns in the class diagram.**

| Pattern | Where | Why |
| --- | --- | --- |
| Strategy | `AllocationStrategy` / `NearestResourceStrategy`, used by `ReservationControl.autoAllocate` | New allocation criteria are added as new classes, with no change to `ReservationControl`. |
| Template Method | `Report.generate()` → `filterByMonth()` → `calculate()`; subclasses `SLAReport`, `ResourceUtilizationReport` | A new monthly report is a new subclass that implements only `calculate()`. |
| Adapter | `SettlementGateway` / `SettlementAdapter` | Wraps the external national settlement system (simulated stub). |

## 4. Race Condition prevention in the prototype

**The scenario.** Three clients load the equipment table and see item 101 as `Available`, version 1. All three press *Reserve* at the same moment. Without protection, all three writes succeed and the last one silently overwrites the others (Lost Update).

**The mechanism: optimistic locking with a version column.**

1. Table `Equipment` has a column `version INT NOT NULL DEFAULT 1` (schema and seed data: `crisissync_proto.sql`).
2. The client sends the version it saw on screen (`UpdateEquipmentRequest.expectedVersion`).
3. `ResourceDAO.updateWithVersion` runs one atomic statement:

   ```sql
   UPDATE Equipment
   SET status = ?, current_station_id = ?, last_status_update = NOW(), version = version + 1
   WHERE equipment_id = ? AND version = ?
     AND status = 'Available'      -- added only when the new status is Reserved
   ```

4. MySQL (InnoDB) locks the row, so concurrent UPDATEs on the same row run one after the other. Only the first one still matches `version = 1`. It sets the version to 2, and every later UPDATE matches 0 rows.
5. `executeUpdate()` decides the result:
   - **1 row → WINNER.** The server reads the saved row, answers `OK` to that client, and broadcasts `EQUIPMENT_UPDATED` to all clients.
   - **0 rows → CONFLICT.** The server answers `CONFLICT` with a clear message. The client shows a warning ("another dispatcher was faster") and reloads the table, so the user sees the current state.

The check and the write are a single SQL statement, so no other request can slip in between them. No Java-level lock is needed, and it also works when the server handles each client on its own thread. The server monitor logs every step (`[REQUEST]`, `[WINNER]`, `[CONFLICT]`, `[BROADCAST]`).

**How it was verified.**

- **Automated:** `RaceConditionTest` (server module) starts 10 clients, releases them at the same moment with a `CountDownLatch`, and asserts exactly 1 `OK`, 9 `CONFLICT`, version 1 → 2 exactly once, status `Reserved`, and that every client received the broadcast.
- **Manual (defense setup):** 1 server and 3 client computers reserve item 101 at the same time. One client gets the success message, two get the Conflict alert, and all three tables show item 101 as `Reserved`.

Reset item 101 before each demo:

```sql
UPDATE crisissync_proto.Equipment
SET status = 'Available', current_station_id = 1, version = 1
WHERE equipment_id = 101;
```

**In the full system (Assignment 3).** Reserving a package needs several rows to change together, so `ReservationControl` uses one JDBC transaction: `setAutoCommit(false)`, lock the task and all requested resources with `SELECT ... FOR UPDATE`, check them, update all of them, then `commit()`, or `rollback()` if any resource is unavailable (all-or-nothing, as in the activity and class diagrams).
