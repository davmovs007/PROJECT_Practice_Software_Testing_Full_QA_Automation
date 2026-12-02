package framework.utils;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Apache POI utility for reading Excel (.xlsx) test data sheets from the classpath.
 */
public final class ExcelUtils {

    private ExcelUtils() {
    }

    public static List<Map<String, String>> readSheet(String classpathResource, String sheetName) {
        List<Map<String, String>> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream(classpathResource)) {
            if (is == null) {
                throw new IllegalArgumentException("Excel resource not found: " + classpathResource);
            }
            try (Workbook workbook = new XSSFWorkbook(is)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    throw new IllegalArgumentException("Sheet not found: " + sheetName);
                }
                Row headerRow = sheet.getRow(0);
                if (headerRow == null) {
                    return rows;
                }
                int colCount = headerRow.getLastCellNum();
                List<String> headers = new ArrayList<>();
                for (int c = 0; c < colCount; c++) {
                    headers.add(formatter.formatCellValue(headerRow.getCell(c)).trim());
                }
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) {
                        continue;
                    }
                    Map<String, String> rowData = new LinkedHashMap<>();
                    for (int c = 0; c < colCount; c++) {
                        Cell cell = row.getCell(c);
                        rowData.put(headers.get(c), cell == null ? "" : formatter.formatCellValue(cell).trim());
                    }
                    rows.add(rowData);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read Excel resource " + classpathResource, e);
        }
        return rows;
    }
}
