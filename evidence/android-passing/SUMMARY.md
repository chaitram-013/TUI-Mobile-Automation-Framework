# Android execution summary

The final local execution used Java 21, Maven 3.10.2, Appium 4.0.2 and UiAutomator2 10.6.0 on Android 16 / API 36. Maven reported **BUILD SUCCESS** in **54.660 seconds**, with **55 seconds** of measured wall time.

| Scenario | Result | TestNG duration |
|---|---|---:|
| Empty submission shows all required-field errors | Passed | 6.729 s |
| Password visibility toggles without changing the value | Passed | 5.303 s |
| Cancel discards a date and Confirm saves it | Passed | 11.949 s |
| Completed form opens results and Back restores entered values | Passed | 10.972 s |
| Results tabs change the displayed offers | Passed | 12.851 s |

**5 scenarios passed, with 0 failures, 0 skips and 0 retries.**

- [TestNG HTML](reports/testng.html) · [TestNG XML](reports/testng.xml)
- [Cucumber HTML](reports/cucumber-public.html) · [Cucumber JSON](reports/cucumber-public.json). These copies retain the recorded execution results and omit screenshot attachments.
- [Sanitized Maven excerpts](logs/maven-sanitized.txt) · [Sanitized Appium excerpts](logs/appium-sanitized.txt)

Hosted CI, cloud, iOS, and multi-device execution remain unvalidated.
