package com.tui.qa.glue;

import com.tui.qa.driver.Drivers;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.openqa.selenium.OutputType;

public final class ScenarioHooks {
    private static final System.Logger LOG = System.getLogger(ScenarioHooks.class.getName());

    @Before
    public void start(Scenario scenario) {
        LOG.log(System.Logger.Level.INFO, "Starting scenario: {0}", scenario.getName());
        Drivers.start();
    }

    @After
    public void finish(Scenario scenario) {
        try {
            if (Drivers.isActive()) {
                if (scenario.isFailed()) {
                    captureScreenshot(scenario, "failure");
                    captureHierarchy(scenario);
                } else if (Boolean.getBoolean("tui.capture.success")) {
                    captureScreenshot(scenario, "success");
                }
            }
        } finally {
            try {
                Drivers.stop();
            } catch (RuntimeException error) {
                if (!scenario.isFailed()) {
                    throw error;
                }
                LOG.log(System.Logger.Level.WARNING, "Session cleanup also failed", error);
            } finally {
                LOG.log(System.Logger.Level.INFO, "Scenario ended: {0} ({1})", scenario.getName(), scenario.getStatus());
            }
        }
    }

    private void captureScreenshot(Scenario scenario, String outcome) {
        try {
            byte[] screenshot = Drivers.current().getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", outcome + " screenshot");
            Path directory = Files.createDirectories(Path.of("target", "screenshots"));
            Path file = directory.resolve(outcome + "-" + UUID.randomUUID() + ".png");
            Files.write(file, screenshot);
            LOG.log(System.Logger.Level.INFO, "Saved {0} screenshot: {1}", outcome, file);
        } catch (IOException | RuntimeException error) {
            LOG.log(System.Logger.Level.WARNING, "Could not save scenario screenshot", error);
        }
    }

    private void captureHierarchy(Scenario scenario) {
        try {
            String xml = Drivers.current().getPageSource();
            scenario.attach(xml, "application/xml", "Failure UI hierarchy");
            Path directory = Files.createDirectories(Path.of("target", "hierarchies"));
            Files.writeString(directory.resolve("failure-" + UUID.randomUUID() + ".xml"), xml);
        } catch (IOException | RuntimeException error) {
            LOG.log(System.Logger.Level.WARNING, "Could not save failure UI hierarchy", error);
        }
    }
}
