# Salmon Test Automation Framework

Salmon is a Java-based template for Cucumber BDD automation with Selenium WebDriver, REST Assured, and TestNG. The default build runs deterministic framework tests; application-under-test (AUT) examples are opt-in and require explicit target configuration.

## Requirements

- JDK 25 or newer (CI validates JDK 25)
- Git
- Maven Wrapper (`mvnw` / `mvnw.cmd`)
- A supported browser (Chrome, Firefox, or Edge) for GUI scenarios

Selenium Manager resolves the browser driver. No checked-in browser-driver binaries or machine-specific driver paths are required.

## Build and tests

```sh
bash ./mvnw clean verify
```

On Windows, run `mvnw.cmd clean verify`.

Run the Cucumber integration smoke scenario, which does not launch a browser or contact a third-party application:

```sh
bash ./mvnw -Dtest=CucumberSuite -Dcucumber.filter.tags=@framework-smoke test
```

On Windows, run `mvnw.cmd -Dtest=CucumberSuite "-Dcucumber.filter.tags=@framework-smoke" test`.

The legacy AUT examples are tagged `@requires-aut` and do not run in the default build. Run them only when their target application and API are available:

```sh
bash ./mvnw -Dtest=CucumberSuite "-Dcucumber.filter.tags=@gui or @api" -Dsite.url=https://your-app.example -Dapi.url=https://your-api.example -Dbrowser=chrome test
```

Configuration can also be supplied through `SALMON_SITE_URL`, `SALMON_API_URL`, and `SALMON_BROWSER`. System properties take precedence over environment variables, which take precedence over `src/main/resources/environment.properties`. Never commit credentials or secrets to that file.

Supported browser values are `chrome`, `firefox`, and `edge`. WebDriver sessions are started only for `@gui` scenarios and are isolated by scenario thread. Failures are not ignored by Maven.

## Reports and CI

- Surefire XML/text reports: `target/surefire-reports`
- Cucumber HTML/JSON: `target/cucumber-report`
- Allure results: `target/allure-results`
- GitHub Actions stores raw reports as workflow artifacts for 14 days.
- Successful pushes to `main` publish a sanitized Allure report to GitHub Pages. Pages is public: the workflow removes attachment files and redacts common secret, URL, and personal-data fields before publishing. Do not put sensitive test data in scenario names or step text.

The Cucumber runner is [CucumberSuite.java](src/test/java/com/salmon/test/CucumberSuite.java). Its sample AUT features are under [src/test/resources/features](src/test/resources/features); replace their target-specific steps and assertions for the application being tested.

### SecureBank smoke pipeline

The manually dispatched **Smoke** workflow runs the two `@securebank-smoke` browser scenarios against the QA Playground SecureBank demo: full-access sign-in and locked-account rejection. Choose Chrome, Firefox, or Edge when starting the workflow. It runs headlessly, retains raw workflow artifacts privately, and publishes only sanitized, attachment-free Allure output to GitHub Pages when dispatched from `master`. The Actions run summary shows configuration, status, scenario totals, feature/module breakdown, and pass percentage, including on failed runs.

Optional Actions repository variables can override the default public demo configuration:

- `SALMON_SITE_URL` (defaults to `https://qaplayground.com`)
- `SALMON_BANK_USERNAME` (defaults to the public `standard_user` account)
- `SALMON_BANK_PASSWORD` (defaults to the public demo password)
- `SALMON_BANK_LOCKED_USERNAME` (defaults to the public `locked_user` account)

These are public demo credentials, so repository variables are sufficient; secrets are not required. In repository **Settings > Pages**, set the source to **GitHub Actions**. The workflow must be merged to the default `master` branch before it can be manually dispatched from **Actions > Smoke**; runs dispatched from another branch run tests but do not publish a public report.

For local runs, supply the same values through environment variables (the framework also accepts its usual `-Dsite.url=...` system-property overrides) and run:

```sh
bash ./mvnw --batch-mode -Dtest=CucumberSuite -Dcucumber.filter.tags=@securebank-smoke test
```

On Windows, use `mvnw.cmd` and quote the Cucumber tag argument if PowerShell interprets `@`:

```powershell
.\mvnw.cmd --batch-mode -Dtest=CucumberSuite "-Dcucumber.filter.tags=@securebank-smoke" test
```

## Stack

- Java 25 bytecode baseline and runtime
- Maven, Cucumber-JVM, TestNG, PicoContainer
- Selenium WebDriver and Selenium Manager
- REST Assured
- Allure Java adapter and Allure Report 3
- GitHub Actions, GitHub Pages, and Qodana
