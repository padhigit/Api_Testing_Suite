package com.API_TestSuite.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.assertEquals;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.testng.AssertJUnit;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.API_TestSuite.utils.EmailReport;
import com.API_TestSuite.utils.ExcelUtils;
import com.API_TestSuite.utils.ExcelWriter;
import com.API_TestSuite.utils.ExtentManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.http.Header;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class NegativeTests {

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
	JsonPath json;
	Map<Object, Object> responseBodyAsMap;
	ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1); // Scheduler initialization

	@BeforeClass
	public void loadConfig() throws Throwable {
		extent = ExtentManager.getInstance("negativeTest ExtentResult");
		try {
			baseURL = ExcelUtils.getConfigValue("baseURL");
			username = ExcelUtils.getConfigValue("username");
			password = ExcelUtils.getConfigValue("password");
			cookie = ExcelUtils.getConfigValue("cookie");
			email_logs = ExcelUtils.getConfigValue("email_logs");
		} catch (Throwable e) {
			System.err.println(e.getMessage());
			//			e.printStackTrace();
		}

		// Initialize ExcelWriter with the sheet name
		excelWriter = new ExcelWriter("NegativeTestResults");

		// Add header row
		excelWriter.addRow(new String[] { "Time of Execution","Response Time","Method", "Endpoint", "PathParam", "QueryParams", "Payload", "ExpectedStatus",
				"ActualStatus", "Result", "ResponseBody", "ResponseHeaders", "StatusLine" });
		System.out.println("Negative Test is running");
		System.out.println("The baseURL is : " + baseURL);
		System.out.println("The username is : " + username + "\nThe password is: " + password);
		System.out.println("The cookie used is : " + cookie);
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

	@Test(dataProvider = "negativeTestData", dataProviderClass = com.API_TestSuite.utils.TestData.class)
	public void testPositiveCases(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String executionTime) throws Throwable {
		test = ExtentManager.createTest("Negative Test - " + method + " " + endpoint,
				"Testing endpoint: " + endpoint + " with method: " + method);

		System.out.println(endpoint + " is going to test for " + method + " method");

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
//			e.printStackTrace();
			test.log(Status.FAIL, "Error scheduling test: " + e.getMessage());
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
		ScheduledFuture<?> future = null;
		try {
			future = scheduler.schedule(() -> {
				try {
					executeApiTest(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header);
				} catch (Throwable e) {
					//				e.printStackTrace();
				}		
			}, delay, TimeUnit.MILLISECONDS);
		} catch (Exception e) {
//			e.printStackTrace();
			throw e;			
		}

		// Block the execution until the scheduled task is completed
		future.get();  // This will wait for the task to complete before moving on to the next data set      
	}

	public void executeApiTest(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header){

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
		long responseTime = 0;
		String statusLine = null;
		String responseBody = null;
		String updatedresponseBody = null;
		String result = "Failed to Execute";
		List<Header> responseHeaders = null;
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
			updatedresponseBody = responseBody;
			if (responseBody.length() > MAX_CELL_LENGTH) {
				updatedresponseBody = responseBody.substring(0, MAX_CELL_LENGTH - 1);
			}
			responseHeaders = response.getHeaders().asList();

			System.out.println("The response is :");
			response.then().log().all();


			// validate the status code of the response
			assertFalse(actualStatus >= 200 && actualStatus < 300, "Expected failure but got 2xx status: " + actualStatus);
			assertEquals(String.valueOf(actualStatus), expectedStatus);

			// validate the response time.
			assertTrue(responseTime < 2000, "Response time is too slow. Expected response time < 2000 ms, but found: " + responseTime + " ms");

			result = "PASSED";
			test.log(Status.PASS, "Test passed");
			test.log(Status.INFO, "Response Status Line: " + statusLine);
			test.log(Status.INFO, "The Response time is: "+responseTime);
		} catch (Throwable e) {
			System.err.println(e.getMessage());
			//			e.printStackTrace();
			result = "ERROR: " + e.getMessage();
			test.log(Status.FAIL, "Test failed: " + e.getMessage());
			test.log(Status.INFO, "Response Status Line: " + statusLine);
			test.log(Status.INFO, "The Response time is: "+responseTime);
			throw e;
		} finally {
			// Add result to Excel
			synchronized (excelWriter) {
				excelWriter.addRow(new String[] { "Time: " + currentTime, "Response Time: "+responseTime, method, endpoint, pathParams, queryParams, payload,
						String.valueOf(expectedStatus), String.valueOf(actualStatus), result, updatedresponseBody,
						String.valueOf(responseHeaders), statusLine });
			}

		}	
	}

	@AfterClass
	public void tearDown() throws Throwable {
		// Write test results to Excel file
		excelWriter.writeToFile();
		ExtentManager.flush();
		if(email_logs.trim().equalsIgnoreCase("y")) {
			System.out.println("Email reports will be generated and sent to the recipient");
			EmailReport email=new EmailReport("NegativeTestResults");
		}
	}
}
