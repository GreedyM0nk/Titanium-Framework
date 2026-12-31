@framework-smoke
Feature: Framework smoke checks

  Scenario: Configuration loads without starting a browser
    Given the framework can load browser configuration
    Then a browser is not started until a GUI scenario requests one
