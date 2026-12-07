# TUI Mobile Automation Framework

Five Cucumber scenarios cover the assessment APK’s login form and offer results. The local suite uses Java 21, Maven 3.10.2, Appium 4.0.2 and UiAutomator2 10.6.0. The validation record in [DECISIONS.md](DECISIONS.md) describes the Android run and its evidence.

The final Android run passed all five scenarios with zero failures, skips, or retries. [Execution summary](evidence/android-passing/SUMMARY.md)

## Get started in 10–15 minutes

These steps assume the isolated tools and `TUI_Assessment_Phone` are provisioned. See the [Word setup guide](docs/TUI-Setup-Guide.docx) for first-time setup and troubleshooting. Run commands from the repository root and use JDK 21. Have an existing compatible ADB client and server using protocol 41 on localhost port 5037. Keep the device idle while the suite runs. The framework uses the supplied assessment APK and clears **only its data** on the verified TUI emulator before each scenario.

On another ARM64 Mac, create the TUI SDK view under `~/tui-tools/assessment/sdk-view`. Link that machine’s existing `build-tools`, `emulator`, `platform-tools`, `platforms`, and `system-images` directories into the view. Appium uses `build-tools` to find `aapt2` for helper APK inspection. Install the isolated command-line package under `sdk-view/cmdline-tools/22.0` with `bin/avdmanager` directly below it. [Android tools](https://developer.android.com/studio#command-line-tools-only)

### 1. Check tools and validate without a device

```bash
bash tui-env.sh mvn -v
bash tui-env.sh node -v
bash tui-env.sh npm -v
bash tui-env.sh emulator -list-avds
bash tui-env.sh mvn clean test -Dcucumber.execution.dry-run=true
```

The wrapper uses JDK 21, the TUI SDK view and AVD directory, isolated npm/Appium/Maven caches, and the project’s empty Maven user settings. It applies changes to the command process. A dry run checks scenario discovery and glue. The resulting reports describe dry-run steps only.

### 2. Start the dedicated device for a live run

Check host load and free memory. Confirm the AVD list contains only `TUI_Assessment_Phone` and the port check shows no listeners for the proposed ports. Leave any existing devices and the ADB server running.

```bash
uptime
memory_pressure -Q
lsof -nP -iTCP:5556 -iTCP:5557 -iTCP:4723 -iTCP:8200 -sTCP:LISTEN
bash tui-env.sh emulator -avd TUI_Assessment_Phone -port 5556 \
  -memory 2048 -cores 2 -no-window -no-audio -no-boot-anim -no-snapshot \
  -gpu swiftshader -feature -Vulkan,-WiFiPacketStream,-VirtioWifi
```

Keep the emulator terminal open. In another terminal, verify the name, device state and boot completion. Expect `TUI_Assessment_Phone`, `device` and `1`. If any check differs, stop before installation.

```bash
bash tui-env.sh adb -s emulator-5556 emu avd name
bash tui-env.sh adb -s emulator-5556 get-state
bash tui-env.sh adb -s emulator-5556 shell getprop sys.boot_completed
```

Obtain the assessment APK from the assessment owner and place it at the repository root. If the owner supplied it inside a ZIP, extract the APK from that copy. Verify the checksum and the emulator identity before installation.

```bash
bash tui-env.sh bash -c '
  set -eo pipefail
  printf "%s  %s\n" c7e89be2e0f69eaecc1ea6d877fda3aea891d07394c6afe1a4f9ba21f59cf457 TUIChallengeApp.apk |
    shasum -a 256 -c
  test "$(adb -s emulator-5556 emu avd name | tr -d "\r" | head -1)" = TUI_Assessment_Phone
  test "$(adb -s emulator-5556 shell getprop sys.boot_completed | tr -d "\r")" = 1
  adb -s emulator-5556 install TUIChallengeApp.apk
'
```

Public redistribution of the supplied APK and ZIP has not been verified. Obtain them through the assessment owner’s approved channel.

### 3. Start Appium and run Maven

In a dedicated terminal, start the TUI server. Appium 4.0.2 uses the approved TUI-specific manifest lock under `~/.cache/appium/locks`.

```bash
bash tui-env.sh appium --address 127.0.0.1 --port 4723 --use-drivers uiautomator2 --log-timestamp
```

In a separate terminal, check readiness and execute the full suite or select one scenario by tag.

```bash
curl --fail http://127.0.0.1:4723/status
bash tui-env.sh mvn clean test
bash tui-env.sh mvn clean test -Dcucumber.filter.tags=@filter
```

| Tag | Scenario |
|---|---|
| `@validation` | Empty submission shows all required-field errors |
| `@password` | Password visibility toggles without changing the value |
| `@datePicker` | Cancel discards a date and Confirm saves it |
| `@smoke` | Completed form opens results and Back restores entered values |
| `@filter` | Results tabs change the displayed offers |

Defaults are in `src/test/resources/tui.properties`. Use Maven `-D` properties for the wait timeout or TUI port overrides. Appium must be loopback HTTP. The framework rejects other device identities and app identities. The approved fixture is `src/test/resources/test-data/assessment.json`.

## Reports and troubleshooting

- Open `target/cucumber/index.html` or read `target/cucumber/results.json`. Surefire and TestNG output is under `target/surefire-reports/`.
- When a live scenario fails with an active session, the teardown hook attempts to attach a screenshot and UI hierarchy. It saves the PNG in `target/screenshots/` and the XML in `target/hierarchies/`. Use `-Dtui.capture.success=true` to capture and attach screenshots for passing scenarios.
- Maven and Appium terminals contain operational logs. If capturing Maven output with `tee`, enable shell `pipefail` so a failing build still propagates its exit code. Copy the reports and screenshots outside `target/` before another `clean`.
- TestNG retries the Appium status check once for a connection failure, HTTP 5xx, or HTTP 200 with W3C `value.ready: false`. HTTP 200 with `value.ready: true` allows startup. Invalid status payloads, device identity failures, session initialization failures, and assertion failures surface directly.
- If boot stalls, use the documented launch flags on the TUI AVD and recheck host load. In Phase 2 the first session also failed during a transient ADB offline state. Reverify the dedicated device before trying again. Leave the ADB server and other emulators running.
- To release resources, stop Appium and the emulator from their dedicated terminals. If using ADB to stop the emulator, verify its AVD name again first.

The [GitHub Actions workflow](.github/workflows/android-tests.yml) configures device-free compilation and glue validation on a hosted runner. The equivalent local dry run passed all five scenario bindings. The GitHub-hosted job has yet to run. [Local CI validation log](evidence/ci-local.txt)

See [DECISIONS.md](DECISIONS.md) for Phase 2 evidence, runtime boundaries, and cloud and parallel execution plans.
