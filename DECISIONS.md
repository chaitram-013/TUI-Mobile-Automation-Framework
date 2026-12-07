# Architecture and assessment decisions

## Framework boundaries

TestNG runs the Cucumber scenario data provider. Feature files describe the journeys, steps combine Page Object actions and assert business outcomes, and Page Objects own interaction and locator details. The fixture contains only synthetic form values and expected labels observed in the assessment build. One Cucumber hook pair owns the session lifecycle. It logs the scenario, takes a failure screenshot while the session is available, quits the session, and removes the current thread’s driver in a finally block.

Before each session, the device guard checks the existing localhost ADB protocol, verifies the exact serial-to-AVD mapping and boot completion, clears only the assessment package, then rechecks the mapping. Appium requests the explicit serial and system port and sets `suppressKillServer`. Login state is therefore per scenario. TestNG runs serially on the single local device. Appium 4.0.2 uses a hashed lock scoped to the TUI Appium home under `~/.cache/appium/locks/`. This approved exception keeps Appium unmodified. Installed tools, dependency caches, and AVD state remain under `~/tui-tools/assessment`.

## Scenario selection and locators

- **Required fields** covers the form guard and checks all three field-specific errors.
- **Password toggle** checks masking, the visible value, and masking again.
- **Date cancel and confirm** covers both dialog decisions and persistence of the approved leap-day value.
- **Submit and Back** covers the login-to-results journey and retained form values.
- **Results tabs** covers distinct All, Hotels and Holidays content and scrolling to an additional holiday.

The login, tab and card locators use the unqualified Compose resource IDs observed in XML. The UiAutomator2 setting `disableIdLocatorAutocompletion` preserves the raw IDs. The date mode switch uses its verified accessibility label. The ID-less date editor and price label use XPath scoped to their stable parent IDs. Indexed card IDs are checked against expected offer names and prices. The scroll uses an inset region of the measured results container so the swipe stays clear of the navigation gesture area. Explicit conditions synchronize on visible controls, the new tab’s expected content, and dialog disappearance. [UiAutomator2 locator setting](https://appium.github.io/appium-uiautomator2-driver/latest/reference/settings/#disableidlocatorautocompletion)

## Retry and evidence

The TestNG retry analyzer is registered on the overridden Cucumber scenario method. The preflight requires HTTP 200 with W3C `value.ready: true`. A transport failure, HTTP 5xx, or `value.ready: false` is eligible for one retry before scenario hooks. Other HTTP statuses and invalid status payloads fail immediately. The analyzer never reruns Cucumber steps or hooks for an assertion, application failure, wrong AVD, or failed session initialization. Repeated unavailability fails Maven and remains visible in the console and TestNG reports.

Cucumber publishes HTML and JSON, while the Surefire TestNG provider publishes execution reports. Live failures with an active session attempt screenshot and hierarchy attachments and save standalone PNG and XML files. A server preflight or driver startup failure can occur before those artifacts are available. Successful screenshots are opt-in through `tui.capture.success`.

## Phase 2 observations and corrections

- APK manifest and SHA-256 were checked against the tracked ZIP. Exploration used Android 16 / API 36 on the isolated `TUI_Assessment_Phone`. The APK launched on `emulator-5556` and an explicit UiAutomator2 session succeeded on system port 8200.
- Initial recommendations favored Appium 3. Published release and peer constraints supported Appium 4.0.2 with UiAutomator2 10.6.0. The Node archive reported a different bundled npm version. An isolated npm 11.20.0 pin fulfilled the approved toolchain.
- The isolated command-line tools initially failed to discover the image. The corrected SDK directory view places the tools under `cmdline-tools/22.0/bin` and links to the installed, unchanged SDK assets.
- Headless boots using host graphics and then software graphics alone stalled. The TUI crash report showed the Wi-Fi packet-stream startup path. Software graphics with `-feature -Vulkan,-WiFiPacketStream,-VirtioWifi` booted successfully. These per-process flags constrain what that local run can show about Wi-Fi and graphics.
- An initial Appium session encountered `adb: device offline`. The next attempt succeeded after checking the exact AVD, device state and boot completion. No ADB server restart was used.
- Manual entry of `02/31/2000` retained that input while the header showed February 29. No expected product rule was supplied for this case.
- Tapping the first hotel price left the result list visible during observation. Product expectations for the control and post-tap navigation are unconfirmed.
- Synthetic values advanced to the offer list. The observed journey establishes UI navigation for the fixture. It does not establish any authentication policy.

## AI assistance and validation

Codex assisted with tool compatibility research, scripts, direct Appium exploration, implementation, and documentation. Scenario selection was based on captured hierarchies and screenshots and accepted by the assessment owner. Phase 3 compilation exposed the Java Client 11 element API boundary, which was corrected to use the Selenium `WebElement` interface. The Phase 3 dry runs and HTTP retry probes were device-free. Phase 4 used the approved Android AVD.

## Parallel execution and cloud feasibility

For another app, reuse the Maven build, Cucumber/TestNG runner pattern, retry policy, per-thread session lifecycle, fixture-loading approach, explicit waits, and reporting hooks. Supply that app’s Page Objects, scenarios, fixtures, launch capabilities, and device policy. This assessment’s local guard is intentionally tied to the TUI app and dedicated AVD, so changing only the APK would not create a runnable suite for another product.

Thread-local ownership is the starting point. Android parallel execution would require a device allocator with one dedicated emulator and unique `systemPort` per worker, isolated setup and app data, distinct additional ports if needed for video or hybrid contexts, and per-job reports before aggregation. Parallel TestNG data providers should be enabled only after device allocation and resource limits are tested. The current local guard intentionally allows a single known device.

For iOS, provision macOS/Xcode, a simulator build or signed device build, and a compatible XCUITest driver. Add platform-specific session creation and Page Objects for iOS locators while preserving business-level glue where behavior matches. Reserve independent simulators and unique WDA ports and derived data paths. iOS execution and parallel execution have not been validated.

In a future CI device matrix, run Android and iOS in separate jobs with their own app artifacts, driver versions, and device allocations. Enable parallel workers only after each worker can reserve an exclusive device and ports. Publish Cucumber, TestNG, log, and screenshot artifacts per job so each result can be traced to its platform and attempt.

A cloud runner is feasible once APK upload is authorized, an independent account and secrets are provisioned, and the provider’s Android device and server versions are confirmed. Implement a remote session and reset strategy without local ADB, with provider-specific device and app capabilities and isolated workers. BrowserStack documents supported uploads and Appium selection. Its published Android version examples do not establish availability of the exact 4.0.2 / 10.6.0 stack, so confirm the matrix with the provider before selecting it. A personal self-hosted runner is an option when exact server and driver pins are required. [Upload API](https://www.browserstack.com/docs/app-automate/api-reference/appium/apps) · [Version selection](https://www.browserstack.com/docs/app-automate/appium/set-up-tests/set-appium-version)

## Phase 4 Android execution

The initial clean live build passed four scenarios. Holidays showed the expected first offer, but the first scroll gesture left that card in view and the second card lookup timed out. Appium logs recorded the gesture bounds, and the failure screenshot and hierarchy showed the unchanged list. Insetting the gesture region to match the successful exploration area resolved the problem without changing the expected card or adding a sleep. The corrected filter scenario passed individually. The full suite then passed all five scenarios with zero failures, skips, and retries.

The isolated SDK view initially lacked the Build-Tools directory. This produced nonfatal Appium warnings while reading helper APK versions. After linking the already installed Build-Tools into the TUI view, the running Appium process retained its earlier directory lookup. Refreshing only the TUI Appium server made the Build-Tools visible. The final clean run again passed all five scenarios, and the Appium log contained no missing-`aapt2` warnings. The existing SDK and shared ADB server stayed in place.

A separate controlled failure substituted a deliberately wrong validation message in Maven’s generated test fixture copy. The genuine app response was `Required` and TestNG reported the expected assertion failure with zero retries. The PNG was saved and embedded in the Cucumber HTML and JSON. The UI hierarchy was also saved. The source fixture stayed intact, and a subsequent clean build used the original fixture.

The [execution summary](evidence/android-passing/SUMMARY.md) links to the TestNG reports and sanitized excerpts. The original raw runs and the controlled failure remain in the isolated local evidence archive. Hosted CI, cloud execution, iOS execution, and multi-device execution remain unvalidated. The hosted workflow configures compilation and a device-free dry run.

## Future improvements

Add an optional device CI job after the app distribution terms, target runner and device lifecycle are agreed. A platform-specific session factory and device allocator would support the parallel execution plan.

## Final review corrections

The assignment’s TestNG `Assert.assertTrue(true)` check passed in a standalone verification. The five submitted scenarios use observable business assertions. The configured CI commands were also exercised locally in a disposable copy. The five-scenario dry run compiled and generated Cucumber and TestNG reports. [Local CI validation log](evidence/ci-local.txt)

The readiness check now validates the HTTP status and the W3C boolean readiness value. The Page Object wait resolves a visible, enabled element before the single click, so the wait’s stale-element handling cannot repeat the click. LoginPage owns the three required-field locators. The five Gherkin scenarios and their expected outcomes are unchanged.

Loopback probes through the actual TestNG runner made two requests for sustained `value.ready: false` and HTTP 503, and one for malformed JSON or a non-boolean readiness value. Each probe failed before scenario hooks. The clean Android rerun passed all five scenarios with zero failures, skips, and retries in 54.660 seconds of Maven build time. The evidence index reflects this rerun. The accepted Phase 4 reports and controlled failure remain archived separately.

## Publication boundary

The assessment archive contains the APK and has no accompanying redistribution terms. Permission to publish the APK, ZIP or app imagery has not been verified. The existing Git history already contains the ZIP and author and committer metadata. A fresh, authorized submission repository can include selected framework files without inheriting that history. Retain evidence with embedded app imagery only for a destination approved to receive it.
