package cz.petrchrz;

import org.apache.poi.ss.usermodel.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Class for loading stock target prices and related information from an Excel
 * file.
 *
 * <p>
 * Uses the Apache POI library.
 * </p>
 *
 * <p>
 * Data is stored in the {@code targetDates[]}, {@code targetPrices[]}, and
 * {@code companies[]} arrays.
 * </p>
 *
 * @author Petr Chrz
 */
public class TargetPricesLoader {

    /** Path to the Excel file containing target prices */
    private final String filePath;

    /** Name of the sheet in the Excel file from which data is loaded */
    private final String sheetName;

    /** Array containing the publication dates of the target prices */
    private Date[] targetDates;

    /** Array containing the target prices */
    private int[] targetPrices;

    /**
     * Array containing the names of the analyst firms or brokerages that issued the
     * target prices
     */
    private String[] companies;

    /** Formatter instance for dates parsed from the Excel file */
    private final SimpleDateFormat sdf;

    /**
     * Creates a new loader for reading target prices from the specified Excel
     * sheet.
     *
     * @param filePath  Path to the Excel file containing target prices
     * @param sheetName Name of the sheet to read from
     */
    public TargetPricesLoader(String filePath, String sheetName) {
        this.filePath = filePath;
        this.sheetName = sheetName;
        this.sdf = Utils.getSimpleDateFormat();
    }

    /**
     * Loads target prices from an Excel file and stores them in internal arrays.
     *
     * <p>
     * Processes the following columns:
     * </p>
     * <ul>
     * <li>Column 0: Target price publication date</li>
     * <li>Column 1: Analyst firm or brokerage issuing the target price</li>
     * <li>Column 4: Target stock price</li>
     * </ul>
     *
     * @throws Exception If the Excel file or sheet cannot be read
     */
    public void loadTargetPrices() throws Exception {
        Sheet sheet = Utils.processSheet(filePath, sheetName);

        int firstRow = 1;
        int lastRow = sheet.getLastRowNum();
        int rowCount = lastRow - firstRow + 1;

        targetDates = new Date[rowCount];
        targetPrices = new int[rowCount];
        companies = new String[rowCount];

        for (int i = firstRow; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row == null)
                continue;

            Cell dateCell = row.getCell(0);
            Cell priceCell = row.getCell(4);
            Cell companyCell = row.getCell(1);

            if (dateCell == null || priceCell == null || companyCell == null) {
                continue;
            }

            int index = i - firstRow;

            try {
                targetDates[index] = sdf.parse(dateCell.toString());
            } catch (ParseException e) {
                System.err.println("Error parsing date on row " + (i + 1) + ": " + dateCell.toString());
                targetDates[index] = null;
            }

            targetPrices[index] = (int) priceCell.getNumericCellValue();
            companies[index] = (String) companyCell.getStringCellValue();
        }

        System.out.println("Sheet " + sheetName + " | Loaded " + rowCount + " target prices.");
    }

    public Date[] getTargetDates() {
        return targetDates;
    }

    public int[] getTargetPrices() {
        return targetPrices;
    }

    public String[] getCompanies() {
        return companies;
    }
}
