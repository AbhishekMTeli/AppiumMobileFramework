package com.mobile.listeners;

import com.mobile.constants.FrameworkConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retry analyzer for flaky test handling.
 * Retries failed tests up to MAX_RETRY_COUNT times.
 * Configure via @Test(retryAnalyzer = RetryAnalyzer.class)
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);
    private final ThreadLocal<Integer> retryCount = ThreadLocal.withInitial(() -> 0);

    @Override
    public boolean retry(ITestResult result) {
        int current = retryCount.get();
        if (current < FrameworkConstants.MAX_RETRY_COUNT) {
            retryCount.set(current + 1);
            log.warn("Retrying test '{}' [{}/{}]",
                    result.getName(), retryCount.get(), FrameworkConstants.MAX_RETRY_COUNT);
            return true;
        }
        retryCount.remove();
        return false;
    }
}
