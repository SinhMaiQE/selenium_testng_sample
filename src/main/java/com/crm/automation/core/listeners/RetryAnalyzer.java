package com.crm.automation.core.listeners;

import com.crm.automation.core.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Retries a failed test up to {@code retry.count} times (default 1). Set retry.count=0 to disable. */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LoggerFactory.getLogger(RetryAnalyzer.class);
    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts < Config.retryCount()) {
            attempts++;
            LOG.warn("Retrying {} (attempt {}/{})", result.getName(), attempts, Config.retryCount());
            return true;
        }
        return false;
    }
}
