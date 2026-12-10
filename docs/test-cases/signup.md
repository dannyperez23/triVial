# Signup Test Cases

- **Feature:** Signup
- **Status:** Implemented
- **Endpoint:** `POST /api/auth/signup`

## Requirements

| ID | Requirement |
|----|-------------|
| REQ-SU-01 | A user can create an account with a valid username, email, and password; success returns `201` with `id`, `username`, and `email` |
| REQ-SU-02 | Username is required, 3-20 characters, and contains only letters, numbers, and underscores |
| REQ-SU-03 | Email is required, a valid format, and 254 characters or fewer |
| REQ-SU-04 | Password is required, 8-64 characters, and 72 bytes or fewer (BCrypt's limit) |
| REQ-SU-05 | Usernames and emails are stored lowercase. A duplicate (case-insensitive) returns `409` |
| REQ-SU-06 | Passwords are stored only as BCrypt hashes, never in plain text |
| REQ-SU-07 | Invalid requests return `400` in a consistent format: `{status, errors: [{field, message}]}` |
| REQ-SU-08 | Responses never include the password or its hash |
| REQ-SU-09 | Signup is reachable without logging in. Other paths require login |

## Test Cases

Inputs are listed as username / email / password, exactly as they appear in the tests.

| ID | Title | Req | Level | Input | Expected Result | Automated Test |
|----|-------|-----|-------|-------|-----------------|----------------|
| TC-SU-01 | Valid signup is saved correctly | 01, 05, 06 | Integration | `JohnDoe` / `JohnDoe@example.com` / `password123` | `201`; saved as `johndoe` / `johndoe@example.com`; password stored as a BCrypt hash | `SignupIntegrationTest#signup_storesLowercasedUserWithBcryptHash_whenValid` |
| TC-SU-02 | Response excludes password | 01, 08 | API | `johndoe` / `johndoe@example.com` / `password123` | `201` with `id` 1, `username`, `email`; no `password` or `passwordHash` field | `AuthControllerTest#signup_returns201WithUserAndNoPassword_whenValid` |
| TC-SU-03 | Service saves lowercase values and the hash | 05, 06 | Unit | `JOHNDOE` / `JOHNDOE@example.com` / `password123`; encoder returns `hashed-password` | Saved user and response are `johndoe` / `johndoe@example.com`; saved hash is `hashed-password` | `UserServiceTest#signup_savesLowerCaseUserWithHashedPassword_whenValid` |
| TC-SU-04 | Username at length limits | 02 | API | `jon` / `johndoe@example.com` / `password123`<br>`"j".repeat(20)` / `johndoe@example.com` / `password` | `201` | `AuthControllerTest#signup_returns201_whenFieldsAtBoundary` |
| TC-SU-05 | Username outside length limits | 02 | API | `jo` / `johndoe@example.com` / `password123`<br>`"j".repeat(21)` / `johndoe@example.com` / `password123` | `400`; field `username`, "Username must be 3-20 characters" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-06 | Username with invalid characters | 02 | API | `j@hndoe` / `johndoe@example.com` / `password123`<br>`john doe` / `johndoe@example.com` / `password123` | `400`; field `username`, "Username can only contain letters, numbers, and underscores" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-07 | Email at maximum length (254) | 03 | API | `johndoe` / `"j".repeat(64) + "@" + "a".repeat(63) + "." + "b".repeat(63) + "." + "c".repeat(57) + ".com"` / `password` | `201` | `AuthControllerTest#signup_returns201_whenFieldsAtBoundary` |
| TC-SU-08 | Email over maximum length (255) | 03 | API | `johndoe` / `"j".repeat(64) + "@" + "a".repeat(63) + "." + "b".repeat(63) + "." + "c".repeat(58) + ".com"` / `password123` | `400`; field `email`, "Email must be 254 characters or fewer" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-09 | Malformed email | 03 | API | `johndoe` / `johndoeexampl.com` / `password123` | `400`; field `email`, "Email must be a valid address" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-10 | Password at limits | 04 | API | `johndoe` / `johndoe@example.com` / `password`<br>`johndoe` / `johndoe@example.com` / `"p".repeat(64)`<br>`johndoe` / `johndoe@example.com` / `"😀".repeat(18)` (72 bytes) | `201` | `AuthControllerTest#signup_returns201_whenFieldsAtBoundary` |
| TC-SU-11 | Password outside length limits | 04 | API | `johndoe` / `johndoe@example.com` / `psswrd1`<br>`johndoe` / `johndoe@example.com` / `"p".repeat(65)` | `400`; field `password`, "Password must be 8-64 characters" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-12 | Password over 72 bytes | 04 | API | `johndoe` / `johndoe@example.com` / `"😀".repeat(19)` (38 characters, 76 bytes) | `400`; field `password`, "Password is too long" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-13 | 72-byte password with real BCrypt | 04, 06 | Integration | `JohnDoe` / `JohnDoe@example.com` / `"😀".repeat(18)` | `201`; stored hash matches the password | `SignupIntegrationTest#signup_returns201_whenPasswordIs72Bytes` |
| TC-SU-14 | Blank fields | 07 | API | `""` / `johndoe@example.com` / `password123`<br>`johndoe` / `""` / `password123`<br>`johndoe` / `johndoe@example.com` / `""` | `400`; "Username is required", "Email is required", "Password is required" | `AuthControllerTest#signup_returns400_whenFieldBreaksRule` |
| TC-SU-15 | Several invalid fields | 07 | API | `jo` / `johndoe.com` / `psswrd` | `400`; errors list `username`, `email`, and `password` | `AuthControllerTest#signup_returns400_whenMultipleFieldsBreakRules` |
| TC-SU-16 | Duplicate username | 05 | Unit | `johndoe` / `johndoe@example.com` / `password123`; `existsByUsername("johndoe")` returns true | Exception with field `username`; `save()` never called | `UserServiceTest#signup_throwsDuplicateFieldException_whenUsernameTaken` |
| TC-SU-17 | Duplicate username, different case | 05 | Unit | `JOHNDOE` / `johndoe@example.com` / `password123`; `existsByUsername("johndoe")` returns true | Exception with field `username`; checked as `johndoe` | `UserServiceTest#signup_throwsDuplicateFieldException_whenUsernameTakenDifferentCase` |
| TC-SU-18 | Duplicate username, different case, end to end | 05 | Integration | First: `johndoe` / `JohnDoe@example.com`<br>Second: `JOHNDOE` / `JaneDoe@example.com` | `409`; field `username`; still one user in the database | `SignupIntegrationTest#signup_returns409_whenUsernameIsTaken` |
| TC-SU-19 | Duplicate email | 05 | Unit | `johndoe` / `johndoe@example.com` / `password123`; `existsByEmail("johndoe@example.com")` returns true | Exception with field `email`; `save()` never called | `UserServiceTest#signup_throwsDuplicateFieldException_whenEmailTaken` |
| TC-SU-20 | Duplicate email, different case | 05 | Unit | `johndoe` / `JOHNDOE@example.com` / `password123`; `existsByEmail("johndoe@example.com")` returns true | Exception with field `email`; checked as `johndoe@example.com` | `UserServiceTest#signup_throwsDuplicateFieldException_whenEmailTakenDifferentCase` |
| TC-SU-21 | Duplicate email, different case, end to end | 05 | Integration | First: `johndoe` / `JohnDoe@example.com`<br>Second: `janedoe` / `johndoe@example.com` | `409`; field `email`; still one user in the database | `SignupIntegrationTest#signup_returns409_whenEmailIsTaken` |
| TC-SU-22 | Duplicate error format | 05, 07 | API | Service throws `DuplicateFieldException("username", "Username is already taken")` | `409`; body `{status: 409, errors: [{field: "username", message: "Username is already taken"}]}` | `AuthControllerTest#signup_returns409WithDuplicateFieldError_whenServiceReportsDuplicate` |
| TC-SU-23 | Non-public path is blocked | 09 | Integration | `GET /api/auth/elsewhere`, not logged in | `403` | `SignupIntegrationTest#request_returns403_whenPathIsNotPublicAndNotLoggedIn` |

## Known Gaps

- **Malformed JSON** returns Spring's default `400`, not triVial's error format. Not yet tested.
- **Race-condition duplicates:** two simultaneous signups can both pass the duplicate checks; the database rejects the second, and the handler returns `409`. That handler has no dedicated test.
- **`Locale.ROOT` lowercasing** is untested (hard to reproduce).
