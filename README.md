# Appium Mobile Automation Framework

**Enterprise-grade iOS & Android test automation framework built with Appium 2.x, Java 17, and TestNG — designed for parallel execution, cloud device farms, and CI/CD pipelines.**

![Java](https://img.shields.io/badge/Java-17-007396?logo=java)
![Appium](https://img.shields.io/badge/Appium-8.6.0-663399?logo=appium)
![TestNG](https://img.shields.io/badge/TestNG-7.8.0-FF6600)
![Selenium](https://img.shields.io/badge/Selenium-4.15.0-43B02A?logo=selenium)
![License](https://img.shields.io/badge/License-MIT-blue)

---

## Overview

This framework provides a production-ready foundation for mobile test automation across both Android and iOS platforms. It follows SDET best practices — clean separation of concerns via the Page Object Model, thread-safe driver management for parallel execution, dual reporting (Extent Reports + Allure), and first-class BrowserStack cloud integration.

---

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Mobile Automation | Appium Java Client | 8.6.0 |
| WebDriver Base | Selenium WebDriver | 4.15.0 |
| Language | Java | 17 |
| Test Framework | TestNG | 7.8.0 |
| HTML Reporting | Extent Reports | 5.1.1 |
| Allure Reporting | Allure TestNG | 2.24.0 |
| Logging | Apache Log4j2 | 2.21.1 |
| Data Parsing | Jackson Databind | 2.15.3 |
| Assertions | AssertJ | 3.24.2 |
| Boilerplate Reduction | Lombok | 1.18.30 |

---

## Project Structure

```
AppiumMobileFramework/
├── src/
│   ├── main/java/com/mobile/
│   │   ├── annotations/
│   │   │   └── TestMetadata.java          # Custom annotation for test metadata
│   │   ├── base/
│   │   │   ├── BasePage.java              # Core element interactions + wait strategies
│   │   │   └── BaseTest.java              # Driver lifecycle, screenshots, video recording
│   │   ├── config/
│   │   │   ├── ConfigReader.java          # Thread-safe singleton config loader
│   │   │   └── DriverManager.java         # ThreadLocal driver management
│   │   ├── constants/
│   │   │   └── FrameworkConstants.java    # File paths and global constants
│   │   ├── enums/
│   │   │   ├── Platform.java              # ANDROID | IOS
│   │   │   └── WaitStrategy.java          # CLICKABLE | VISIBLE | PRESENCE | NONE
│   │   ├── factory/
│   │   │   └── DriverFactory.java         # Platform driver factory (local + BrowserStack)
│   │   ├── listeners/
│   │   │   ├── TestListener.java          # Extent Reports lifecycle + metadata integration
│   │   │   └── RetryAnalyzer.java         # Configurable flaky test retry mechanism
│   │   ├── pages/
│   │   │   ├── android/                   # Android Page Object implementations
│   │   │   │   ├── LoginPageAndroid.java
│   │   │   │   ├── HomePageAndroid.java
│   │   │   │   └── ProfilePageAndroid.java
│   │   │   ├── ios/                       # iOS Page Object implementations
│   │   │   │   ├── LoginPageIOS.java
│   │   │   │   ├── HomePageIOS.java
│   │   │   │   └── ProfilePageIOS.java
│   │   │   └── common/                    # Platform-agnostic interfaces
│   │   │       ├── ILoginPage.java
│   │   │       ├── IHomePage.java
│   │   │       └── IProfilePage.java
│   │   └── utils/
│   │       ├── WaitUtils.java             # Explicit, fluent, and polling wait helpers
│   │       ├── GestureUtils.java          # W3C Actions gestures (swipe, scroll, pinch)
│   │       ├── ScreenshotUtils.java       # Screenshot capture (file / Base64 / bytes)
│   │       ├── TestDataReader.java        # JSON test data reader with dot-notation access
│   │       └── AppiumServerManager.java   # Programmatic Appium server lifecycle
│   └── test/
│       ├── java/com/mobile/tests/
│       │   ├── android/
│       │   │   ├── LoginTestAndroid.java
│       │   │   └── HomeTestAndroid.java
│       │   └── ios/
│       │       └── LoginTestIOS.java
│       └── resources/
│           ├── config/
│           │   ├── config.properties      # Global framework settings
│           │   ├── android.properties     # Android device capabilities
│           │   └── ios.properties         # iOS device capabilities
│           ├── testdata/
│           │   └── testdata.json          # Data-driven test datasets
│           ├── testng/
│           │   ├── testng-android.xml     # Android test suite
│           │   ├── testng-ios.xml         # iOS test suite
│           │   ├── testng-parallel.xml    # Parallel cross-platform suite
│           │   └── testng-regression.xml  # Full regression suite
│           └── log4j2.xml                 # Logging configuration
├── apps/                                  # Place APK / IPA binaries here
├── reports/                               # Extent HTML reports output
├── screenshots/                           # Failure screenshots
├── videos/                                # Failure video recordings
├── logs/                                  # Execution logs
├── .github/workflows/
│   └── mobile-tests.yml                   # GitHub Actions CI/CD pipeline
└── pom.xml
```

---

## Architecture

### Driver Management (Thread-Safe)

```
TestNG Suite (parallel="tests", thread-count=2)
     │
     ├── Thread-1 ──► BaseTest.setUp() ──► DriverFactory ──► AndroidDriver
     │                                          │
     │                                   DriverManager.setDriver(T1)
     │                                   ThreadLocal<AppiumDriver>[T1]
     │
     └── Thread-2 ──► BaseTest.setUp() ──► DriverFactory ──► IOSDriver
                                               │
                                        DriverManager.setDriver(T2)
                                        ThreadLocal<AppiumDriver>[T2]
```

Each test thread holds an isolated `AppiumDriver` instance via `ThreadLocal`. There is no shared driver state — ensuring safe parallel execution without interference.

### Page Object Interface Hierarchy

```
ILoginPage  ◄──  LoginPageAndroid
            ◄──  LoginPageIOS

IHomePage   ◄──  HomePageAndroid
            ◄──  HomePageIOS

IProfilePage ◄── ProfilePageAndroid
             ◄── ProfilePageIOS
```

Platform-specific pages implement shared interfaces, enabling tests to be written against contracts rather than concrete implementations.

---

## Design Patterns

| Pattern | Where Applied | Benefit |
|---------|--------------|---------|
| Page Object Model (POM) | All page classes | Separates test logic from UI interactions |
| Factory Pattern | `DriverFactory` | Centralises driver creation for all environments |
| ThreadLocal Pattern | `DriverManager` | Enables safe parallel execution |
| Singleton Pattern | `ConfigReader` | Single shared configuration instance |
| Fluent Interface | Page objects | Readable, chainable test steps |
| Strategy Pattern | `WaitStrategy` enum | Decouples wait behaviour from element actions |
| Data-Driven Testing | `@DataProvider` + `TestDataReader` | Separates test data from test logic |
| Retry Pattern | `RetryAnalyzer` | Handles transient failures in mobile environments |

---

## Prerequisites

| Requirement | Version | Verify |
|------------|---------|--------|
| Java JDK | 17+ | `java -version` |
| Apache Maven | 3.8+ | `mvn -version` |
| Node.js | 18+ | `node -v` |
| Appium CLI | 2.x | `appium -v` |
| Android Studio + SDK | Latest | AVD Manager |
| Xcode | 14+ (macOS only) | `xcodebuild -version` |

**Install Appium and drivers:**
```bash
npm install -g appium
appium driver install uiautomator2   # Android
appium driver install xcuitest       # iOS
```

---

## Configuration

### Device Capabilities

Update device details in the respective properties files before running:

**Android** — `src/test/resources/config/android.properties`
```properties
platform=ANDROID
device.name=emulator-5554
platform.version=13.0
app.path=apps/your-app.apk
```

**iOS** — `src/test/resources/config/ios.properties`
```properties
platform=IOS
device.name=iPhone 15 Pro
platform.version=17.0
app.path=apps/your-app.ipa
bundle.id=com.your.app
```

**Global** — `src/test/resources/config/config.properties`
```properties
appium.server.url=http://127.0.0.1:4723
implicit.wait=10
explicit.wait=30
retry.count=1
```

### Test Data

Edit `src/test/resources/testdata/testdata.json`:
```json
{
  "login": {
    "validUser": {
      "username": "testuser@example.com",
      "password": "Test@1234"
    }
  }
}
```

---

## Running Tests

### Local Execution

```bash
# Android tests
mvn test -P android

# iOS tests
mvn test -P ios

# Parallel execution (Android + iOS simultaneously)
mvn test -P parallel

# Full regression suite
mvn test -P regression

# Override device via command line
mvn test -Dplatform=ANDROID -Ddevice.name="Pixel 7"

# Run a specific test group
mvn test -Dgroups=smoke
mvn test -Dgroups=regression
```

### BrowserStack Cloud Execution

```bash
export BROWSERSTACK_USERNAME=your_username
export BROWSERSTACK_ACCESS_KEY=your_key

mvn test -P android -Dcloud=true
mvn test -P ios -Dcloud=true
```

---

## Reporting

### Extent HTML Report

Auto-generated at `reports/ExtentReport.html` after every test run.

- Per-test screenshots on failure
- Author, module, and feature metadata via `@TestMetadata`
- Execution timeline and pass/fail statistics
- Dark theme dashboard

### Allure Report

```bash
mvn allure:report     # Generate report from results
mvn allure:serve      # Generate and open in browser
```

Features: step-level breakdown, attachments (screenshots, videos), timeline, behaviour view.

---

## CI/CD Pipeline

The included GitHub Actions workflow (`.github/workflows/mobile-tests.yml`) provides:

- Automated test execution on push and pull request events
- Separate jobs for Android (ubuntu-latest) and iOS (macos-latest)
- BrowserStack integration via repository secrets
- Artifact upload for reports, screenshots, and videos on failure

**Required Secrets:**

| Secret | Description |
|--------|-------------|
| `BROWSERSTACK_USERNAME` | BrowserStack account username |
| `BROWSERSTACK_ACCESS_KEY` | BrowserStack access key |

---

## Adding New Pages

1. Define an interface in `pages/common/` (for cross-platform contracts)
2. Create `pages/android/MyPageAndroid.java` extending `BasePage`, implementing the interface
3. Create `pages/ios/MyPageIOS.java` extending `BasePage`, implementing the interface
4. Use platform-specific locator annotations:
   - Android: `@AndroidFindBy(id = "...")`, `@AndroidFindBy(xpath = "...")`
   - iOS: `@iOSXCUITFindBy(accessibility = "...")`, `@iOSXCUITFindBy(iOSNsPredicate = "...")`

## Adding New Tests

1. Create a test class in `tests/android/` or `tests/ios/`
2. Extend `BaseTest`
3. Annotate with `@Test(groups = {"smoke"}, description = "...")`
4. Optionally annotate with `@TestMetadata(author = "...", module = "...", priority = "HIGH")`
5. Register the class in the appropriate TestNG XML suite file

---

## License

This project is licensed under the MIT License.
