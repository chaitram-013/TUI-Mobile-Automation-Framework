package com.tui.qa.config;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Properties;

public record RunConfig(URI server, String serial, String avd, int systemPort, String appPackage,
                        String activity, Duration waitTimeout) {
    public static final RunConfig CURRENT = load();

    private static RunConfig load() {
        var defaults = new Properties();
        try (var input = RunConfig.class.getResourceAsStream("/tui.properties")) {
            defaults.load(input);
        } catch (IOException error) {
            throw new IllegalStateException("Cannot read tui.properties", error);
        }
        var config = new RunConfig(
                URI.create(setting(defaults, "appium.url")), setting(defaults, "android.serial"),
                setting(defaults, "android.avd"), Integer.parseInt(setting(defaults, "android.systemPort")),
                setting(defaults, "app.package"), setting(defaults, "app.activity"),
                Duration.ofSeconds(Integer.parseInt(setting(defaults, "wait.seconds"))));
        config.validate();
        return config;
    }

    private static String setting(Properties defaults, String key) {
        return System.getProperty(key, defaults.getProperty(key)).strip();
    }

    private void validate() {
        if (!"http".equals(server.getScheme()) || !"127.0.0.1".equals(server.getHost())
                || server.getPort() < 1 || !server.getRawPath().matches("/?")
                || server.getRawUserInfo() != null || server.getRawQuery() != null || server.getRawFragment() != null) {
            throw new IllegalArgumentException("appium.url must be a root URL on http://127.0.0.1 with an explicit port");
        }
        if (!"emulator-5556".equals(serial) || !"TUI_Assessment_Phone".equals(avd)
                || !"com.tui.qa.challenge".equals(appPackage)
                || !"com.tui.qa.challenge.MainActivity".equals(activity)) {
            throw new IllegalArgumentException("Only the approved TUI AVD and assessment package are supported");
        }
        if (systemPort < 1024 || systemPort > 65535 || waitTimeout.isNegative() || waitTimeout.isZero()) {
            throw new IllegalArgumentException("Set a valid Android system port and a positive UI wait");
        }
    }
}
