Feature: TUI login and offer browsing

  @login @validation
  Scenario: Empty submission shows all required-field errors
    Given the login form is open
    When I submit the login form
    Then all three fields show the required error

  @login @password
  Scenario: Password visibility toggles without changing the value
    Given the login form is open
    When I enter the synthetic password
    Then the password is masked
    When I toggle password visibility
    Then the synthetic password is displayed
    When I toggle password visibility
    Then the password is masked

  @login @datePicker
  Scenario: Cancel discards a date and Confirm saves it
    Given the login form is open
    When I enter the leap-day date in the date picker
    And I cancel the date picker
    Then the date picker closes and the birth date stays empty
    When I enter the leap-day date in the date picker
    And I confirm the date picker
    Then the date picker closes and the birth date is saved

  @login @smoke
  Scenario: Completed form opens results and Back restores entered values
    Given the login form is open
    When I complete and submit the login form
    Then All shows the first expected offer and price
    When I go back from the results
    Then the login form retains the submitted values

  @results @filter
  Scenario: Results tabs change the displayed offers
    Given I have submitted the completed login form
    When I select Hotels
    Then Hotels shows the first expected offer
    When I select Holidays
    Then Holidays shows the first expected offer and price
    When I scroll down in the results
    Then the second Holiday offer is displayed
    When I select All
    Then All shows the first expected offer and price
