@gui @securebank-smoke
Feature: SecureBank authentication

  Scenario: Full-access demo account can open the dashboard
    Given I open the SecureBank sign-in page
    When I sign in with the full-access demo account
    Then the full-access account reaches its dashboard

  Scenario: Locked demo account cannot sign in
    Given I open the SecureBank sign-in page
    When I sign in with the locked demo account
    Then the locked account is denied with a suspension message
