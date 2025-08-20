package com.API_TestSuite.tests;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;
import org.testng.Assert;
import org.testng.AssertJUnit;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

import com.API_TestSuite.utils.ExcelUtils;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ConcurrentApiTestNew {

    private CloseableHttpClient httpClient;
    private PoolingHttpClientConnectionManager connManager;
    private static ExtentReports extentReports;
    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    private ScheduledExecutorService scheduler;
    HttpUriRequest request;
    String baseURL;
	String username;
	String password;
	String cookie;
	String email_logs;
	private static int numberOfThreads;
	int loopCount;
	int rampUpPeriod;
	String actionOnError;

	private static final AtomicInteger totalTestsExecuted = new AtomicInteger(0);
	private static final AtomicInteger totalPassed = new AtomicInteger(0);
	private static final AtomicInteger totalFailed = new AtomicInteger(0);

	 @BeforeSuite
	    public void setupSuite() {
	    
	    	ExtentSparkReporter spark = new ExtentSparkReporter("loadtest/loadTestReports.html");
	    	extentReports = new ExtentReports();
	    	extentReports.attachReporter(spark);
	        connManager = new PoolingHttpClientConnectionManager();
	        connManager.setMaxTotal(100);
	        connManager.setDefaultMaxPerRoute(20);
	        httpClient = HttpClients.custom().setConnectionManager(connManager).build();
	    }

    @BeforeClass
    public void loadconfig() throws Throwable {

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
				numberOfThreads = ExcelUtils.getIntConfigValue("numberOfThreads");
			} catch (IOException e) {
				e.printStackTrace();
			}
			try {
				loopCount = ExcelUtils.getIntConfigValue("loopCount");
			} catch (IOException e) {
				e.printStackTrace();
			}
			
			scheduler = Executors.newScheduledThreadPool(numberOfThreads);
	        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
	            System.out.println("Shutting down executor...");
	            scheduler.shutdown();
	            try {
	                if (!scheduler.awaitTermination(30, TimeUnit.SECONDS)) {
	                    scheduler.shutdownNow();
	                }
	            } catch (InterruptedException e) {
	                scheduler.shutdownNow();
	            }
	        }));
    }

    @Test(dataProvider = "loadTestData", dataProviderClass = com.API_TestSuite.utils.TestData.class, retryAnalyzer = com.API_TestSuite.utils.RetryAnalyzer.class)
    public void apiTest(String method, String endpoint, String pathParams, String queryParams,
			String formParams, String payload, String expectedStatus, String filePath, String header, String executionTime) {
        extentTest.set(extentReports.createTest("Load Test - " + method + " " + endpoint,
				"Testing endpoint: " + endpoint + " with method: " + method));

        System.out.println("Thread ID: " + Thread.currentThread().getId() + " executing test for: " + method + " " + endpoint);

        request = createRequest(method, endpoint, pathParams, queryParams, formParams, payload, expectedStatus, filePath, header);

        try {
            HttpResponse response = httpClient.execute(request);
            int statusCode = response.getStatusLine().getStatusCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            System.out.println("Thread ID: " + Thread.currentThread().getId() + " - Status Code: " + statusCode);
            extentTest.get().info("Thread ID: " + Thread.currentThread().getId() + " - Status Code: " + statusCode);
            AssertJUnit.assertEquals(statusCode, 200);
        } catch (IOException e) {
            Assert.fail("Request failed: " + e.getMessage());
            AssertJUnit.fail("Request failed");
        }
    }

    public HttpUriRequest createRequest(String method, String endpoint, String pathParams, String queryParams,
                                        String formParams, String payload, String expectedStatus,
                                        String filePath, String header) {
        try {
            if (pathParams != null && !pathParams.isEmpty()) {
                String[] pathParamsArray = pathParams.split("&");
                for (String pathParam : pathParamsArray) {
                    String[] keyValue = pathParam.split("=");
                    if (keyValue.length == 2) {
                        endpoint = endpoint.replace("{" + keyValue[0] + "}", keyValue[1]);
                    }
                }
            }

            URIBuilder uriBuilder = new URIBuilder(baseURL + endpoint);
            if (queryParams != null && !queryParams.isEmpty()) {
                String[] queryParamsArray = queryParams.split("&");
                for (String queryParam : queryParamsArray) {
                    String[] keyValue = queryParam.split("=");
                    if (keyValue.length == 2) {
                        uriBuilder.addParameter(keyValue[0], keyValue[1]);
                    }
                }
            }
            URI uri = uriBuilder.build();

            HttpUriRequest request;

            switch (method.toUpperCase()) {
                case "GET":
                    request = new HttpGet(uri);
                    break;
                case "DELETE":
                    request = new HttpDelete(uri);
                    break;
                case "POST": {
                    HttpPost post = new HttpPost(uri);
                    HttpEntity entity = createEntity(formParams, payload, filePath);
                    if (entity != null) post.setEntity(entity);
                    request = post;
                    break;
                }
                case "PUT": {
                    HttpPut put = new HttpPut(uri);
                    HttpEntity entity = createEntity(formParams, payload, filePath);
                    if (entity != null) put.setEntity(entity);
                    request = put;
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported method: " + method);
            }

            if (header != null && !header.isEmpty()) {
                request.addHeader("Accept", "application/json");
                request.addHeader("Content-Type", "application/json");
                String[] headers = header.split("&");
                for (String h : headers) {
                    String[] keyValue = h.split("=", 2);
                    if (keyValue.length == 2) {
                        request.addHeader(keyValue[0].trim(), keyValue[1].trim());
                    }
                }
            }

            return request;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private HttpEntity createEntity(String formParams, String payload, String filePath) {
        try {
            if (filePath != null && !filePath.isEmpty()) {
                File file = new File(filePath);
                if (file.exists()) {
                    return MultipartEntityBuilder.create()
                            .addPart("file", new FileBody(file))
                            .build();
                }
            }

            if (payload != null && !payload.trim().isEmpty()) {
                return new StringEntity(payload, ContentType.APPLICATION_JSON);
            }

            if (formParams != null && !formParams.isEmpty()) {
                List<BasicNameValuePair> params = new ArrayList<>();
                String[] formParamsArray = formParams.split("&");
                for (String formParam : formParamsArray) {
                    String[] keyValue = formParam.split("=");
                    if (keyValue.length == 2) {
                        params.add(new BasicNameValuePair(keyValue[0], keyValue[1]));
                    }
                }
                return new UrlEncodedFormEntity(params);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean shouldRunNow(LocalTime scheduledTime) {
        LocalTime now = LocalTime.now();
        if (scheduledTime.isBefore(now)) {
            return true;
        }
        return Duration.between(now, scheduledTime).toMinutes() < 5;
    }

	@AfterMethod
    public void tearDown(ITestResult result) {
        totalTestsExecuted.incrementAndGet();

        if (result.getStatus() == ITestResult.FAILURE) {
            totalFailed.incrementAndGet();
            extentTest.get().fail(result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            totalPassed.incrementAndGet();
            extentTest.get().pass("Test passed");
        }
        extentReports.flush();
    }

    @AfterSuite
    public void cleanup() throws IOException {
        httpClient.close();
        connManager.shutdown();

        StringBuilder summary = new StringBuilder();
        summary.append("\n=== Execution Summary ===\n");
        summary.append("Configured Threads: ").append(numberOfThreads).append("\n");
        summary.append("Total Tests Executed: ").append(totalTestsExecuted.get()).append("\n");
        summary.append("Total Passed: ").append(totalPassed.get()).append("\n");
        summary.append("Total Failed: ").append(totalFailed.get()).append("\n");

        System.out.println(summary);

        ExtentTest summaryTest = extentReports.createTest("Execution Summary");
        summaryTest.info("Configured Threads: " + numberOfThreads);
        summaryTest.info("Total Tests Executed: " + totalTestsExecuted.get());
        summaryTest.info("Total Passed: " + totalPassed.get());
        summaryTest.info("Total Failed: " + totalFailed.get());

        extentReports.flush();
    }
}
