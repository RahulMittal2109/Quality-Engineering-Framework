# EventHub Performance and Load Test Cases

## Scope and safety

These are API-level checks based on the published EventHub OpenAPI specification. The suites are restricted to a local API host and require `API_PERF_LOAD_APPROVED=true`; scenarios that create or cancel data also require `API_ALLOW_MUTATIONS=true`. They are intentionally bounded: normal profile is one user with five measured operations; peak profile is five concurrent users with three measured operations each (15 measured operations per module). This is a safe smoke-load profile, not a capacity limit or production load plan.

Run against the local development API with `-Dapi.url=http://localhost:3001/api`. Login uses `PERF_API_EMAIL` and `PERF_API_PASSWORD`; those values are read only from the environment and are never logged. Use a unique `PERF_RUN_ID` for a test campaign, and the same value when running the performance and load suites separately so their graph can compare both conditions.

## Basic test cases

| Case ID | Module | Test and expected behavior | Normal condition | Peak condition | Cleanup / notes |
|---|---|---|---|---|---|
| PERF-LOGIN / LOAD-LOGIN | Login | `POST /auth/login` with a valid local test account returns HTTP 200 and a non-empty token. | 5 sequential requests. | 5 users x 3 requests. | Token and credentials are not written to logs or reports. |
| PERF-EVENT-CREATE / LOAD-EVENT-CREATE | Events Creation | `POST /events` with a unique, future-dated event returns HTTP 201 and an event ID. | 5 create requests. | 5 users x 3 create requests. | Each created event is deleted immediately; cleanup requests are excluded from measured POST latency. |
| PERF-BOOKING-CANCEL / LOAD-BOOKING-CANCEL | Cancel Booking | Create a temporary event and booking, then `DELETE /bookings/{id}` returns HTTP 200. | 5 sequential cancellations. | Prepare 15 bookings, then cancel with 5 concurrent users. | The temporary event is deleted after the run; its bookings are isolated test data. |
| PERF-BOOKING-UPDATE / LOAD-BOOKING-UPDATE | Update Booking | Not executable: the published API has no update-booking route or HTTP method. | Skipped without sending a request. | Skipped without sending a request. | Add and document an update endpoint before measuring this feature. |

The EventHub OpenAPI specifies event updates with `PUT /events/{id}`, but it does not define `PUT`/`PATCH /bookings/{id}`. The booking update case is therefore reported as skipped rather than inventing an endpoint.

## Collected measurements

For each measured module and condition the runner records attempts, failures, error rate, elapsed duration, average latency, P95 latency, minimum/maximum latency, and successful-request throughput. No latency or throughput SLA was provided, so results are reported without an arbitrary performance pass threshold. Functional HTTP status failures fail the test.

The Extent report includes a latency comparison chart image for each measured operation. The analysis HTML includes charts and a metrics table; CSV rows are stored in `reports/performance-load-results.csv`. API workloads do not render a browser page, so browser screenshots are not applicable; the generated chart images are attached to the Extent report instead.
