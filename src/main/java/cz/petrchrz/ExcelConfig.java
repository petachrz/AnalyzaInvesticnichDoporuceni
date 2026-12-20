package cz.petrchrz;

/**
 * Configuration class for working with the Excel file.
 *
 * @author Petr Chrz
 */
public class ExcelConfig {

    /** Path to the Excel file */
    private static final String filePath = "SOURCE_FILE_NAME.xlsx";

    /** Names of the sheets containing stock target prices */
    private static final String[] TPsheetNames = { "TARGET_PRICE_SHEET_NAMES" };

    /** Names of the sheets containing historical stock price data */
    private static final String[] StocksheetNames = { "MARKET_DATA_SHEET_NAMES" };

    public static String getFilePath() {
        return filePath;
    }

    public static String[] getTPsheetNames() {
        return TPsheetNames;
    }

    public static String[] getStocksheetNames() {
        return StocksheetNames;
    }
}
