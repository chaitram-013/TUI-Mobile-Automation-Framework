package com.tui.qa.pages;

import com.tui.qa.config.RunConfig;
import com.tui.qa.driver.Drivers;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.util.Objects;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.FluentWait;

abstract class MobilePage {
    protected static By resource(String id) {
        return AppiumBy.id(id);
    }

    protected static By accessibility(String label) {
        return AppiumBy.accessibilityId(label);
    }

    protected WebElement visible(By locator) {
        return waitFor("visible element " + locator).until(driver -> {
            var element = driver.findElement(locator);
            return element.isDisplayed() ? element : null;
        });
    }

    protected void click(By locator) {
        var control = waitFor("enabled and visible control " + locator).until(driver -> {
            var element = driver.findElement(locator);
            return element.isDisplayed() && element.isEnabled() ? element : null;
        });
        control.click();
    }

    protected void enter(By locator, String value) {
        visible(locator).sendKeys(value);
    }

    protected void gone(By locator) {
        waitFor("element to disappear " + locator).until(driver ->
                driver.findElements(locator).stream().noneMatch(WebElement::isDisplayed));
    }

    protected String text(By locator) {
        return visible(locator).getText();
    }

    protected void awaitText(By locator, String expected) {
        waitFor("text '" + expected + "' in " + locator).until(driver -> {
            var element = driver.findElement(locator);
            return element.isDisplayed() && Objects.equals(expected, element.getText());
        });
    }

    private FluentWait<AndroidDriver> waitFor(String description) {
        return new FluentWait<>(Drivers.current())
                .withTimeout(RunConfig.CURRENT.waitTimeout())
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .withMessage(description);
    }
}
