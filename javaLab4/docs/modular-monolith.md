# VROS modular monolith

VROS runs as one Spring Boot application and uses one DataSource. Spring Modulith
discovers packages directly under `com.example.demo`. The module descriptors
declare their allowed dependencies, and each module keeps its implementation in
an `internal` package.

| Module | Responsibility | Dependencies |
| --- | --- | --- |
| `routing` | Manages customers, drivers, depots, vehicles, deliveries, and scenarios. | Uses `identity` for customer and driver accounts and `web` for shared HTTP errors. |
| `identity` | Owns accounts, credentials, tokens, roles, and authentication. | Uses `web` for shared HTTP errors. |
| `optimization` | Queues scenario snapshots, tracks job state, and handles worker acknowledgments. | Uses only `routing :: scenario-inputs` to obtain a snapshot. |
| `dispatch` | Sends queued optimization requests to the Kafka worker and retries unpublished jobs. | Uses only `optimization :: outbox` to receive queue events and publish serialized requests safely. |
| `web` | Provides shared error handling, API versioning filters, and OpenAPI configuration. | None. |

The [generated component diagram](vros-modules.puml) shows code dependencies.
The arrow from dispatch to optimization labeled “listens to” means dispatch
knows the event type owned by optimization. At runtime, the event flows from
optimization to dispatch. Regenerate the diagram, per-module diagrams, and
canvases in `target/spring-modulith-docs` with
`./mvnw -Dtest=ModulithArchitectureTests test`.

## From scenario to worker

1. Optimization calls `ScenarioInputs.snapshot`. Routing resolves the scenario
   and maps available vehicles and deliveries into ordered value records.
2. Optimization stores the versioned worker request in `optimization_jobs`
   and publishes `OptimizationQueued` in the same transaction. The JDBC Event
   Publication Registry also records the listener delivery in that transaction.
3. After commit, the dispatch listener tries to send the request to Kafka.
   Both the listener and the periodic retry use the same pessimistic job lock
   and skip requests already marked published. Outstanding registry entries
   can be replayed and are republished on startup when dispatch is enabled.
   Flyway migration V6 owns the registry table.
4. Optimization correlates the acknowledgment by request ID and preserves the
   first terminal result. The existing Kafka worker consumes the same V1 JSON.

## Remaining coupling

- Routing profiles reference the identity module's `AppUser` entity through
  JPA and share a transaction with account creation. A later refactor could
  retain the database foreign key, store the account ID on each profile, and
  manage account creation and deletion through explicit identity operations.
- Dispatch and optimization coordinate through the database row lock. If Kafka
  accepts a request immediately before a database commit fails, it can receive
  the same request again. The stable request ID and terminal-state check support
  retries. Worker-side deduplication by request ID would avoid recomputing the
  same optimization after such a retry.
- The VROS API and the existing worker each define V1 message types. A shared
  schema plus producer and consumer contract tests would help prevent drift
  when either side evolves the Kafka payload.
