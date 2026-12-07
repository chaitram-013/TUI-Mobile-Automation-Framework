package com.tui.qa.driver;

import com.tui.qa.config.RunConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;

public final class Drivers {
    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private Drivers() { }

    public static void start() {
        if (isActive()) {
            throw new IllegalStateException("This thread already owns an Appium session");
        }
        var config = RunConfig.CURRENT;
        DeviceGuard.resetAssessmentApp(config);
        var options = new UiAutomator2Options()
                .setUdid(config.serial())
                .setSystemPort(config.systemPort())
                .setAppPackage(config.appPackage())
                .setAppActivity(config.activity())
                .setNoReset(true);
        options.setCapability("appium:suppressKillServer", true);
        options.setCapability("appium:settings[disableIdLocatorAutocompletion]", true);
        try {
            DRIVER.set(new AndroidDriver(config.server().toURL(), options));
        } catch (MalformedURLException error) {
            throw new IllegalArgumentException("Invalid Appium URL", error);
        }
    }

    public static boolean isActive() {
        return DRIVER.get() != null;
    }

    public static AndroidDriver current() {
        var driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No Appium session on the current thread");
        }
        return driver;
    }

    public static void stop() {
        try {
            if (isActive()) {
                current().quit();
            }
        } finally {
            DRIVER.remove();
        }
    }
}
