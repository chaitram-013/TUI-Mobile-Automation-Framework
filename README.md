# TUI Mobile Automation Framework

Five Cucumber scenarios cover the Android assessment app’s login form and offer results. The verified device run passed all five scenarios with zero failures, skips, or retries. [Execution summary](evidence/android-passing/SUMMARY.md)

## Run in 10–15 minutes

Run from the repository root on an ARM64 Mac with JDK 21, an existing ADB client and server using protocol 41 on localhost:5037, and the isolated TUI tools and emulator already provisioned. The [Word setup guide](docs/TUI-Setup-Guide.docx) covers first-time provisioning and the pinned tool versions.

### 1. Start the dedicated emulator

Confirm the AVD list contains only `TUI_Assessment_Phone`, host resources are available, and the required ports are free. Leave the existing ADB server and other devices running.

```bash
bash tui-env.sh emulator -list-avds
uptime
memory_pressure -Q
lsof -nP -iTCP:5556 -iTCP:5557 -iTCP:4723 -iTCP:8200 -sTCP:LISTEN
bash tui-env.sh emulator -avd TUI_Assessment_Phone -port 5556 \
  -memory 2048 -cores 2 -no-window -no-audio -no-boot-anim -no-snapshot \
  -gpu swiftshader -feature -Vulkan,-WiFiPacketStream,-VirtioWifi
```

Keep the launch terminal open. From a second terminal, wait for the dedicated device to report `device` and boot completion `1`.

```bash
bash tui-env.sh adb -s emulator-5556 get-state
bash tui-env.sh adb -s emulator-5556 shell getprop sys.boot_completed
```

Place the assessment owner’s `TUIChallengeApp.apk` in the repository root. This command checks the APK checksum and verifies the AVD identity and boot state before installation.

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

### 2. Start Appium and run Maven

Start Appium in its own terminal.

```bash
bash tui-env.sh appium --address 127.0.0.1 --port 4723 --use-drivers uiautomator2 --log-timestamp
```

In a separate terminal, check that `/status` returns `value.ready: true`, then run the suite.

```bash
curl --fail http://127.0.0.1:4723/status
bash tui-env.sh mvn clean test
```

Use `-Dcucumber.filter.tags=@filter` to run only the offer-filtering scenario. The other scenario tags are `@validation`, `@password`, `@datePicker`, and `@smoke`. Runtime defaults and synthetic data are in [tui.properties](src/test/resources/tui.properties) and [assessment.json](src/test/resources/test-data/assessment.json). Each scenario starts a fresh Appium session after clearing only the assessment app’s data on the verified emulator.

## Reports and troubleshooting

| Output | Location |
|---|---|
| Cucumber HTML and JSON | `target/cucumber/` |
| TestNG and Surefire reports | `target/surefire-reports/` |
| Failure screenshots and UI hierarchies, when a session is available | `target/screenshots/` and `target/hierarchies/` |

The Cucumber report attaches failure screenshots. Add `-Dtui.capture.success=true` to capture passing screenshots. Copy reports outside `target/` before running `clean` again.

If ADB reports `offline`, recheck the AVD name, device state, and boot completion. Close only the dedicated Appium and emulator processes when finished.

For a device-free check, run `bash tui-env.sh mvn clean test -Dcucumber.execution.dry-run=true`. The [GitHub Actions workflow](.github/workflows/android-tests.yml) configures this check. [Local CI validation log](evidence/ci-local.txt)

See [DECISIONS.md](DECISIONS.md) for the design, scenario rationale, AI disclosure, and execution limits.
