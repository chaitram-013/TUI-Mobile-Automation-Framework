package com.tui.qa.runner;

import com.tui.qa.config.RunConfig;
import com.tui.qa.driver.DeviceGuard;
import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import io.cucumber.testng.FeatureWrapper;
import io.cucumber.testng.PickleWrapper;
import org.testng.annotations.Test;

@CucumberOptions(
        features = "classpath:features",
        glue = "com.tui.qa.glue",
        plugin = {"pretty", "html:target/cucumber/index.html", "json:target/cucumber/results.json"},
        monochrome = true
)
public final class AssessmentTest extends AbstractTestNGCucumberTests {
    @Override
    @Test(groups = "cucumber", description = "Runs a TUI assessment scenario",
            dataProvider = "scenarios", retryAnalyzer = StartupRetry.class)
    public void runScenario(PickleWrapper pickle, FeatureWrapper feature) {
        if (!Boolean.getBoolean("cucumber.execution.dry-run")) {
            DeviceGuard.checkServer(RunConfig.CURRENT);
        }
        super.runScenario(pickle, feature);
    }
}
