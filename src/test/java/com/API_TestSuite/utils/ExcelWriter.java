package com.API_TestSuite.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelWriter {

	private Workbook workbook;
	private Sheet sheet;
	private List<String[]> data;
	CellStyle headerStyle;
	Font headerFont;
	File folder;
    File resultfile;
    String currentdate;
    

	public ExcelWriter(String sheetName) throws IOException {

//        currentdate = new SimpleDateFormat("dd-MMMM-yyyy").format(new Date());
        String month = LocalDate.now().getMonth().toString();
        String dayOfMonth = String.valueOf(LocalDate.now().getDayOfMonth());

        // Create "Test results/<date>" folder
        folder = new File(System.getProperty("user.dir") + File.separator+"Test results" + File.separator + month + File.separator + dayOfMonth);
        if (!folder.exists()) {
            folder.mkdirs(); // Create parent folders if needed
        }

        // Excel file path: Test results/<date>/API Test Results.xlsx
        resultfile = new File(folder.getAbsolutePath() + File.separator + "API Test Results.xlsx");

        // Sheet name with time
        String sheetTimestamp = new SimpleDateFormat("HH-mm-ss").format(new Date());
        sheetName = sheetName + "@" + sheetTimestamp;

        // If file does not exist or is empty, create a new workbook
        if (!resultfile.exists() || resultfile.length() == 0) {
            resultfile.createNewFile();
            workbook = new XSSFWorkbook();
        } else {
            FileInputStream file = new FileInputStream(resultfile);
            workbook = new XSSFWorkbook(file);
            file.close();
        }

//        // Remove sheet if it already exists
//        int sheetIndex = workbook.getSheetIndex(sheetName);
//        if (sheetIndex != -1) {
//            workbook.removeSheetAt(sheetIndex);
//        }

        // Create new sheet
        sheet = workbook.createSheet(sheetName);
        data = new ArrayList<>();

        // Set up header style
        headerStyle = workbook.createCellStyle();
        headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREEN.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
    }

	public void addRow(String[] rowData) {
		data.add(rowData);
	}

	public void writeToFile() throws IOException {
		int rowNum = 0;
		for (String[] rowData : data) {
			Row row = sheet.createRow(rowNum);
			int colNum = 0;
			for (String field : rowData) {
				Cell cell = row.createCell(colNum++);
				cell.setCellValue(field);

				// Apply header style only to the first row
				if (rowNum == 0) {
					cell.setCellStyle(headerStyle);
				}
			}
			rowNum++;
		}
		try (FileOutputStream outputStream = new FileOutputStream(resultfile)) {
			workbook.write(outputStream);
		} finally {
			workbook.close();
		}
	}
}
