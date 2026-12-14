# EventHub Performance and Load Analysis

## Current execution status

The report will be generated from local test measurements at `reports/performance-load-analysis.html`. Raw per-run metrics are stored at `reports/performance-load-results.csv`, and chart PNGs are stored under `reports/charts/`. The HTML report is refreshed as performance/load test cases finish and a comparison chart is attached to the Extent test report.

No performance or load run has been executed as part of this change. Actual latency, throughput, and error-rate findings are therefore pending; this document does not substitute sample values for measured results. `Update Booking` is marked unavailable because the current OpenAPI definition contains no update-booking endpoint.

## Workload model

| Condition | Workload | Purpose |
|---|---|---|
| Normal | One user, five measured operations for each supported module | Establish a small sequential baseline. |
| Bounded peak | Five concurrent users, three measured operations each (15 per module) | Observe behavior under a conservative concurrent burst. |

These are deliberately small local smoke loads. They are not a capacity test and must not be pointed at the public EventHub API. Increase load only on a specifically approved non-production environment with agreed traffic limits and SLAs.

## Analysis fields

- **Average latency / P95 latency:** response-time distribution per measured operation.
- **Throughput:** successful measured operations per second over the workload window.
- **Failures / error rate:** requests not returning the documented success status and their percentage; the suite fails if any measured request fails.
- **Functional checks:** login returns HTTP 200, event creation returns HTTP 201, and booking cancellation returns HTTP 200.
- **Data cleanup:** temporary events are removed; cancellation-load bookings are created against an isolated temporary event which is removed after the scenario.

No pass/fail latency gates are configured because target SLAs have not been supplied. Compare normal and bounded-peak graphs and agree thresholds before using results as a release gate.

## Execution

Set `API_PERF_LOAD_APPROVED=true`, `API_ALLOW_MUTATIONS=true`, `PERF_API_EMAIL`, and `PERF_API_PASSWORD` in the local test process. Point `api.url` at the local development API. Keep credentials out of command history, source files, reports, and logs.

Run `mvn test -Pperformance-tests -Dapi.url=http://localhost:3001/api` and `mvn test -Pload-tests -Dapi.url=http://localhost:3001/api` using the same `PERF_RUN_ID` to compare separate runs. `mvn test -Pall-tests` includes both suites, along with UI, API, and DB suites. Performance/load cases skip automatically when the explicit approval flag or local-target requirement is not met.

## Reporting and screenshots

Test descriptions and pass/fail/skip statuses are written to `reports/ExtentReport.html`; execution summaries are written to `logs/automation.log`. Normal-versus-peak charts are attached to the Extent report and embedded in the generated analysis HTML. As these are API tests with no browser session, UI screenshots are not produced; the performance charts are the report images for these scenarios.
