
package com.API_TestSuite.utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.testng.ITestContext;
import org.testng.annotations.DataProvider;

public class TestData {

	private static final String FILE_PATH = "DataSheet/TestData.xlsx";
	private static final String POSITIVE_SHEET_NAME = "PositiveTestData";
	private static final String NEGATIVE_SHEET_NAME = "NegativeTestData";
	private static final String LOADTEST_SHEET_NAME = "LoadTestData";

	@DataProvider(name = "positiveTestData")
	public static Object[][] getPositiveTestData() throws IOException {
		Object[][] data = getTestData(FILE_PATH, POSITIVE_SHEET_NAME);
		return data;
	}
	
	@DataProvider(name = "loadTestData" ,parallel = true)
	public static Object[][] loadTestData() throws IOException {
		Object[][] data = getTestData(FILE_PATH, LOADTEST_SHEET_NAME);
		return data;
	}

	@DataProvider(name = "negativeTestData")
	public static Object[][] getNegativeTestData() throws IOException {
		Object[][] data = getTestData(FILE_PATH, NEGATIVE_SHEET_NAME);
		//        for (Object[] row : data) {
		//            System.out.println(Arrays.toString(row));
		//        }
		return data;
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

