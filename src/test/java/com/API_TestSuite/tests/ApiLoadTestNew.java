package com.API_TestSuite.tests;

import static org.testng.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.API_TestSuite.utils.EmailReport;
import com.API_TestSuite.utils.ExcelUtils;
import com.API_TestSuite.utils.ExcelWriter;
import com.API_TestSuite.utils.ExtentManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.markuputils.MarkupHelper;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Header;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ApiLoadTestNew {

	RequestSpecification request;
	String baseURL;
	String username;
	String password;
	String cookie;
	String email_logs;
	ExcelWriter excelWriter;
	private static final int MAX_CELL_LENGTH = 32767;
	ExtentReports extent;
	ExtentTest test;
//	private static final ThreadLocal<ExtentTest> threadLocalTest = new ThreadLocal<>();

	// Action on Error Config
	String actionOnError;

	ScheduledExecutorService scheduler = Executors.newScheduledThreadPool((Runtime.getRuntime().availableProcessors())-1);
 // Scheduler initialization

	private static final List<Long> allResponseTimes = new CopyOnWriteArrayList<>();
	private static final List<Long> allStartTimes = new CopyOnWriteArrayList<>();
	private static final List<Long> allEndTimes = new CopyOnWriteArrayList<>();
	private final AtomicInteger successCount = new AtomicInteger(0);
	private final AtomicInteger failureCount = new AtomicInteger(0);


	@BeforeClass
	public void loadConfig() throws Throwable {
		extent = ExtentManager.getInstance("loadTest Extentresult");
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

		// Initialize ExcelWriter with the sheet name
		excelWriter = new ExcelWriter("LoadTestResults");
		// Add header row
		excelWriter.addRow(new String[] { "Iterations", "Thread id","Time of Execution","Response Time","Method", "Endpoint", "PathParam", "QueryParams", "Payload", "ExpectedStatus",
				"ActualStatus", "Result", "ResponseBody", "ResponseHeaders", "StatusLine" });
		System.out.println("Load Test is running");
		System.out.println("The baseURL is : " + baseURL);
		System.out.println("The username is : " + username + "\nThe password is: " + password);
		System.out.println("The cookie used is : " + cookie);
		System.out.println("Action on Error is :"+actionOnError);
		System.out.println(
				"----------------------------------------------------------------------------------------------------------------------------------------------");
	}

	@BeforeMethod
	public void setup(Object[] testData) {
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
		int delay = (int) testData[11];
		int threadcount=(int)testData[12];
		if (delay > 0) {
			try {
				System.out.println("waiting for :"+delay/threadcount+" Secs");
				TimeUnit.SECONDS.sleep(delay / threadcount);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				System.out.println("Ramp-up period interrupted: " + e.getMessage());
			}
		}
	}

	@Test(dataProvider = "loadTestData", retryAnalyzer = com.API_TestSuite.utils.RetryAnalyzer.class)
	public void testPositiveCases(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String executionTime, String expectedJsonSchema, int rampUpPeriod, int numberOfThreads, int iteration) throws Throwable {
		try {
			if(executionTime!=null && !executionTime.isEmpty())
			{
				scheduleTestExecution(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header, executionTime, expectedJsonSchema, iteration);
			}
			else
			{
				executeApiTest(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header, expectedJsonSchema, iteration);
			}
			successCount.incrementAndGet();
		} catch (Throwable e) {
			failureCount.incrementAndGet();
			System.err.println("Error scheduling test: " + e.getMessage());
			throw e;

		}
	}

	// Method to schedule the execution of the API test
	public void scheduleTestExecution(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String executionTime, String expectedJsonSchema, int iteration) throws Throwable {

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
			try {
				executeApiTest(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header, expectedJsonSchema, iteration);
			} catch (IOException e) {
//				e.printStackTrace();
			}
		}, delay, TimeUnit.MILLISECONDS);

		// Block the execution until the scheduled task is completed inside the same thread
		future.get();  // This will wait for the task to complete before moving on to the next operation inside the same thread.     
	}

	public synchronized void executeApiTest(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String expectedJsonSchema, int iteration) throws IOException {

		// Capture the current thread ID for logging
		long threadId = Thread.currentThread().threadId();

		// Capture the current time for iteration logging
		SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
		String currentTime = sdf.format(new Date());
		System.out.println(endpoint + " is going to test for " + method + " method in thread no. :"+threadId+" for iteration :"+ iteration);

		RequestSpecification reqSpec = request;
		
		File schemaFile = null;
		String requestschemaContent = null;
		if (expectedJsonSchema != null && !expectedJsonSchema.trim().isEmpty()) {
			schemaFile = Paths.get(System.getProperty("user.dir"), "Schemas/"+expectedJsonSchema).toFile();
			requestschemaContent = new String(Files.readAllBytes(schemaFile.toPath()));
		}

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
		long responseTime = 0;
		String statusLine = null;
		String responseBody = null;
		String updatedresponseBody = null;
		String result = "Failed to Execute";
		List<Header> responseHeaders = null;
		try {	
			long startTime = System.currentTimeMillis(); // ⏱️ Start timing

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

			long endTime = System.currentTimeMillis(); // ⏱️ End timing

			// Collect timings for metrics calculation
			allStartTimes.add(startTime);
			allEndTimes.add(endTime);
			responseTime = response.time();
			allResponseTimes.add(responseTime);
			actualStatus = response.getStatusCode();
			statusLine = response.getStatusLine();
			responseBody = response.getBody().asPrettyString();
			updatedresponseBody = responseBody;
			if (responseBody.length() > MAX_CELL_LENGTH) {
				updatedresponseBody = responseBody.substring(0, MAX_CELL_LENGTH - 1);
			}
			responseHeaders = response.getHeaders().asList();

			System.out.println("\nThe response for Api call in iteration :"+iteration+" for the thread no. :"+threadId+" is :");
			response.then().log().all();
			System.out.println("Response Time: "+responseTime);

			// validate the status code of the response.
			assertTrue(actualStatus >= 200 && actualStatus < 300, "Expected 2xx response but got: " + actualStatus);

			// Perform Schema Validation
			if (expectedJsonSchema != null && !expectedJsonSchema.trim().isEmpty()) {
				response.then().assertThat()
				.body(JsonSchemaValidator.matchesJsonSchema(schemaFile));
			}
			
			// validate the response time.
			assertTrue(responseTime < 2000, "Response time is too slow. Expected response time < 2000 ms, but found: " + responseTime + " ms");

			result = "PASSED";
			
		} catch (Throwable e) {
			//			System.err.println(e.getMessage());
			//			e.printStackTrace();
			result = "ERROR: " + e.getMessage();
			throw e;
		} finally {
			// Log Thread ID, Iteration and Time into Excel and Extent report
			String[] logData = new String[]{  
					"Iteration: "+iteration,
					"Thread: "+threadId,
					"Time: " + currentTime,
					"Response Time: "+responseTime,
					method, endpoint, pathParams, queryParams, payload,
					String.valueOf(expectedStatus), String.valueOf(actualStatus), result, updatedresponseBody,
					String.valueOf(responseHeaders), statusLine 
			};

			// Add the result to Excel
			synchronized (excelWriter) {
				excelWriter.addRow(logData);

				// Log in ExtentReport
				test = ExtentManager.createTest("Load Test - " + method + " " + endpoint,
						"Testing endpoint: " + endpoint + " with method: " + method);
				test.log(Status.INFO, "Thread ID: " + threadId + ", Time: " + currentTime);
				test.log(Status.INFO, "Response Status Line: " + statusLine);
				test.log(Status.INFO, "The Response time is: "+responseTime);
				if (expectedJsonSchema != null && !expectedJsonSchema.trim().isEmpty()) {
					test.generateLog(Status.INFO, MarkupHelper.createCodeBlock(requestschemaContent, responseBody));
				}
			}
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

		if (!allResponseTimes.isEmpty()) {
			Collections.sort(allResponseTimes);

			long totalTimeMillis = Collections.max(allEndTimes) - Collections.min(allStartTimes);
			double totalTimeSec = totalTimeMillis / 1000.0;
			double avgRespTime = allResponseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
			double tps = allResponseTimes.size() / totalTimeSec;

			int count = allResponseTimes.size();
			long p90 = allResponseTimes.get((int)(count * 0.90) - 1);
			long p95 = allResponseTimes.get((int)(count * 0.95) - 1);
			long p99 = allResponseTimes.get((int)(count * 0.99) - 1);

			System.out.println("\n---------------- Performance Summary ----------------");
			System.out.println("Total Requests     : " + count);
			System.out.println("Successful Requests   : " + successCount.get());
			System.out.println("Failed Requests       : " + failureCount.get());
			System.out.println("Total Time (sec)   : " + totalTimeSec);
			System.out.println("Avg. Response Time : " + avgRespTime + " ms");
			System.out.println("TPS (Throughput)   : " + tps);
			System.out.println("90th Percentile    : " + p90 + " ms");
			System.out.println("95th Percentile    : " + p95 + " ms");
			System.out.println("99th Percentile    : " + p99 + " ms");
			System.out.println("-----------------------------------------------------");

			ExtentManager.createTest("Performance Metrics","")
			.log(Status.INFO, "Total Requests: " + count)
			.log(Status.INFO, "Successful Requests   : " + successCount.get())
			.log(Status.INFO, "Failed Requests       : " + failureCount.get())
			.log(Status.INFO, "Total Time (sec): " + totalTimeSec)
			.log(Status.INFO, "Avg Response Time: " + avgRespTime + " ms")
			.log(Status.INFO, "TPS: " + tps)
			.log(Status.INFO, "90th Percentile: " + p90 + " ms")
			.log(Status.INFO, "95th Percentile: " + p95 + " ms")
			.log(Status.INFO, "99th Percentile: " + p99 + " ms");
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

	@DataProvider(name = "loadTestData" ,parallel = true)
	public static Object[][] loadTestData(ITestContext context) throws IOException {
		int threadCount = context.getCurrentXmlTest().getThreadCount();
		String iterationCountStr = context.getCurrentXmlTest().getParameter("iterations");
		int iterations = iterationCountStr != null ? Integer.parseInt(iterationCountStr) : 1;
		String rampUPPeriodStr = context.getCurrentXmlTest().getParameter("rampUpPeriod");
		int rampUpPeriod = (rampUPPeriodStr != null) ? Integer.parseInt(rampUPPeriodStr) : 0;

		Object[][] originalData = getTestData("DataSheet/TestData.xlsx", "LoadTestData");
		List<Object[]> expandedData = new ArrayList<>();

		for (int iter = 1; iter <= iterations; iter++) {
			for (Object[] row : originalData) {
				for (int i = 0; i < threadCount; i++) {	                
					Object[] newRow = Arrays.copyOf(row, row.length + 3);
					newRow[row.length] = rampUpPeriod;
					newRow[row.length + 1] = threadCount; 
					newRow[row.length + 2] = iter;
					expandedData.add(newRow);
				}
			}
		}

		return expandedData.toArray(new Object[0][]);
	}

	private static Object[][] getTestData(String filePath, String sheetName) throws IOException {
		List<List> data = ExcelUtils.getExcelData(filePath, sheetName);

		Object[][] result = new Object[data.size()][];
		for (int i = 0; i < data.size(); i++) {
			List<Object> row = data.get(i);
			result[i] = row.toArray(new Object[0]); // convert each inner list to Object[]
		}

		return result;
	}
}