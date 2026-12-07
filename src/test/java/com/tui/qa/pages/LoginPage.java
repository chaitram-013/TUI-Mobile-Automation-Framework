package com.tui.qa.pages;

public final class LoginPage extends MobilePage {
    public void awaitOpen() {
        visible(resource("login_form_screen_root"));
    }

    public void enterUsername(String value) {
        enter(resource("username_input_field"), value);
    }

    public void enterPassword(String value) {
        enter(resource("password_input_field"), value);
    }

    public void togglePassword() {
        click(resource("password_input_field_visibility_button"));
    }

    public void openDatePicker() {
        click(resource("date_of_birth_field_calendar_icon"));
    }

    public void submit() {
        click(resource("login_form_submit_button"));
    }

    public String usernameError() {
        return text(resource("username_input_field_error"));
    }

    public String passwordError() {
        return text(resource("password_input_field_error"));
    }

    public String birthDateError() {
        return text(resource("date_of_birth_field_error"));
    }

    public String username() {
        return text(resource("username_input_field"));
    }

    public String passwordText() {
        return text(resource("password_input_field"));
    }

    public boolean isPasswordMasked() {
        return Boolean.parseBoolean(visible(resource("password_input_field")).getAttribute("password"));
    }

    public String birthDate() {
        return text(resource("date_of_birth_field"));
    }
}
