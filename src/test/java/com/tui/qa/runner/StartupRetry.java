package com.tui.qa.runner;

import com.tui.qa.driver.DeviceGuard.ServerUnavailable;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public final class StartupRetry implements IRetryAnalyzer {
    private static final System.Logger LOG = System.getLogger(StartupRetry.class.getName());
    private final Set<String> retriedScenarios = ConcurrentHashMap.newKeySet();

    @Override
    public boolean retry(ITestResult result) {
        if (!(result.getThrowable() instanceof ServerUnavailable)) {
            return false;
        }
        String scenario = result.getParameters()[0].toString();
        if (retriedScenarios.add(scenario)) {
            LOG.log(System.Logger.Level.WARNING, "Retrying Appium readiness once before scenario: {0}", scenario);
            return true;
        }
        LOG.log(System.Logger.Level.ERROR, "Appium readiness failed after retry: {0}", scenario);
        return false;
    }
}
