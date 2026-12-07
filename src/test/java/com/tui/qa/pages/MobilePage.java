package com.tui.qa.pages;

import com.tui.qa.config.RunConfig;
import com.tui.qa.driver.Drivers;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.WebElement;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.FluentWait;

abstract class MobilePage {
    protected static By resource(String id) {
        return AppiumBy.id(id);
    }

    protected static By accessibility(String label) {
        return AppiumBy.accessibilityId(label);
    }

    protected WebElement visible(By by) {
        return waitFor("visible element " + by).until(driver -> {
            var element = driver.findElement(by);
            return element.isDisplayed() ? element : null;
        });
    }

    protected void click(By by) {
        var control = waitFor("enabled and visible control " + by).until(driver -> {
            var element = driver.findElement(by);
            return element.isDisplayed() && element.isEnabled() ? element : null;
        });
        control.click();
    }

    protected void enter(By by, String value) {
        visible(by).sendKeys(value);
    }

    protected void gone(By by) {
        waitFor("element to disappear " + by).until(driver ->
                driver.findElements(by).stream().noneMatch(WebElement::isDisplayed));
    }

    protected String text(By by) {
        return visible(by).getText();
    }

    protected void awaitText(By by, String expected) {
        waitFor("text '" + expected + "' in " + by).until(driver -> {
            var element = driver.findElement(by);
            return element.isDisplayed() && Objects.equals(expected, element.getText());
        });
    }

    private FluentWait<io.appium.java_client.android.AndroidDriver> waitFor(String description) {
        return new FluentWait<>(Drivers.current())
                .withTimeout(RunConfig.CURRENT.waitTimeout())
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .withMessage(description);
    }
}
