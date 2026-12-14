package com.framework.dataprovider;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.usermodel.DataFormatter;

import java.io.InputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    public static Object[][] getData(String sheetName) throws IOException {
        InputStream input = ExcelReader.class.getClassLoader()
                .getResourceAsStream("testdata/users.xlsx");
        if (input == null) {
            throw new IOException("Missing classpath resource: testdata/users.xlsx");
        }
        try (input) {
            return readData(input, sheetName);
        }
    }

    public static Object[][] readData(InputStream input, String sheetName) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IOException("Worksheet not found: " + sheetName);
            }

            DataFormatter formatter = new DataFormatter();
            List<Object[]> rows = new ArrayList<>();
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                var row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                String username = formatter.formatCellValue(row.getCell(0));
                String password = formatter.formatCellValue(row.getCell(1));
                if (username.isBlank() && password.isBlank()) {
                    continue;
                }
                if (username.isBlank() || password.isBlank()) {
                    throw new IOException("Incomplete login data in worksheet row " + (rowIndex + 1));
                }
                rows.add(new Object[]{username, password});
            }
            if (rows.isEmpty()) {
                throw new IOException("No login data found in worksheet: " + sheetName);
            }
            return rows.toArray(new Object[0][]);
        }
    }
}
