# Demo Espresso A11y

Android app targeting API 35 with a native login flow and a home screen that links to the BrowserStack Espresso getting-started guide. Instrumentation tests are written with JUnit4 + Espresso (no Cucumber).

## Requirements
- Android Studio / Android SDK platform 35
- Java 17
- Gradle 8+ (project uses AGP 8.7.2, Kotlin 1.9.25)

## Build & Test Artifacts
From the project root:

```bash
# Build app APK and instrumentation test APK
gradle :app:assembleDebug :app:assembleAndroidTest
```

Outputs:
- App APK: `app/build/outputs/apk/debug/app-debug.apk`
- Test APK: `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`

## Running Tests Locally (ADB)
Install both APKs on a device/emulator, then run:
```bash
adb shell am instrument -w -r com.example.espressoa11y.test/androidx.test.runner.AndroidJUnitRunner
```

## BrowserStack Upload (example)
Upload app and test APKs:
```bash
curl -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" \
  -X POST "https://api-cloud.browserstack.com/app-automate/espresso/v2/app" \
  -F "file=@app/build/outputs/apk/debug/app-debug.apk"

curl -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" \
  -X POST "https://api-cloud.browserstack.com/app-automate/espresso/v2/test-suite" \
  -F "file=@app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
```

Start a run (replace `APP_URL` and `TEST_SUITE_URL` with returned values):
```bash
curl -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" \
  -X POST "https://api-cloud.browserstack.com/app-automate/espresso/v2/build" \
  -H "Content-Type: application/json" \
  -d '{"app": "APP_URL", "testSuite": "TEST_SUITE_URL", "devices": ["Google Pixel 7-13.0"]}'
```

## Test Coverage (JUnit4 + Espresso)
- Valid login navigates to home
- Invalid login shows an error message
- Get Started opens the instructions screen (WebView visible)

## Notes
- Instrumentation runner: `androidx.test.runner.AndroidJUnitRunner`
- Feature content is loaded in a WebView from BrowserStack docs; network access is required for that screen.

