# Health Check Test Cases

- **Feature:** Health Check
- **Status:** Implemented
- **Endpoint:** `GET /actuator/health`

## Requirements

| ID | Requirement |
| -- | ----------- |
| REQ-HC-01 | Health check returns `200` with `"status": "UP"` when the app and database are running |
| REQ-HC-02 | Health check is reachable without logging in |
| REQ-HC-03 | Other Actuator endpoints require login |
| REQ-HC-04 | Health check returns `503` with `"status": "DOWN"` when the database is unreachable |

## Test Cases

| ID | Title | Req | Level | Input | Expected Result | Automated Test |
| -- | ----- | --- | ----- | ----- | --------------- | -------------- |
| TC-HC-01 | Health check reports UP | 01, 02 | Integration | `GET /actuator/health`, not logged in | `200`; body `"status": "UP"`| `HealthCheckIntegrationTest#healthCheck_returns200AndStatusUp_whenNotLoggedIn` |
| TC-HC-02 | Actuator Env request denies access | 03 | Integration | `GET /actuator/env`, not logged in | `403` | `HealthCheckIntegrationTest#actuatorEnv_returns403_whenNotLoggedIn`|
| TC-HC-03 | Health check reports DOWN | 04 | Integration | `GET /actuator/health`, database is shut down | `503`; body `"status": "DOWN"` | `HealthCheckDownIntegrationTest#healthCheck_returns503AndStatusDown_whenDbUnreachable` |
