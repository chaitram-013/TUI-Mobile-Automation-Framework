package com.tui.qa.driver;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tui.qa.config.RunConfig;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class DeviceGuard {
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(3);
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(REQUEST_TIMEOUT).build();
    private static final ObjectMapper JSON = new ObjectMapper();

    private DeviceGuard() { }

    public static void checkServer(RunConfig config) {
        var request = HttpRequest.newBuilder(config.server().resolve("/status"))
                .timeout(REQUEST_TIMEOUT).GET().build();
        try {
            var response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status >= 500 && status <= 599) {
                throw new ServerUnavailable("Appium /status returned HTTP " + status, null);
            }
            if (status != 200) {
                throw new IllegalStateException("Unexpected Appium /status HTTP response: " + status);
            }
            if (!isReady(response.body())) {
                throw new ServerUnavailable("Appium /status reports value.ready=false", null);
            }
        } catch (IOException error) {
            throw new ServerUnavailable("Cannot reach Appium at " + config.server(), error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while checking the Appium server", error);
        }
    }

    private static boolean isReady(String body) {
        try {
            var response = JSON.readTree(body);
            if (response != null) {
                var ready = response.path("value").path("ready");
                if (ready.isBoolean()) {
                    return ready.booleanValue();
                }
            }
            throw new IllegalStateException("Appium /status must return a boolean value.ready");
        } catch (IOException error) {
            throw new IllegalStateException("Appium /status returned invalid JSON", error);
        }
    }

    public static void resetAssessmentApp(RunConfig config) {
        verifyExistingAdbServer();
        var clientVersion = adb(config, "version").lines().findFirst().orElse("");
        if (!"Android Debug Bridge version 1.0.41".equals(clientVersion)) {
            throw new IllegalStateException("Use the verified Android Platform-Tools ADB client");
        }
        verifyIdentity(config);
        if (!"device".equals(adb(config, "get-state")) ||
                !"1".equals(adb(config, "shell", "getprop", "sys.boot_completed"))) {
            throw new IllegalStateException("The dedicated TUI emulator must be online and boot complete");
        }
        verifyIdentity(config);
        String result = adb(config, "shell", "pm", "clear", config.appPackage());
        if (!"Success".equals(result)) {
            throw new IllegalStateException("Cannot reset the assessment app. Install its APK on the verified TUI emulator first: " + result);
        }
        verifyIdentity(config);
    }

    // Probe the existing server without invoking an ADB command that could start or replace it.
    private static void verifyExistingAdbServer() {
        try (var socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", 5037), 2000);
            socket.setSoTimeout(2000);
            socket.getOutputStream().write("000chost:version".getBytes(StandardCharsets.US_ASCII));
            String reply = new String(socket.getInputStream().readNBytes(12), StandardCharsets.US_ASCII);
            if (!"OKAY00040029".equals(reply)) {
                throw new IllegalStateException("The existing ADB server must use the verified protocol 41");
            }
        } catch (IOException error) {
            throw new IllegalStateException("Existing ADB server on localhost:5037 is unavailable", error);
        }
    }

    private static void verifyIdentity(RunConfig config) {
        String name = adb(config, "emu", "avd", "name").lines().findFirst().orElse("");
        if (!config.avd().equals(name)) {
            throw new IllegalStateException("Unexpected AVD on " + config.serial() + ": " + name);
        }
    }

    private static String adb(RunConfig config, String... arguments) {
        var command = new ArrayList<>(List.of("adb", "-P", "5037", "-s", config.serial()));
        command.addAll(List.of(arguments));
        try {
            var process = new ProcessBuilder(command).redirectErrorStream(true).start();
            if (!process.waitFor(12, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalStateException("Targeted ADB command timed out: " + command);
            }
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).strip();
            if (process.exitValue() != 0) {
                throw new IllegalStateException("Targeted ADB command failed: " + command + System.lineSeparator() + output);
            }
            return output;
        } catch (IOException error) {
            throw new IllegalStateException("Cannot run ADB. Initialize the TUI environment first.", error);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during targeted ADB command", error);
        }
    }

    public static final class ServerUnavailable extends RuntimeException {
        private ServerUnavailable(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
