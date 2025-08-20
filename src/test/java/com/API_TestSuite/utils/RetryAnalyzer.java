package com.API_TestSuite.utils;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {
	private int retryCount = 0;
	private static final int maxRetryCount = 1; // Retry only once per test failure

	@Override
	public boolean retry(ITestResult result) {
		String testName = result.getMethod().getMethodName();
		String actionOnError = null;
		try {
			actionOnError = ExcelUtils.getConfigValue("actionOnError");
		} catch (Throwable e) {
			System.err.println(e.getMessage());
		}
		if ("retry".equalsIgnoreCase(actionOnError) && retryCount < maxRetryCount) {
			retryCount++;
			System.out.println("[RetryAnalyzer] Retrying test: " + testName);
			return true;
		}
		return false;
	}

}
