package com.API_TestSuite.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    private static ExtentReports extent;
//    private static ExtentReports extent = new ExtentReports();
    private static ExtentTest test;
//    private static final ThreadLocal<ExtentTest> threadLocalTest = new ThreadLocal<>();

    public static ExtentReports getInstance(String testIndicator) {
        if (extent == null) {
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(testIndicator+"/TestReports.html");
            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);
        }
        return extent;
    }

    public static ExtentTest createTest(String testName, String testDescription) {
    	ExtentTest test = extent.createTest(testName, testDescription);
        return test;
    }

    public static ExtentTest getTest() {
        return test;
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
