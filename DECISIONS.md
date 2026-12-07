# Architecture and assessment decisions

## Framework and reliability

Cucumber features describe user journeys, TestNG runs the scenarios, and step definitions assert outcomes. Page Objects own the locators, waits, and interactions. A JSON fixture holds synthetic inputs and expected values. Hooks manage one Appium session per scenario, remove the thread-local driver during teardown, and capture failure evidence while a session is available.

The device guard verifies the ADB server, emulator identity, and boot state before clearing only the assessment app’s data. Scenarios run serially on the dedicated Android emulator. For another app, reuse the runner, session lifecycle, fixture loader, and reporting hooks, and supply that app’s Page Objects, capabilities, and device policy.

Compose controls use the resource IDs observed in the hierarchy, with UiAutomator2’s package-prefix completion disabled. The date-mode switch uses its accessibility label. The date editor and price text use XPath scoped to stable parent IDs because those elements have no resource IDs.

TestNG allows one retry before a scenario starts for a connection failure, HTTP 5xx, or W3C `value.ready: false`. Assertion failures and session startup failures surface directly. Loopback probes verified the retry limit and immediate failure on malformed readiness responses.

## Why these five scenarios

| Scenario | Release risk covered |
|---|---|
| Required fields | An empty form must show the correct error on each field. |
| Password toggle | Masking and visibility must preserve the entered password. |
| Date cancel and confirm | Cancel must discard the edit, and Confirm must save and format a valid leap-day date. |
| Submit and Back | The main journey must open the offer list and retain the form values on return. |
| Results tabs and scrolling | Categories must show distinct offers, and scrolling must reveal the next holiday. |

During exploration, entering February 31 left the typed date unchanged while the picker header displayed February 29. Tapping the first hotel price left the results list visible during observation. The assessment did not establish expected behavior for either case.

## AI assistance and validation

Codex assisted with compatibility research, setup scripting, Appium exploration, implementation, and documentation. Captured UI hierarchies and screenshots informed scenario selection. Compilation exposed a Java Client 11 element-type mismatch, corrected by using Selenium’s `WebElement` interface. The first live results run also exposed a scroll gesture that left the list in place. Moving the swipe farther inside the content area resolved the failure while preserving the assertion on the second offer.

Validation included compilation, device-free glue and retry checks, a controlled assertion failure that verified screenshot reporting, and a clean Android run. The Android run passed all five scenarios with zero failures, skips, and retries. [Android execution evidence](evidence/android-passing/SUMMARY.md) · [Local CI validation](evidence/ci-local.txt)

The emulator required software graphics and disabled Wi-Fi packet-stream features to boot on the validated Mac. The isolated SDK view exposes Build-Tools for Appium’s helper APK inspection. Appium 4.0.2 uses a lock scoped to the TUI driver installation under `~/.cache/appium/locks`.

## CI, cloud, and future improvements

The checked-in workflow compiles the project and validates Cucumber glue without a device. For parallel device CI, use separate Android and iOS jobs and assign each worker an exclusive device and report directory. Allocate unique UiAutomator2 system ports on Android and WebDriverAgent ports and derived data paths on iOS. iOS also requires a suitable app build, macOS/Xcode, and the XCUITest driver.

Cloud execution would require authorized app upload, compatible devices and Appium/driver versions, and a provider-specific session and reset strategy. Hosted device CI, cloud execution, iOS, and multi-device execution remain unvalidated.

With more time, add a device allocator and platform-specific session factory before enabling parallel workers, then add a small device CI job.
