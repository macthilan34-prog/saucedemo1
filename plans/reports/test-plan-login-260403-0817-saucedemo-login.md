# Test Plan — SauceDemo Login Page

## 1. Overview

- **Feature**: Login page authentication
- **URL**: `https://www.saucedemo.com/`
- **Test Type**: Functional, Boundary, Negative, UI/Visual
- **Automation Tool**: Playwright (Puppeteer already available via chrome-devtools)

---

## 2. Test Cases

### 2.1 Valid Login

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-01 | Standard user login | Fill `standard_user` + `secret_sauce`, click Login | Redirect to inventory page `/inventory.html` | P0 |
| TC-02 | Visual user login | Fill `visual_user` + `secret_sauce` | Same as TC-01 | P1 |
| TC-03 | Error user login | Fill `error_user` + `secret_sauce` | Redirect to inventory | P1 |
| TC-04 | Performance glitch user login | Fill `performance_glitch_user` + `secret_sauce` | Redirect to inventory (may be slow) | P1 |
| TC-05 | Problem user login | Fill `problem_user` + `secret_sauce` | Redirect to inventory (known bugs present post-login) | P2 |

### 2.2 Invalid Login

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-06 | Wrong password | Fill `standard_user` + `wrongpassword` | Error: `Epic sadface: Username and password do not match` | P0 |
| TC-07 | Non-existent user | Fill `fake_user` + `secret_sauce` | Error: `Epic sadface: Username and password do not match` | P0 |
| TC-08 | Empty username | Leave blank, fill `secret_sauce` | Error: `Epic sadface: Username is required` | P0 |
| TC-09 | Empty password | Fill `standard_user`, leave blank | Error: `Epic sadface: Password is required` | P0 |
| TC-10 | Both fields empty | Click Login without filling | Error: `Epic sadface: Username is required` | P0 |
| TC-11 | Locked out user | Fill `locked_out_user` + `secret_sauce` | Error: `Epic sadface: Sorry, this user has been locked out` | P0 |

### 2.3 UI / Visual

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-12 | Page title | Assert page title | `Swag Labs` | P2 |
| TC-13 | Login button visible | Assert `#login-button` visible | Button present and clickable | P2 |
| TC-14 | Credentials section visible | Assert bottom section | Accepted users + password listed | P2 |
| TC-15 | Form layout centered | Assert form position | Centered white card on mint background | P2 |
| TC-16 | Error message styling | Trigger error (TC-06) | Red error icon + text visible | P2 |
| TC-17 | Error message dismissible | Trigger error, click `×` icon | Error message removed from DOM | P2 |

### 2.4 Session / State

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-18 | Login persists on refresh | Login, `location.reload()`, assert still on inventory | Session cookie preserved | P1 |
| TC-19 | Logout clears session | Login, logout, navigate back to `/` | Redirected to login, cannot access inventory | P1 |

### 2.5 Navigation

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-20 | Direct inventory URL without login | Navigate to `/inventory.html` | Redirects to login page | P2 |
| TC-21 | Back button after login | Login, press browser Back | No navigation / stays on inventory | P2 |

### 2.6 Responsive / Cross-Browser

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-22 | Mobile viewport | `viewport(375, 667)`, login as `standard_user` | Form usable, no horizontal scroll | P2 |
| TC-23 | Tablet viewport | `viewport(768, 1024)` | Form centered properly | P3 |

---

## 3. Test Data

| Username | Password | Expected Outcome |
|---|---|---|
| `standard_user` | `secret_sauce` | ✅ Success |
| `locked_out_user` | `secret_sauce` | ❌ Locked out |
| `problem_user` | `secret_sauce` | ✅ Success (bugs post-login) |
| `performance_glitch_user` | `secret_sauce` | ✅ Success (slow) |
| `error_user` | `secret_sauce` | ✅ Success |
| `visual_user` | `secret_sauce` | ✅ Success |
| `standard_user` | `wrongpassword` | ❌ Wrong credentials |
| `fake_user` | `secret_sauce` | ❌ Wrong credentials |
| *(empty)* | `secret_sauce` | ❌ Username required |
| `standard_user` | *(empty)* | ❌ Password required |

---

## 4. Locators

| Element | Selector |
|---|---|
| Username input | `#user-name` |
| Password input | `#password` |
| Login button | `#login-button` |
| Error container | `.error-message-container` |
| Error text | `.error-message-container .error-message` |
| Login logo | `.login_logo` |
| Credentials section | `.login_credentials` |
| Accepted users list | `.login_credentials .mb_value` |
| Accepted password | `.login-password .mb_value` |

---

### 2.7 Input Boundary & Edge Cases

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-24 | Max-length username | Fill username with 128+ characters | Input truncated OR error: `Username too long` | P2 |
| TC-25 | Max-length password | Fill password with 128+ characters | Input truncated OR error | P2 |
| TC-26 | Leading space in username | Fill ` standard_user` (prefix space) | Treated as invalid OR trimmed to success | P2 |
| TC-27 | Trailing space in username | Fill `standard_user ` (suffix space) | Same as TC-26 | P2 |
| TC-28 | Leading/trailing space in password | Fill ` secret_sauce ` | Same behavior | P2 |
| TC-29 | Case-sensitive username | Fill `STANDARD_USER` | Case-sensitive — expected to fail | P2 |
| TC-30 | Mixed-case username | Fill `Standard_User` | Expected to fail | P2 |
| TC-31 | SQL injection in username | Fill `' OR 1=1--` + `secret_sauce` | Treated as literal string, login fails | P1 |
| TC-32 | XSS payload in username | Fill `<script>alert(1)</script>` + `secret_sauce` | Script NOT executed — safe error display | P1 |
| TC-33 | XSS payload in password | Fill `standard_user` + `<script>alert(1)</script>` | Script NOT executed | P1 |

### 2.8 Interaction / Keyboard

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-34 | Enter key submits form | Fill fields, press Enter on password field | Login submits same as clicking button | P1 |
| TC-35 | Tab navigation order | Press Tab from username | Focus moves to password → Login button → username | P2 |
| TC-36 | Paste into username | Paste `standard_user` into username field | Field accepts pasted text | P2 |
| TC-37 | Paste into password | Paste `secret_sauce` into password field | Field accepts pasted text | P2 |

### 2.9 Form Behavior

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|
| TC-38 | Double-click Login | Click `#login-button` twice rapidly | Only one login request sent | P1 |
| TC-39 | Autocomplete off | Check `autocomplete` attr on `#user-name` and `#password` | Value is `off` | P2 |
| TC-40 | Network failure during login | Block network, attempt login | Friendly error message, retry possible | P2 |

### 2.10 Post-Error State

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-41 | Clear error then retry valid | Trigger TC-06 (wrong password), clear field, re-fill with correct, login | Success — error does not block retry | P0 |
| TC-42 | Error persists after navigation | Trigger TC-11 (locked out), navigate away, return to `/` | Error cleared, fields reset | P1 |

### 2.11 Cache / History

| ID | Test Case | Steps | Expected Result | Priority |
|---|---|---|---|---|
| TC-43 | Forward after logout | Login, logout, press browser Forward | Stays on login page (not inventory) | P2 |
| TC-44 | Page reload on error | Trigger TC-11 (locked out), reload page | Error cleared, fields reset | P2 |

---

## 5. Test Data (Extended)

| Username | Password | Expected Outcome |
|---|---|---|
| `standard_user` | `secret_sauce` | ✅ Success |
| `locked_out_user` | `secret_sauce` | ❌ Locked out |
| `problem_user` | `secret_sauce` | ✅ Success (bugs post-login) |
| `performance_glitch_user` | `secret_sauce` | ✅ Success (slow) |
| `error_user` | `secret_sauce` | ✅ Success |
| `visual_user` | `secret_sauce` | ✅ Success |
| `standard_user` | `wrongpassword` | ❌ Wrong credentials |
| `fake_user` | `secret_sauce` | ❌ Wrong credentials |
| *(empty)* | `secret_sauce` | ❌ Username required |
| `standard_user` | *(empty)* | ❌ Password required |
| ` standard_user` | `secret_sauce` | ❌ Fail OR trimmed to success |
| `standard_user ` | `secret_sauce` | ❌ Fail OR trimmed to success |
| `STANDARD_USER` | `secret_sauce` | ❌ Fail (case-sensitive) |
| `Standard_User` | `secret_sauce` | ❌ Fail (case-sensitive) |
| `' OR 1=1--` | `secret_sauce` | ❌ Fail (literal string) |
| `<script>alert(1)</script>` | `secret_sauce` | ❌ Fail, no script execution |
| `standard_user` | `<script>alert(1)</script>` | ❌ Fail, no script execution |

---

## 6. Locators

| Element | Selector |
|---|---|
| Username input | `#user-name` |
| Password input | `#password` |
| Login button | `#login-button` |
| Error container | `.error-message-container` |
| Error text | `.error-message-container .error-message` |
| Error dismiss button | `.error-button` or `button.error-button` |
| Login logo | `.login_logo` |
| App logo (post-login) | `.app_logo` |
| Credentials section | `.login_credentials` |
| Accepted users list | `.login_credentials .mb_value` |
| Accepted password | `.login-password .mb_value` |
| Username label | `label[for="user-name"]` |
| Password label | `label[for="password"]` |
| Logout button | `#logout_sidebar_link` |

---

## 7. Environment

- **Browser**: Chromium (headless)
- **Base URL**: `https://www.saucedemo.com`
- **Timeout**: 5s per action, 15s for navigation
- **Playwright**: Use `@playwright/test` for test runner with `test.describe` suites matching sections above
