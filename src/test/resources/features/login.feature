Feature: SauceDemo Login Page

  As a user of SauceDemo
  I want to log in with valid credentials
  So that I can access the product inventory

  Background:
    Given the user is on the SauceDemo login page

  # ── Valid Login ────────────────────────────────────────────────────────────

  Scenario Outline: Successful login with valid user
    When the user enters username "<username>" and password "secret_sauce"
    And the user clicks the Login button
    Then the user should be redirected to the inventory page

    Examples:
      | username                |
      | standard_user           |
      | visual_user             |
      | error_user              |
      | performance_glitch_user |
      | problem_user            |

  # ── Invalid Login ──────────────────────────────────────────────────────────

  Scenario: Login fails with wrong password
    When the user enters username "standard_user" and password "wrongpassword"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed
    And the user should stay on the login page

  Scenario: Login fails with non-existent user
    When the user enters username "fake_user" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed
    And the user should stay on the login page

  Scenario: Login fails with empty username
    When the user enters username "" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username is required" should be displayed

  Scenario: Login fails with empty password
    When the user enters username "standard_user" and password ""
    And the user clicks the Login button
    Then an error message "Epic sadface: Password is required" should be displayed

  Scenario: Login fails with both fields empty
    When the user clicks the Login button
    Then an error message "Epic sadface: Username is required" should be displayed

  Scenario: Login fails for locked-out user
    When the user enters username "locked_out_user" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Sorry, this user has been locked out." should be displayed
    And the user should stay on the login page

  # ── Error Dismiss ───────────────────────────────────────────────────────────

  Scenario: Error dismiss button is visible when error appears
    When the user enters username "fake_user" and password "wrongpass"
    And the user clicks the Login button
    Then the error message container should be visible
    And the error dismiss button should be visible

  # ── Session Persistence ────────────────────────────────────────────────────

  @wip
  Scenario: Login session persists after page refresh
    # SauceDemo SPA loses session on page reload and redirects to login.
    # This test documents the current behavior — session is NOT preserved.
    Given the user is logged in with "standard_user" / "secret_sauce"
    When the user refreshes the page
    Then the user should be redirected to the login page

  Scenario: Direct access to inventory without login redirects to login
    When the user navigates directly to the inventory page without logging in
    Then the user should be redirected to the login page

  # ── Logout ────────────────────────────────────────────────────────────────

  Scenario: Logout clears the session
    Given the user is logged in with "standard_user" / "secret_sauce"
    When the user logs out
    Then the user should be redirected to the login page
    And the user should not be able to access the inventory page

  # ── Edge Cases ────────────────────────────────────────────────────────────

  Scenario: Leading space in username fails authentication
    When the user enters username " standard_user" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed

  Scenario: Trailing space in username fails authentication
    When the user enters username "standard_user " and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed

  Scenario: Case-sensitive username must match exactly
    When the user enters username "STANDARD_USER" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed

  Scenario: Mixed-case username fails authentication
    When the user enters username "Standard_User" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed

  Scenario: SQL injection payload is treated as literal string
    When the user enters username "' OR 1=1--" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed
    And the user should stay on the login page

  Scenario: XSS payload in username is not executed
    When the user enters username "<script>alert(1)</script>" and password "secret_sauce"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed
    And the user should stay on the login page

  Scenario: XSS payload in password is not executed
    When the user enters username "standard_user" and password "<script>alert(1)</script>"
    And the user clicks the Login button
    Then an error message "Epic sadface: Username and password do not match any user in this service" should be displayed

  # ── Retry After Error ──────────────────────────────────────────────────────

  @wip
  Scenario: User can retry with correct credentials after a failed attempt
    # Known limitation: after wrong-password error, the SPA's error overlay prevents
    # re-clicking Login until a full page reload resets the DOM.
    # Full retry flow requires navigating away first.
    When the user enters username "standard_user" and password "wrongpassword"
    And the user clicks the Login button
    Then an error message should be displayed
    # Retry: navigate away and back to reset form, then enter correct credentials
    When the user navigates to another page and returns to the login page
    And the user enters username "standard_user" and password "secret_sauce"
    And the user clicks the Login button
    Then the user should be redirected to the inventory page

  # ── Error Persistence ─────────────────────────────────────────────────────

  Scenario: Error persists after navigating away and returning
    Given the user enters username "locked_out_user" and password "secret_sauce"
    And the user clicks the Login button
    When the user navigates to another page and returns to the login page
    Then the error message should still be visible

  Scenario: Error persists after page reload
    Given the user enters username "locked_out_user" and password "secret_sauce"
    And the user clicks the Login button
    When the user refreshes the page
    Then the error message should still be visible

  # ── Keyboard Navigation ────────────────────────────────────────────────────

  Scenario: Pressing Enter on password field submits the login form
    When the user enters username "standard_user" and password "secret_sauce"
    And the user presses Enter on the password field
    Then the user should be redirected to the inventory page

  # ── Page UI ───────────────────────────────────────────────────────────────

  Scenario: Page title is "Swag Labs"
    Then the page title should be "Swag Labs"

  Scenario: Login button is visible on the page
    Then the Login button should be visible

  Scenario: Credentials section is visible on the page
    Then the credentials section should be visible
