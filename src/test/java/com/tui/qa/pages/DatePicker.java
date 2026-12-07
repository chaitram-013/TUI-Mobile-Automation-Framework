package com.tui.qa.pages;

import org.openqa.selenium.By;

public final class DatePicker extends MobilePage {
    private static final By DIALOG = resource("date_of_birth_dialog");

    public void enterDate(String digits) {
        click(accessibility("Switch to text input mode"));
        enter(By.xpath("//*[@resource-id='date_of_birth_dialog']//android.widget.EditText"), digits);
    }

    public void cancel() {
        click(resource("date_of_birth_dialog_cancel_button"));
        gone(DIALOG);
    }

    public void confirm() {
        click(resource("date_of_birth_dialog_confirm_button"));
        gone(DIALOG);
    }
}
