package com.API_TestSuite.main;

import java.util.Collections;

import org.testng.TestListenerAdapter;
import org.testng.TestNG;

import com.API_TestSuite.tests.NegativeTests;
import com.API_TestSuite.tests.PositiveTests;
import com.API_TestSuite.utils.ExcelUtils;

public class MainTestRunner {
	public static String testClassIndicator;
	private static String testngXmlPath = "testng.xml";
	public static void main(String[] args) throws Throwable {
		// Read data from Excel file
		try {
			testClassIndicator = ExcelUtils.getConfigValue("testClassIndicator");
		} catch (Throwable e) {
			System.err.println(e.getMessage());
		}

		// Initialize TestNG object
		TestNG testNG = new TestNG();

		// Decide which test class to run based on the data from the Excel sheet
		if (testClassIndicator.equalsIgnoreCase("p")) {				
			testNG.setTestClasses(new Class[]{PositiveTests.class});
		} else if (testClassIndicator.equalsIgnoreCase("n")) {
			testNG.setTestClasses(new Class[]{NegativeTests.class});
		} else if(testClassIndicator.equalsIgnoreCase("l")) {
			testNG.setTestSuites(Collections.singletonList(testngXmlPath));
		} else {
			throw new Exception("No class mapped for indicator: "+ testClassIndicator);
		}

		// Attach a listener to detect when test execution is complete
		TestListenerAdapter listener = new TestListenerAdapter();
		testNG.addListener(listener);

		// Run the tests
		testNG.run();

		// Wait for the tests to complete automatically
		if (testNG.hasFailure() || testNG.hasSkip()) {
			System.out.println("Some tests failed or were skipped.");
			System.exit(0);
		} else {
			System.out.println("All tests passed.");
			System.exit(0);
		}
	}	
}
