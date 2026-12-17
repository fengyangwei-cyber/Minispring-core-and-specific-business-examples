# Test resources

D-owned test data, fixtures and evidence pointers.

## Data files

| File | Purpose |
|---|---|
| `venue-test-data.properties` | Deterministic acceptance data for the venue registration scenario (T14 / V01 / V02): activity id, room, leader, saved record and expected receipt. |

`VenueTestData` loads this file as UTF-8 so both the workflow test and the container
integration test use the same inputs and expected values.

## Shared fixtures

Reusable, deterministic fixtures live in
`src/test/java/edu/whu/minispring/tests/support`:

- `TraceRecorder` — ordered event recorder and standard-stream capture for interceptor
  traces.
- `CountingBean` / `DependentService` / `CircularA` / `CircularB` — constructor, init and
  destroy counts, constructor injection and cycle scenarios.
- `Greeting`, `FirstGreeting`, `SecondGreeting`, `QualifiedGreetingService` — type
  ambiguity and `@Qualifier` scenarios.
- `MonitoredOperations`, `MonitoredBean`, `MonitoredConsumer` — monitored targets, failure
  propagation and proxy injection.
- `LifecycleAlpha`, `LifecycleBeta`, `MultiLifecycleBean` — lifecycle ordering.
- `FailingConstructorBean`, `FailingInitBean`, `FailingDestroyBean`,
  `MultipleConstructorBean`, `NoInterfaceMonitoredBean` — framework failure scenarios.
- `RecordingVenueStore`, `RecordingVenueNoticeSender`, `RecordingLibraryNoticeSender` —
  observable, network-free store and notice stand-ins. Production `VenueStore`,
  `EmailNoticeSender` and `CampusNoticeSender` also retain their deliveries in memory.
- `VenueTestData` — public venue scenario constants loaded from this resource directory.

Each test must create its own container and reset static fixture counters before use.
Fixtures contain no randomness, timing dependencies, real network calls or container
imports.

## Evidence pointers

| Scope | Evidence |
|---|---|
| T14 venue end-to-end | `edu.whu.minispring.tests.T14VenueIntegrationTest#t14_venueRegistrationEndToEnd` |
| Venue workflow rules | `edu.whu.minispring.tests.VenueServiceTest` |
| T14 email versus campus qualifier | `T14VenueIntegrationTest#venueServiceUsesEmailQualifierWhenBothNoticeCandidatesExist` |

T01–T13 and T15–T18 tests are owned by their respective module owners. Their shared
fixtures are listed above. An evidence entry only counts as passed after the named test
has been executed in the current workspace; pending core phases must not be reported as
passing.
