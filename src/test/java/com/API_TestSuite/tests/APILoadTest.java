package com.API_TestSuite.tests;

import static org.testng.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.API_TestSuite.utils.EmailReport;
import com.API_TestSuite.utils.ExcelUtils;
import com.API_TestSuite.utils.ExcelWriter;
import com.API_TestSuite.utils.ExtentManager;
import com.API_TestSuite.utils.PerformanceTester;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class APILoadTest {

	RequestSpecification request;
	String baseURL;
	String username;
	String password;
	String cookie;
	String email_logs;
	ExcelWriter excelWriter;
	long responseTime;
	String statusLine;
	String responseBody;
	List<Header> responseHeaders;
	private static final int MAX_CELL_LENGTH = 32767;
	ExtentReports extent;
	ExtentTest test;

	// Performance testing parameters
	int numberOfThreads;
	int loopCount;
	int rampUpPeriod;
	PerformanceTester performanceTester;

	// Action on Error Config
	String actionOnError;

	ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1); // Scheduler initialization

	@BeforeClass
	public void loadConfig() throws Throwable {
		extent = ExtentManager.getInstance("loadTestExtentresult");
		try {
			baseURL = ExcelUtils.getConfigValue("baseURL");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			username = ExcelUtils.getConfigValue("username");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			password = ExcelUtils.getConfigValue("password");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			cookie = ExcelUtils.getConfigValue("cookie");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			email_logs = ExcelUtils.getConfigValue("email_logs");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			actionOnError=ExcelUtils.getConfigValue("actionOnError");
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Load performance testing configuration from Excel
		try {
			numberOfThreads = ExcelUtils.getIntConfigValue("numberOfThreads");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			loopCount = ExcelUtils.getIntConfigValue("loopCount");
		} catch (IOException e) {
			e.printStackTrace();
		}
		try {
			rampUpPeriod=ExcelUtils.getIntConfigValue("rampUpPeriod");
		} catch (IOException e) {
			e.printStackTrace();
		}

		performanceTester = new PerformanceTester(numberOfThreads, loopCount, rampUpPeriod);

		// Initialize ExcelWriter with the sheet name
		excelWriter = new ExcelWriter("LoadTestResults");
		// Add header row
		excelWriter.addRow(new String[] { "Thread id","Time of Execution","Response Time","Method", "Endpoint", "PathParam", "QueryParams", "Payload", "ExpectedStatus",
				"ActualStatus", "Result", "ResponseBody", "ResponseHeaders", "StatusLine" });
		System.out.println("Load Test is running");
		System.out.println("The baseURL is : " + baseURL);
		System.out.println("The username is : " + username + "\nThe password is: " + password);
		System.out.println("The cookie used is : " + cookie);
		System.out.println("Number of Threads is :"+numberOfThreads);
		System.out.println("Loop count is :"+loopCount);
		System.out.println("Ramp up Period is :"+rampUpPeriod);
		System.out.println("Action on Error is :"+actionOnError);
		System.out.println(
				"----------------------------------------------------------------------------------------------------------------------------------------------");
	}

	@BeforeMethod
	public void setup() {
		RestAssured.baseURI = baseURL;
		request = RestAssured.given();
		if(username!=null && !username.isEmpty() && password!=null && !password.isEmpty())
		{
			request.auth().digest(username, password);
		}
		if(cookie!=null && !cookie.isEmpty())
		{
			request.cookie(cookie);
		}
	}

	@Test(dataProvider = "loadTestData", dataProviderClass = com.API_TestSuite.utils.TestData.class, retryAnalyzer = com.API_TestSuite.utils.RetryAnalyzer.class)
	public void testPositiveCases(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String executionTime) throws Throwable {
		test = ExtentManager.createTest("Load Test - " + method + " " + endpoint,
				"Testing endpoint: " + endpoint + " with method: " + method);

		System.out.println(endpoint + " is going to test for " + method + " method\n");
		
	    final Throwable[] throwableToRethrow = {null}; // use an array to capture from lambda

		try {
			performanceTester.runPerformanceTest((threadNum, iteration) -> {
				System.out.println("Iteration: " + iteration + ", Thread: " + threadNum + " - Starting test");

				try {
					if(executionTime!=null && !executionTime.isEmpty())
					{
						scheduleTestExecution(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header, executionTime);
					}
					else
					{
						executeApiTest(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header);
					}
				} catch (Throwable e) {
//					e.printStackTrace();
					test.log(Status.FAIL, "Error scheduling test: " + e.getMessage());
	                throwableToRethrow[0] = e; // Capture the error to rethrow outside the lambda
				}
			});
			
			// Rethrow after the lambda execution
	        if (throwableToRethrow[0] != null) {
	            throw throwableToRethrow[0];
	        }
		} catch (Throwable e) {
//			e.printStackTrace();
			throw e;
		}
	}

	// Method to schedule the execution of the API test
	public void scheduleTestExecution(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String executionTime) throws Throwable {

		// Parse the time part from the excel
		SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
		Date scheduledTime = timeFormat.parse(executionTime);

		// Get the current date and time
		Date currentTime = new Date();

		// Create a Calendar object to combine the current date with the parsed time
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(currentTime);

		// Extract hours, minutes, and seconds from the scheduledTime and set them to the calendar
		Calendar scheduledCalendar = Calendar.getInstance();
		scheduledCalendar.setTime(scheduledTime);

		calendar.set(Calendar.HOUR_OF_DAY, scheduledCalendar.get(Calendar.HOUR_OF_DAY));
		calendar.set(Calendar.MINUTE, scheduledCalendar.get(Calendar.MINUTE));
		calendar.set(Calendar.SECOND, scheduledCalendar.get(Calendar.SECOND));

		// Now calendar contains today's date and the execution time
		Date combinedDateTime = calendar.getTime();

		// Calculate the delay
		long delay = combinedDateTime.getTime() - currentTime.getTime();

		// If delay is negative, run the test immediately
		if (delay < 0) {
			delay = 0;
		}

		// Schedule the task to execute at the given time
		ScheduledFuture<?> future = scheduler.schedule(() -> {
			executeApiTest(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header);
		}, delay, TimeUnit.MILLISECONDS);

		// Block the execution until the scheduled task is completed
		future.get();  // This will wait for the task to complete before moving on to the next data set      
	}

	public synchronized void executeApiTest(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header) {

		// Capture the current thread ID for logging
		long threadId = Thread.currentThread().threadId();

		// Capture the current time for iteration logging
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
		String currentTime = sdf.format(new Date());

		RequestSpecification reqSpec = request;

		// add path parameter
		if (pathParams != null && !pathParams.isEmpty()) {
			String[] pathParamsArray = pathParams.split("&");
			for (String pathParam : pathParamsArray) {
				endpoint+="/"+pathParam.trim();			
			}
		}

		// add header
		if (header != null && !header.isEmpty()) {
			String[] headers = header.split("&");
			for (String h : headers) {
				String[] keyValue = h.split("=");
				if (keyValue.length == 2) {
					reqSpec = reqSpec.header(keyValue[0], keyValue[1]);
				}
			}
		}

		// add query parameter
		if (queryParams != null && !queryParams.isEmpty()) {
			String[] queryParamsArray = queryParams.split("&");
			for (String queryParam : queryParamsArray) {
				String[] keyValue = queryParam.split("=");
				if (keyValue.length == 2) {
					reqSpec = reqSpec.queryParam(keyValue[0], keyValue[1]);
				}
			}
		}

		// add formParameter
		if (formParams != null && !formParams.isEmpty()) {
			String[] formParamsArray = formParams.split("&");
			for (String formParam : formParamsArray) {
				String[] keyValue = formParam.split("=");
				if (keyValue.length == 2) {
					reqSpec = reqSpec.formParam(keyValue[0], keyValue[1]);
				}
			}
		}

		// add body to the request
		if (payload != null && !payload.trim().isEmpty()) {
			reqSpec = reqSpec.contentType(ContentType.JSON).accept(ContentType.JSON).body(payload);
		}


		if (filePath != null && !filePath.isEmpty()) {
			File file = new File(filePath);
			if (file.exists()) {
				reqSpec = reqSpec.contentType("multipart/form-data").multiPart("file", file);
			} else {
				test.log(Status.WARNING, "File not found: " + filePath);
			}
		}

		Response response = null;
		int actualStatus = 0;
		String result = "FAILED";

		try {	

			switch (method.toLowerCase()) {
			case "get":
				response = reqSpec.get(endpoint);
				break;
			case "post":
				response = reqSpec.post(endpoint);
				break;
			case "put":
				response = reqSpec.put(endpoint);
				break;
			case "delete":
				response = reqSpec.delete(endpoint);
				break;
			default:
				throw new IllegalArgumentException("Invalid method: " + method);
			}

			actualStatus = response.getStatusCode();
			responseTime = response.time();
			statusLine = response.getStatusLine();
			responseBody = response.getBody().asPrettyString();
			if (responseBody.length() > MAX_CELL_LENGTH) {
				responseBody = responseBody.substring(0, MAX_CELL_LENGTH - 1);
			}
			responseHeaders = response.getHeaders().asList();
			
			System.out.println("The response is :");
			response.then().log().all();
			
			System.out.println("Response Time: "+responseTime);

			// validate the status code of the response.
			assertTrue(actualStatus >= 200 && actualStatus < 300, "Expected 2xx response but got: " + actualStatus);
			//			Assert.assertEquals(String.valueOf(actualStatus), expectedStatus);

			// validate the response time.
			assertTrue(responseTime < 2000, "Response time is too slow. Expected response time < 2000 ms, but found: " + responseTime + " ms");
			result = "PASSED";
			test.log(Status.PASS, "Test passed");

		} catch (Throwable e) {
			System.err.println(e.getMessage());
//			e.printStackTrace();
			result = "ERROR: " + e.getMessage();
			test.log(Status.FAIL, "Test failed: " + e.getMessage());
			throw e;
		} finally {
			// Log Thread ID, Iteration and Time into Excel and Extent report
			String[] logData = new String[]{  
					"Thread: "+threadId,
					"Time: " + currentTime,
					"Response Time: "+responseTime,
					method, endpoint, pathParams, queryParams, payload,
					String.valueOf(expectedStatus), String.valueOf(actualStatus), result, responseBody,
					String.valueOf(responseHeaders), statusLine 
			};

			// Add the result to Excel
			synchronized (excelWriter) {
				excelWriter.addRow(logData);
			}

			// Log in ExtentReport
			test.log(Status.INFO, "Thread ID: " + threadId + ", Time: " + currentTime);
			test.log(Status.INFO, "Response Status Line: " + actualStatus);
		}

	}
	
	@AfterMethod
	public void afterMethod(ITestResult result) throws Throwable {
		if (result.getStatus() == ITestResult.FAILURE) {
			test.log(Status.FAIL, "Test Failed: " + result.getThrowable());

			switch (actionOnError.toLowerCase()) {
			case "stop":
				throw new Exception("Test execution stopped due to error.");
			case "retry":
				System.out.println("Retrying Handled via RetryAnalyzer");
				break;
			case "continue":
				// Continue to the next test without taking any action
				break;
			default:
				throw new IllegalArgumentException("Invalid actionOnError value: " + actionOnError);
			}
		} else if (result.getStatus() == ITestResult.SUCCESS) {
			test.log(Status.PASS, "Test Passed");
		} else if (result.getStatus() == ITestResult.SKIP) {
			test.log(Status.SKIP, "Test Skipped: " + result.getThrowable());
		}
	}

	@AfterClass
	public void tearDown() throws Throwable {
		// Shutdown of Scheduler
		scheduler.shutdownNow();
		try {
			if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
				scheduler.shutdownNow();
			}
		} catch (InterruptedException e) {
			scheduler.shutdownNow();
		}
		// Write test results to Excel file
		excelWriter.writeToFile();

		ExtentManager.flush();
		// Email reporting
		if(email_logs.trim().equalsIgnoreCase("y")) {
			System.out.println("Email reports will be generated and sent to the recipient");
			EmailReport email=new EmailReport("LoadTestResults");
		}
	}
}