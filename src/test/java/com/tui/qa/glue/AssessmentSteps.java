package com.tui.qa.glue;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import com.tui.qa.config.AssessmentData;
import com.tui.qa.pages.DatePicker;
import com.tui.qa.pages.LoginPage;
import com.tui.qa.pages.ResultsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public final class AssessmentSteps {
    private final AssessmentData data = AssessmentData.FIXTURE;
    private final LoginPage login = new LoginPage();
    private final DatePicker datePicker = new DatePicker();
    private final ResultsPage results = new ResultsPage();

    @Given("the login form is open")
    public void openLogin() {
        login.awaitOpen();
    }

    @When("I submit the login form")
    public void submit() {
        login.submit();
    }

    @Then("all three fields show the required error")
    public void requiredErrors() {
        login.awaitOpen();
        assertEquals(login.usernameError(), data.requiredError(), "Username error");
        assertEquals(login.passwordError(), data.requiredError(), "Password error");
        assertEquals(login.birthDateError(), data.requiredError(), "Date of birth error");
    }

    @When("I enter the synthetic password")
    public void enterPassword() {
        login.enterPassword(data.password());
    }

    @When("I toggle password visibility")
    public void togglePassword() {
        login.togglePassword();
    }

    @Then("the password is masked")
    public void passwordMasked() {
        assertTrue(login.isPasswordMasked(), "Password field should use secure masking");
        String masked = login.passwordText();
        assertFalse(masked.isEmpty() || masked.equals(data.password()),
                "The populated masked field must obscure the entered value");
    }

    @Then("the synthetic password is displayed")
    public void passwordDisplayed() {
        assertFalse(login.isPasswordMasked(), "Password field should be visible after toggling");
        assertTrue(login.passwordText().equals(data.password()), "Toggling should preserve the entered password");
    }

    @When("I enter the leap-day date in the date picker")
    public void enterDate() {
        login.openDatePicker();
        datePicker.enterDate(data.birthDateDigits());
    }

    @When("I cancel the date picker")
    public void cancelDate() {
        datePicker.cancel();
    }

    @When("I confirm the date picker")
    public void confirmDate() {
        datePicker.confirm();
    }

    @Then("the date picker closes and the birth date stays empty")
    public void birthDateEmpty() {
        assertEquals(login.birthDate(), "", "Cancel must leave the birth date empty");
    }

    @Then("the date picker closes and the birth date is saved")
    public void birthDateSaved() {
        assertEquals(login.birthDate(), data.birthDateDisplay(), "Confirm must save the selected leap-day date");
    }

    @Given("I have submitted the completed login form")
    @When("I complete and submit the login form")
    public void completeAndSubmit() {
        login.awaitOpen();
        login.enterUsername(data.username());
        enterPassword();
        enterDate();
        confirmDate();
        submit();
        results.awaitOpen();
    }

    @Then("All shows the first expected offer and price")
    public void allOffer() {
        assertOffer(0, data.allFirstName(), "All");
        assertEquals(results.firstPrice(data.allFirstPrice()), data.allFirstPrice(), "All first offer price");
    }

    @When("I go back from the results")
    public void goBack() {
        results.goBack();
    }

    @Then("the login form retains the submitted values")
    public void retainedValues() {
        login.awaitOpen();
        assertEquals(login.username(), data.username(), "Username should persist on Back");
        birthDateSaved();
        passwordMasked();
        togglePassword();
        passwordDisplayed();
        togglePassword();
        passwordMasked();
    }

    @When("I select {word}")
    public void selectCategory(String category) {
        results.select(category);
    }

    @Then("Hotels shows the first expected offer")
    public void hotelsOffer() {
        assertOffer(0, data.hotelsFirstName(), "Hotels");
    }

    @Then("Holidays shows the first expected offer and price")
    public void holidaysOffer() {
        assertOffer(0, data.holidaysFirstName(), "Holidays");
        assertEquals(results.firstPrice(data.holidaysFirstPrice()), data.holidaysFirstPrice(),
                "Holidays first offer price");
    }

    @When("I scroll down in the results")
    public void scrollDown() {
        results.scrollDown();
    }

    @Then("the second Holiday offer is displayed")
    public void secondHolidayOffer() {
        assertOffer(1, data.holidaysSecondName(), "Holidays");
    }

    private void assertOffer(int position, String expected, String category) {
        assertEquals(results.offerName(position, expected), expected,
                category + " offer name at position " + (position + 1));
    }
}
