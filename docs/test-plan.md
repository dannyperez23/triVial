# triVial Master Test Plan

## 1. Overview

triVial is a web-based trivia game where users can sign up, log in, answer trivia questions, and keep streaks. triVial
is built using Java + Spring Boot + PostgreSQL.

This master test plan defines the testing strategy, scope, environment, and criteria used to verify that the
application meets its functional requirements.

This master test plan is a living document that is maintained and expanded as development progresses.

## 2. Scope

### In Scope

- Backend: Spring Boot services and controllers
- Data interactions through Spring Data JPA against PostgreSQL
- REST API endpoints: request validation, status codes, and error responses
- Application health check: Spring Boot Actuator
- Authentication: signup & password hashing
- Authentication: login, logout, sessions, and protected routes (Planned)
- Gameplay: question retrieval, answer submission, and scoring (Planned)
- Statistics and streaks (Planned)
- Frontend behavior and end-to-end user journeys (Planned)

### Out of Scope

- The third-party trivia API itself (API not yet selected): only triVial's integration with the API will be tested
- Load and performance testing

## 3. Testing Strategy

| Level       | Tools                             | What it checks                                  | Runs against                                        |
|-------------|-----------------------------------|-------------------------------------------------|-----------------------------------------------------|
| Unit        | JUnit 6, Mockito                  | Service logic in isolation                      | Everything mocked. No Spring context.               |
| API         | MockMvc                           | Endpoint validation, status codes, error format | Web layer only. Services mocked.                    |
| Integration | `@SpringBootTest`, Testcontainers | The full app working together                   | PostgreSQL in Docker. Trivia API stubbed (Planned). |
| End-to-end  | Selenium WebDriver                | Complete user journey in a browser (planned)    | Running app & browser. Environment TBD.             |

### Test Execution

- Locally: `./mvnw test`
- CI: GitHub Actions runs the full suite on every push and pull request to `main`
- A Pull Request with failing tests is not merged

## 4. Test Environment

| Component           | Details                                |
|---------------------|----------------------------------------|
| Language            | Java 27                                |
| Framework           | Spring Boot 4.1.2                      |
| Build Tool          | Maven 3.9.16                           |
| Database            | PostgreSQL 18.7                        |
| Integration Testing | Testcontainers (PostgreSQL 18), Docker |
| Testing Frameworks  | JUnit 6, Mockito, MockMvc              |
| CI/CD               | GitHub Actions                         |
| E2E                 | Selenium WebDriver (Planned)           |

## 5. Roles and Responsibilities

Development of triVial, its features, and testing are all performed by Daniel Perez, unless stated otherwise.

## 6. Features

### Operations

| Feature      | Status      | Test Cases                                      |
|--------------|-------------|-------------------------------------------------|
| Health Check | Implemented | [health-check.md](./test-cases/health-check.md) |

### Authentication

| Feature          | Status      | Test Cases                          |
|------------------|-------------|-------------------------------------|
| Signup           | Implemented | [signup.md](./test-cases/signup.md) |
| Login & Logout   | In Progress | [login.md](./test-cases/login.md)   |
| Protected Routes | Planned     | --                                  |

### Gameplay (Planned)

### Streaks & Statistics (Planned)

### Frontend (Planned)

## 7. Test Data

- Unit and API tests use hardcoded values and mocked dependencies. No database or network access.
- Integration tests run against a fresh PostgreSQL container. All application tables are reset before each test so tests
  can't affect one another.
- Test data covers valid inputs, invalid and malformed inputs, boundary values (minimum, maximum, and one past each),
  case variations, and multibyte characters such as emoji.
- No real user data is ever used.

## 8. Defect Management

### When a test fails or a bug is found:

1. Reproduce it locally to confirm it isn't an environment issue
2. Classify the cause: a code defect, test defect, or environmental issue
3. Fix it on a branch, along with a test that will catch it
4. Re-run the full test suite to ensure nothing else broke

### Severity levels

- **Critical**: Blocks testing or breaks core functionality
- **High**: A feature is broken with no workaround
- **Medium**: A feature works incorrectly, but a workaround exists
- **Low**: Cosmetic or minor issues

## 9. Entry and Exit Criteria

### Entry Criteria

- The application runs and passes its health check
- Docker is running
- All test files are discoverable by JUnit
- No open critical bugs that would block testing

### Exit Criteria

- All test cases for features marked "Implemented" in Section 6 have been executed and pass
- No open critical or high severity bugs

## 10. Risks & Assumptions

### Risks

- Code and tests are written by the same developer, therefore tests may share the same blind spots as code.
- Integration tests rely on Docker being available.
- Spring Security misconfigurations can make insecure authentication look secure.
- Test coverage does not guarantee the absence of bugs as it only verifies the scenarios that are explicitly tested.

### Assumptions

- Local and CI environments use the same Java and dependency versions.
- Requirements are stable. Changes to feature requirements may necessitate updates to existing test cases.

## 11. Test Deliverables

- This test plan (`docs/test-plan.md`)
- Test cases (`docs/test-cases/`)
- The automated test suite (`src/test/java/`)
- The CI pipeline (`.github/workflows/ci.yml`)

## 12. Change History

| Version | Date       | Changes                                                           |
|---------|------------|-------------------------------------------------------------------|
| 1.0     | 2026-12-10 | Initial Version: strategy, scope, environment, and criteria       |
| 1.1     | 2026-12-15 | Add Health Check: scope, features, entry criteria, and test cases |
| 1.2     | 2026-12-17 | Add Health Check Down test case                                   |
| 1.3     | 2026-12-25 | Add Login test cases                                              |


