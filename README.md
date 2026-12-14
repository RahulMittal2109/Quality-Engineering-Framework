# Quality Engineering Framework

EventHub automation framework using Java, Selenium, TestNG, Maven, and the Page Object Model.

## Project layout

- `src/main/java/com/framework/core`, `pages`, `dataprovider`, `api`, and `database` contain shared framework components.
- `reporting`, `utilities`, `retry`, `telemetry`, and `datadog` provide execution support.
- `docker`, `ai`, `pact`, `kafka`, and `testimpact` hold optional integrations; package markers identify planned modules that are not yet active.
- `src/test/java/com/framework/tests` groups UI, API, database, data-provider, performance/load, and support tests by purpose.
- `docs/`, `jmeter/`, `docker-compose.yml`, and `browserstack.yml` contain usage documents and optional execution configurations.
- Generated reports, logs, screenshots, and Allure results are written under the ignored `reports/` directory.

## Run tests

Run the UI suite with `mvn test`, API tests with `mvn test -Papi-tests`, database tests with `mvn test -Pdb-tests`, performance tests with `mvn test -Pperformance-tests`, load tests with `mvn test -Pload-tests`, or all suites with `mvn test -Pall-tests`. The API suite covers Auth, Events, Bookings, Health, and Config. The database suite targets `india_cricket` and reads `DB_USER`/`DB_PASSWORD` from the environment. UI and login API tests require a local-only `src/test/resources/testdata/users.xlsx` workbook with `ValidUser` and `InvalidUser` sheets and `username`/`password` columns; that credential-bearing file is intentionally ignored by Git.

The UI, API, database, performance, load, and combined suites are configured by `testngui.xml`, `testngapi.xml`, `testngdb.xml`, `testngperformance.xml`, `testngload.xml`, and `testngall.xml`, respectively. JSON examples are read from `src/test/resources/testdata/testData.json`. TestNG writes the Extent report, failure screenshots, Allure results, and rolling logs under the ignored `reports/` directory.

The API base URL defaults to the EventHub API in `src/test/resources/config.properties` and can be overridden with `-Dapi.url=http://localhost:3001/api`. API tests that create or modify records are skipped unless `API_ALLOW_MUTATIONS=true` and the configured API host is local; other API tests are read-only apart from login attempts and invalid-input checks. The case inventory is in `docs/API_Test_Cases.xlsx`; actual response fields are intentionally blank until the suite is run.

Performance/load suites are restricted to a local API and require `API_PERF_LOAD_APPROVED=true`; mutating scenarios additionally require `API_ALLOW_MUTATIONS=true`. Login credentials are read from `PERF_API_EMAIL` and `PERF_API_PASSWORD`. Workloads are capped at one user/five requests (normal) and five users/three requests each (bounded peak). See `docs/PERFORMANCE_LOAD_TEST_CASES.md` and `docs/PERFORMANCE_LOAD_ANALYSIS.md`; the run generates a comparative graph and metrics under `reports/`. Booking updates are not supported by the published API contract and are reported as skipped.

## Selenium Grid

Start the local Grid with `docker compose up -d`. Set `SELENIUM_REMOTE_URL` to `http://localhost:4444/wd/hub` to run tests remotely. Set `browser` (or `-Dbrowser=...`) to `chrome`, `firefox`, or `edge`.

## BrowserStack

For cloud execution, set `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` in the environment. Optional `BROWSERSTACK_BROWSER_VERSION` and `BROWSERSTACK_BUILD_NAME` configure the remote build. BrowserStack credentials cannot be combined with `SELENIUM_REMOTE_URL`.

## Allure and OpenTelemetry

TestNG writes Extent reports and Allure results under `reports/` (Allure results are in `reports/allure-results/`). Use the Allure CLI to render the results. OpenTelemetry tracing is disabled unless `OTEL_EXPORTER_OTLP_TRACES_ENDPOINT` is configured to an approved collector; exported spans contain the test name, result, and error type only. For Datadog APM, configure an OTLP-enabled Datadog Agent and point this variable at its trace receiver.

## Optional Datadog metrics

Set `DD_API_KEY` and optionally `DD_SITE` to enable test-result metric publishing. Only test names and pass/fail/skip status are sent; screenshots, page source, and stack traces are not sent.

GitHub Actions and GitLab CI compile the application and test sources with Java 21 without contacting configured test targets. GitLab additionally runs SAST and secret-detection scans. Jenkins defaults to the same safe compile-only check; select a TestNG suite explicitly to run tests.
