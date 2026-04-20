package com.periplus.qa.listeners;

import com.periplus.qa.utils.ScreenshotUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("▶ Suite started: {}", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("■ Suite finished: {} — passed: {}, failed: {}, skipped: {}",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("▶ Test: {}.{}", result.getTestClass().getRealClass().getSimpleName(), result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✔ Passed: {}", result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable cause = result.getThrowable();
        log.error("✘ Failed: {} — {}", result.getName(), cause == null ? "unknown" : cause.getMessage());
        ScreenshotUtils.captureOnFailure(result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("↷ Skipped: {}", result.getName());
    }
}
