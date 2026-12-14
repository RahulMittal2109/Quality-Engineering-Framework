# Quality Engineering Framework

EventHub automation framework using Java, Selenium, TestNG, Maven, and the Page Object Model.

## Run tests

Run the test suite with:

```shell
mvn test
```

The valid-login UI tests require `USERNAME` and `PASSWORD` environment variables. Jenkins should provide them through the `eventhub-test-credentials` credential.

GitLab CI is configured to run SAST and secret-detection scans.
