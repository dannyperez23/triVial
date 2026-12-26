# Login Test Cases

- **Feature:** Login
- **Status:** In Progress
- **Endpoint:** `POST /api/auth/login` (Planned)

## Requirements

| ID        | Requirement                                                                                                          |
|-----------|----------------------------------------------------------------------------------------------------------------------|
| REQ-LG-01 | A user can log into an account with a valid username or email and a valid password                                   |
| REQ-LG-02 | Login is case-insensitive for usernames and emails                                                                   |
| REQ-LG-03 | Login with an unknown username or email fails with a generic message that does not reveal whether the account exists |
| REQ-LG-04 | Passwords are verified against the stored BCrypt hash                                                                |

## Test Cases

Inputs are the username or email entered at login, exactly as they appear in the tests. In TC-LG-01, 02, 03, and 05, the
repository returns the user `johndoe` / `johndoe@example.com` / `hashed-password`.

| ID       | Title                               | Req | Level | Input                                 | Expected Result                                                                    | Automated Test                                                                                    |
|----------|-------------------------------------|-----|-------|---------------------------------------|------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|
| TC-LG-01 | Valid login with username           | 01  | Unit  | `johndoe`                             | Returns user details with username `johndoe` and password `hashed-password`        | `CustomUserDetailsServiceTest#loadUserByUsername_returnsUserDetails_whenUsernameExists`           |
| TC-LG-02 | Valid login with email              | 01  | Unit  | `johndoe@example.com`                 | Returns user details with username `johndoe` and password `hashed-password`        | `CustomUserDetailsServiceTest#loadUserByUsername_returnsUserDetails_whenEmailExists`              |
| TC-LG-03 | Valid login with uppercase username | 02  | Unit  | `JOHNDOE`                             | Returns user details for `johndoe`; looked up as `johndoe`                         | `CustomUserDetailsServiceTest#loadUserByUsername_returnsUserDetails_whenUsernameDifferentCase`    |
| TC-LG-04 | Unknown login is rejected           | 03  | Unit  | `unknown`; repository returns no user | Throws `UsernameNotFoundException` with the message "Invalid username or password" | `CustomUserDetailsServiceTest#loadUserByUsername_throwsUsernameNotFoundException_whenUserUnknown` |
| TC-LG-05 | Valid login with uppercase email    | 02  | Unit  | `JOHNDOE@EXAMPLE.COM`                 | Returns user details for `johndoe`; looked up as `johndoe@example.com`             | `CustomUserDetailsServiceTest#loadUserByUsername_returnsUserDetails_whenEmailDifferentCase`       |

## Known Gaps

- **Password verification (REQ-LG-04)** is not yet tested. Test cases will be added with the login endpoint.
