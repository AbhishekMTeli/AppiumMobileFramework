package com.mobile.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.mobile.annotations.TestMetadata;
import com.mobile.constants.FrameworkConstants;
import com.mobile.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.util.concurrent.ConcurrentHashMap;

/**
 * TestNG listener for Extent Reports integration.
 * Auto-generates HTML report with screenshots on failure.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);
    private static ExtentReports extentReports;
    private static final ConcurrentHashMap<Long, ExtentTest> testMap = new ConcurrentHashMap<>();

    @Override
    public void onStart(ITestContext context) {
        log.info("Test Suite starting: {}", context.getName());
        new File(FrameworkConstants.REPORTS_PATH).mkdirs();

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(FrameworkConstants.EXTENT_REPORT_PATH);
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle("Appium Mobile Test Report");
        sparkReporter.config().setReportName("Mobile Automation Results");
        sparkReporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

        extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        extentReports.setSystemInfo("Platform", System.getProperty("platform", "ANDROID"));
        extentReports.setSystemInfo("Environment", System.getProperty("env", "QA"));
        extentReports.setSystemInfo("Author", "SDET Team");
        extentReports.setSystemInfo("Framework", "Appium + Java + TestNG");
    }

    @Override
    public void onTestStart(ITestResult result) {
        // Auto-apply RetryAnalyzer to every test — no need for @Test(retryAnalyzer=...) on each method
        if (result.getMethod().getRetryAnalyzerClass() == null) {
            result.getMethod().setRetryAnalyzerClass(RetryAnalyzer.class);
        }

        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        String[] groups = result.getMethod().getGroups();

        ExtentTest test = extentReports.createTest(testName, description);
        for (String group : groups) {
            test.assignCategory(group);
        }

        // Apply @TestMetadata if present
        TestMetadata metadata = result.getMethod().getConstructorOrMethod().getMethod()
                .getAnnotation(TestMetadata.class);
        if (metadata != null) {
            test.assignAuthor(metadata.author());
            if (!metadata.module().isEmpty())  test.assignCategory("Module: " + metadata.module());
            if (!metadata.feature().isEmpty()) test.assignCategory("Feature: " + metadata.feature());
            test.info("Priority: " + metadata.priority());
        }

        testMap.put(Thread.currentThread().getId(), test);
        log.info("Test started: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        getTest().log(Status.PASS, "Test PASSED: " + result.getMethod().getMethodName());
        log.info("Test PASSED: {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = getTest();
        String base64Screenshot = ScreenshotUtils.captureScreenshotAsBase64();
        if (!base64Screenshot.isEmpty()) {
            test.addScreenCaptureFromBase64String(base64Screenshot, "Failure Screenshot");
        }
        test.log(Status.FAIL, "Test FAILED: " + result.getName());
        test.log(Status.FAIL, result.getThrowable());
        log.error("Test FAILED: {} | Cause: {}", result.getName(), result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        getTest().log(Status.SKIP, "Test SKIPPED: " + result.getName());
        if (result.getThrowable() != null) {
            getTest().log(Status.SKIP, result.getThrowable());
        }
        log.warn("Test SKIPPED: {}", result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        extentReports.flush();
        log.info("Extent Report generated at: {}", FrameworkConstants.EXTENT_REPORT_PATH);
        testMap.clear();
    }

    private ExtentTest getTest() {
        ExtentTest test = testMap.get(Thread.currentThread().getId());
        if (test == null) {
            throw new IllegalStateException("No ExtentTest found for thread: " + Thread.currentThread().getId());
        }
        return test;
    }
}
