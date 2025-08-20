//package com.example.utils;
//
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//
//public class ExcelUtils {
//
//    public static List<Object[]> getExcelData(String filePath, String sheetName) throws IOException {
//        List<Object[]> data = new ArrayList<>();
//
//        FileInputStream fis = new FileInputStream(filePath);
//        Workbook workbook = new XSSFWorkbook(fis);
//        Sheet sheet = workbook.getSheet(sheetName);
//        Iterator<Row> rowIterator = sheet.iterator();
//
//        while (rowIterator.hasNext()) {
//            Row row = rowIterator.next();
//            if (row.getRowNum() == 0) { // Skip the header row
//                continue;
//            }
//
//            List<Object> rowData = new ArrayList<>();
//            for (Cell cell : row) {
//                switch (cell.getCellType()) {
//                    case STRING:
//                        rowData.add(cell.getStringCellValue());
//                        break;
//                    case NUMERIC:
//                        rowData.add((int) cell.getNumericCellValue());
//                        break;
//                    case BOOLEAN:
//                        rowData.add(cell.getBooleanCellValue());
//                        break;
//                    case BLANK:
//                        rowData.add("");
//                        break;
//                    default:
//                        rowData.add(cell.getStringCellValue());
//                }
//            }
//            data.add(rowData.toArray(new Object[0]));
//        }
//
//        workbook.close();
//        fis.close();
//        return data;
//    }
//    
//    public static String getConfigValue(String filePath, String sheetName, String configKey) throws IOException {
//        FileInputStream file = new FileInputStream(filePath);
//        Workbook workbook = new XSSFWorkbook(file);
//        Sheet sheet = workbook.getSheet(sheetName);
//        Iterator<Row> rowIterator = sheet.iterator();
//        
//        while (rowIterator.hasNext()) {
//            Row row = rowIterator.next();
//            Cell keyCell = row.getCell(0);
//            Cell valueCell = row.getCell(1);
//            if (keyCell.getStringCellValue().equalsIgnoreCase(configKey)) {
//                workbook.close();
//                file.close();
//                return valueCell.getStringCellValue();
//            }
//        }
//        
//        workbook.close();
//        file.close();
//        
//        return null;
//    }
//}

package com.API_TestSuite.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.codoid.products.exception.FilloException;
import com.codoid.products.fillo.Connection;
import com.codoid.products.fillo.Fillo;
import com.codoid.products.fillo.Recordset;

public class ExcelUtils {
	private static final String FILE_PATH = "DataSheet/TestData.xlsx";
	private static final String configSheetName = "Config";
	
	public static Fillo fillo = new Fillo();

	public static List<List> getExcelData(String filePath, String sheetName) throws IOException {
		List<List> data = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(filePath);
				Workbook workbook = new XSSFWorkbook(fis)) {
			Sheet sheet = workbook.getSheet(sheetName);
//			Iterator<Row> rowIterator = sheet.iterator();

			int columnCount = sheet.getRow(0).getLastCellNum(); // get number of columns from header to read all the columns for properly aligning input data structure.

			for (int i = 1; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				if (row == null) continue;

				List<String> rowData = new ArrayList<>();
				for (int j = 0; j < columnCount; j++) {
					Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
					rowData.add(getCellValueAsString(cell));
				}
				data.add(rowData);
			}
		}

		//        while (rowIterator.hasNext()) {
		//            Row row = rowIterator.next();
		//            if (row.getRowNum() == 0) { // Skip the header row
		//                continue;
		//            }
		//
		//            List<Object> rowData = new ArrayList<>();
		//            for (Cell cell : row) {
		//                rowData.add(getCellValueAsString(cell));
		//            }
		//            data.add(rowData);
		//        }
		return data;
	}

	private static String getCellValueAsString(Cell cell) {
		switch (cell.getCellType()) {
		case STRING:
			return cell.getStringCellValue();
		case NUMERIC:
			return String.valueOf((int) cell.getNumericCellValue());
		case BOOLEAN:
			return String.valueOf(cell.getBooleanCellValue());
		case BLANK:
			return "";
		case _NONE:
			return "";
		default:
			return cell.toString();
		}
	}

	//	public static String getConfigValue(String configKey) throws IOException {
	//        try (FileInputStream file = new FileInputStream(FILE_PATH);
	//             Workbook workbook = new XSSFWorkbook(file)) {
	//
	//            Sheet sheet = workbook.getSheet(configSheetName);
	//            Iterator<Row> rowIterator = sheet.iterator();
	//            for (Row row : sheet) {
	//                Cell keyCell = row.getCell(0);
	//                Cell valueCell = row.getCell(1);
	//                if (keyCell != null && valueCell !=null &&
	//                        keyCell.getStringCellValue().trim().equalsIgnoreCase(configKey)) {
	//                    return getCellValueAsString(valueCell);
	//                }
	//            }
	//        }
	//        throw new IllegalArgumentException("Value not found in config for : " + configKey);
	//    }

	public static int getIntConfigValue(String configKey) throws IOException {
		String value = getConfigValue(configKey);
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalArgumentException("No value found for key: " + configKey);
		}
		try {
			return Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid integer for key: " + configKey + ", found: " + value);
		}
	}
	
	public static String getConfigValue(String configKey) throws IOException {
	    try (FileInputStream file = new FileInputStream(FILE_PATH);
	         Workbook workbook = new XSSFWorkbook(file)) {

	        Sheet sheet = workbook.getSheet(configSheetName);
	        DataFormatter formatter = new DataFormatter();

	        for (Row row : sheet) {
	            Cell keyCell = row.getCell(0);
	            Cell valueCell = row.getCell(1);

	            String key = formatter.formatCellValue(keyCell).trim();
	            String value = formatter.formatCellValue(valueCell).trim();

	            if (key.equalsIgnoreCase(configKey)) {
	                return value;
	            }
	        }
	    }

	    throw new IllegalArgumentException("Key not found in config: " + configKey);
	}

    public static List<Map<String, String>> readExcel(String query) throws IOException, FilloException {
        Connection con = null;
        List<Map<String, String>> data = new ArrayList<>();
        try {
            con = fillo.getConnection(FILE_PATH);
            final Recordset recordset = con.executeQuery(query);

            while (recordset.next()) {
                Map<String, String> rowData = new HashMap<>();

                // Loop through each column and get the data
                for (String columnName : recordset.getFieldNames()) {
                    String columnValue = recordset.getField(columnName);
                    rowData.put(columnName, columnValue);
                }

                // Add the row data to the list
                data.add(rowData);
            }

            recordset.close();
        } catch (FilloException e) {
            e.printStackTrace();
            throw new FilloException("Error reading Excel file: " + e.getMessage());
        } finally {
            if (con != null) {
                con.close();
            }
        }

        return data;
    }

}

