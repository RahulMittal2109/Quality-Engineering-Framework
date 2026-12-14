# EventHub Framework Implementation Plan

## Dependency order

| # | Module | Depends on | Status / prerequisite |
|---|---|---|---|
| 1 | Core framework | Java, Maven, Selenium, configuration | Implemented: config, driver lifecycle, browser selection, and environment-backed settings. |
| 2 | Data provider framework | Core, Apache POI, Jackson, TestNG | Implemented: Excel and JSON readers; sheet/row identifiers keep credential values out of report parameters. |
| 3 | Extent reports | Core, TestNG, screenshots | Implemented: pass/fail/skip descriptions, execution durations, failure screenshots, and rolling logs. |
| 4 | REST Assured | Core configuration, REST Assured | Implemented: shared request specification and systematic Auth, Events, Bookings, Health, and Config API clients/tests in `testngapi.xml`. |
| 5 | Database utility layer | Core configuration, JDBC driver, database access | Implemented: connection factory, parameterized query/validation helpers, and eight TestNG query checks for the `india_cricket` schema. Requires configured database environment variables to execute. |
| 6 | Parallel test execution | Core thread-local driver, TestNG | Implemented: class/method parallel suites and browser selection. |
| 7 | JMeter integration | REST/API behavior, JMeter plugin, approved test target | JMeter scenarios remain planned pending an approved non-production target and SLA. Bounded normal/peak TestNG smoke profiles are implemented for the documented login, event-create, and booking-cancel operations. |
| 8 | Docker Selenium Grid | Core remote-driver support, Docker Compose | Implemented: hub with Chrome/Firefox nodes and `SELENIUM_REMOTE_URL`. Docker runtime validation requires Docker. |
| 9 | Allure reporting | TestNG, Extent listener | Implemented alongside Extent; writes local Allure results and attaches failure screenshots. |
| 10 | OpenTelemetry | Test lifecycle listener, OTLP collector | Implemented as opt-in tracing through `OTEL_EXPORTER_OTLP_TRACES_ENDPOINT`. |
| 11 | Datadog metrics and APM | Test listener, Datadog API key or OTLP-enabled Agent | Metrics are opt-in via environment configuration; APM traces use the OpenTelemetry exporter and require an approved Agent/collector endpoint. |
| 12 | Pact contract testing | REST client, consumer/provider contracts | Planned: requires agreed consumer interactions, provider identity, and verification environment. |
| 13 | Kafka validation | Integration-test layer, Kafka client, broker/topic/schema | Planned: requires broker endpoints, authentication method, topic names, and event schemas. |
| 14 | Azure OpenAI failure analysis | Test diagnostics, redaction policy, Azure deployment | Planned: requires explicit approval for outbound diagnostic data, fields to redact, deployment details, and secrets in the runner. |
| 15 | AI self-healing locators | Failure analysis, locator policy, UI tests | Planned after AI analysis; suggestions must be reviewed and must not silently change test assertions or production locators. |
| 16 | Test impact analysis | Test inventory, Git diff, reliable source-to-test mapping | Planned: implement conservative selection with full-suite fallback whenever changed files cannot be mapped confidently. |

## Dependency graph

```text
Core
├── Data providers ──> UI/API tests
├── Extent ──> Allure attachments
├── REST Assured ──> API tests ──> Pact contracts
├── Database utilities ──> DB tests
├── Parallel execution
├── Docker Grid / BrowserStack
└── Test listener ──> OpenTelemetry ──> Datadog APM
                     └──> Datadog metrics

API + approved non-production target ──> JMeter scenarios and performance gates
Kafka broker + event schema ──> Kafka validation
Redacted failure diagnostics + Azure deployment ──> AI analysis ──> locator suggestions
Test inventory + Git diff mapping ──> test impact analysis
```

## Execution and dependency notes

- `mvn test` selects the UI suite through `testngui.xml`.
- `mvn test -Papi-tests` selects `testngapi.xml`.
- `mvn test -Pdb-tests` selects `testngdb.xml`; `mvn test -Pall-tests` selects `testngall.xml`, which includes UI, API, DB, performance, and load suites.
- `mvn test -Pperformance-tests` and `mvn test -Pload-tests` select the normal and bounded-peak API workloads; both are local-target guarded and add comparative metrics/charts to the reports.
- API mutation lifecycle tests require `API_ALLOW_MUTATIONS=true` and a local API URL; configure a local target with `-Dapi.url=http://localhost:3001/api`.
- API login tests read credentials from the `ValidUser` and `InvalidUser` workbook sheets; credential values are not included in TestNG data-provider parameters.
- The API case inventory and expected response contracts are maintained in `docs/API_Test_Cases.xlsx`; actual result fields are populated only after execution.
- BrowserStack and Datadog credentials must be stored as environment/CI secrets, never in the workbook, YAML files, or test reports.
- BrowserStack cloud execution is an optional remote-browser alternative to the local Docker Grid.
- Performance tests must be limited to a target explicitly approved for load testing; do not point JMeter at the public EventHub host by default.
- Azure OpenAI must receive only explicitly approved, redacted failure data. No page source, screenshots, credentials, or stack traces are sent by the current implementation.
