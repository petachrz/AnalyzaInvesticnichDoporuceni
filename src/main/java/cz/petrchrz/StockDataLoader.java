package cz.petrchrz;

import org.apache.poi.ss.usermodel.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Class for loading stock market data from an Excel file.
 *
 * <p>
 * Uses the Apache POI library.
 * </p>
 *
 * <p>
 * Data is loaded into a two-dimensional {@code stockData[][]} array.
 * A {@code HashMap} is built for fast lookup of market data for a specific
 * day in the array.
 * </p>
 *
 * @author Petr Chrz
 */
public class StockDataLoader {

    /** Path to the Excel file */
    private final String filePath;

    /** Name of the sheet from which data is loaded */
    private final String sheetName;

    /**
     * Market data as a two-dimensional array (sorted in descending
     * chronological order, from newest to oldest), where:
     * <ul>
     * <li><b>stockData[i][0]</b> - {@link Date} - Date</li>
     * <li><b>stockData[i][1]</b> - {@code int} - Open (opening price)</li>
     * <li><b>stockData[i][2]</b> - {@code int} - Close (closing price)</li>
     * <li><b>stockData[i][3]</b> - {@code int} - Low (daily low)</li>
     * <li><b>stockData[i][4]</b> - {@code int} - High (daily high)</li>
     * <li><b>stockData[i][5]</b> - {@code double} - Change (percentage price
     * change)</li>
     * </ul>
     */
    private Object[][] stockData;

    /**
     * Map linking dates ({@code Date}) to their corresponding row index.
     * <ul>
     * <li><b>Key</b> - {@link Date} - Date being looked up</li>
     * <li><b>Value</b> - {@code Integer} - Index corresponding to the row in the
     * {@code stockData[][]} array containing data for the given day</li>
     * </ul>
     */
    private Map<Date, Integer> dateIndexMap;

    /**
     * Creates a new {@code StockDataLoader} instance for the specified Excel
     * file and sheet.
     *
     * @param filePath  Path to the Excel file containing historical market data
     * @param sheetName Name of the sheet to read market data from
     */
    public StockDataLoader(String filePath, String sheetName) {
        this.filePath = filePath;
        this.sheetName = sheetName;
    }

    /**
     * Loads market data for the given stock from an Excel sheet and stores it
     * in a two-dimensional array.
     *
     * <p>
     * Expects data rows to be sorted in descending chronological order (from
     * newest to oldest), skipping the header row (row 0) and Excel column 1.
     * </p>
     *
     * <p>
     * Processed Excel columns and their mapping to {@code stockData}:
     * </p>
     * <ul>
     * <li>Column 0 - {@code [0]} Date</li>
     * <li>Column 2 - {@code [1]} Open (opening price)</li>
     * <li>Column 3 - {@code [2]} Close (closing price)</li>
     * <li>Column 4 - {@code [5]} Change (percentage price change)</li>
     * <li>Column 5 - {@code [3]} Low (daily low)</li>
     * <li>Column 6 - {@code [4]} High (daily high)</li>
     * </ul>
     *
     * @throws Exception if an error occurs while reading or processing the sheet
     */
    public void loadData() throws Exception {
        Sheet sheet = Utils.processSheet(filePath, sheetName);

        int firstRow = 1;
        int lastRow = sheet.getLastRowNum();
        int rowCount = lastRow - firstRow + 1;

        stockData = new Object[rowCount][6];

        for (int i = firstRow; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row == null)
                continue;

            Cell dateCell = row.getCell(0);
            Cell openCell = row.getCell(2);
            Cell closeCell = row.getCell(3);
            Cell lowCell = row.getCell(5);
            Cell highCell = row.getCell(6);
            Cell changeCell = row.getCell(4);

            if (dateCell == null || openCell == null || closeCell == null || lowCell == null || highCell == null) {
                continue;
            }

            int index = i - firstRow;

            stockData[index][0] = dateCell.getDateCellValue();
            stockData[index][1] = (int) openCell.getNumericCellValue();
            stockData[index][2] = (int) closeCell.getNumericCellValue();
            stockData[index][3] = (int) lowCell.getNumericCellValue();
            stockData[index][4] = (int) highCell.getNumericCellValue();
            stockData[index][5] = (double) changeCell.getNumericCellValue();
        }
        System.out.println("Sheet " + sheetName + " | Loaded " + rowCount + " rows of market data.");
    }

    /**
     * Creates a {@code HashMap} linking the date from the first column
     * (column A) to its row index.
     *
     * <p>
     * The map stores the date for a specific market data day as the key
     * and an integer (the index of the row containing market data for that
     * day) as the value. This avoids having to iterate through the entire
     * array when looking up and traversing specific market data.
     * </p>
     *
     * <ul>
     * <li><b>Key</b> - {@link Date} - Date being looked up</li>
     * <li><b>Value</b> - {@code Integer} - Index corresponding to the row in
     * the {@code stockData[][]} array containing data for the given day</li>
     * </ul>
     *
     * @throws Exception if an error occurs while reading or processing the sheet
     */
    public void loadDateIndexMap() throws Exception {

        Sheet sheet = Utils.processSheet(filePath, sheetName);
        dateIndexMap = new HashMap<>();

        int firstRow = 1;
        int lastRow = sheet.getLastRowNum();

        for (int i = firstRow; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row == null)
                continue;

            Cell dateCell = row.getCell(0);
            if (dateCell == null || dateCell.getCellType() != CellType.NUMERIC
                    || !DateUtil.isCellDateFormatted(dateCell)) {
                continue;
            }

            Date date = dateCell.getDateCellValue();
            dateIndexMap.put(date, i - firstRow);
        }
        System.out.println("IndexMap | Loaded " + dateIndexMap.size() + " valid dates.");
    }

    public Map<Date, Integer> getDateIndexMap() {
        return dateIndexMap;
    }

    public Object[][] getStockData() {
        return stockData;
    }
}