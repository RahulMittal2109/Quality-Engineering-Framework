package com.framework.dataprovider;

import com.framework.dataprovider.ExcelReader;
import org.testng.annotations.DataProvider;

import java.io.IOException;

public class LoginDataProvider {
    @DataProvider(name = "validUserData")
    public Object[][] validUserData() throws IOException {
        return rowReferences("ValidUser");
    }

    @DataProvider(name = "invalidUserData")
    public Object[][] invalidUserData() throws IOException {
        return rowReferences("InvalidUser");
    }

    public static String[] credentialsAt(String sheetName, int rowIndex) throws IOException {
        Object[][] rows = ExcelReader.getData(sheetName);
        if (rowIndex < 0 || rowIndex >= rows.length) {
            throw new IndexOutOfBoundsException(
                    "No credential row " + rowIndex + " in worksheet " + sheetName);
        }
        return new String[]{(String) rows[rowIndex][0], (String) rows[rowIndex][1]};
    }

    private Object[][] rowReferences(String sheetName) throws IOException {
        int rowCount = ExcelReader.getData(sheetName).length;
        Object[][] rowReferences = new Object[rowCount][2];
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            rowReferences[rowIndex] = new Object[]{sheetName, rowIndex};
        }
        return rowReferences;
    }
}
