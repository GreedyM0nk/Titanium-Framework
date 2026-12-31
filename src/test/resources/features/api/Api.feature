#Sample test scenario which gives an example of API or Service level testing

@api @requires-aut
Feature: Configured API smoke tests

  Scenario: Sample example to query Restful service and get colour details from API
    When I perform GET request for "/en/api/products/colors" endpoint
    Then I get a 200 http status code
    And the colour collections contains colour name
