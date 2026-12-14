package com.framework.tests.dataprovider;

import com.framework.dataprovider.ExcelReader;
import com.framework.dataprovider.JsonReader;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class FrameworkDataReadersTest {
    @Test(description = "Parse a Users worksheet from an in-memory workbook and return login rows.")
    public void readsLoginRowsFromExcel() throws IOException {
        byte[] workbookBytes;
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Users");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("username");
            header.createCell(1).setCellValue("password");
            Row data = sheet.createRow(1);
            data.createCell(0).setCellValue("test@example.test");
            data.createCell(1).setCellValue("not-a-real-password");
            workbook.write(output);
            workbookBytes = output.toByteArray();
        }

        Object[][] rows = ExcelReader.readData(new ByteArrayInputStream(workbookBytes), "Users");

        Assert.assertEquals(rows.length, 1);
        Assert.assertEquals(rows[0][0], "test@example.test");
        Assert.assertEquals(rows[0][1], "not-a-real-password");
    }

    @Test(description = "Read the JSON test-data resource from the classpath.")
    public void readsJsonFromClasspath() throws IOException {
        JsonNode data = JsonReader.getJsonData();

        Assert.assertTrue(data.path("example").asBoolean());
    }

}
