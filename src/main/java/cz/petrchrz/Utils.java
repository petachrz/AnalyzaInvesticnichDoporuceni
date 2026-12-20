package cz.petrchrz;

import org.apache.poi.ss.usermodel.*;
import java.io.File;
import java.io.FileInputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Utility class for working with Excel files and date values.
 *
 * @author Petr Chrz
 */
public class Utils {

    /** Definition of time units */
    public enum TimeUnit {
        DAY, YEAR
    }

    /** Formatter instance for date values (dd-MMM-yyyy format) */
    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy",
            new Locale.Builder().setLanguage("cs").setRegion("CZ").build());

    /**
     * Loads and processes the requested sheet from an Excel file.
     *
     * @param filePath  Path to the Excel file
     * @param sheetName Name of the specific sheet in the file
     * @return The processed Excel sheet
     * @throws Exception If a sheet with the given name does not exist or the file
     *                   cannot be read
     */
    public static Sheet processSheet(String filePath, String sheetName) throws Exception {
        try (FileInputStream fis = new FileInputStream(new File(filePath));
                Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new Exception("Sheet " + sheetName + " does not exist in the file.");
            }
            return sheet;
        }
    }

    /**
     * Shifts the given date by a specified number of days or years.
     *
     * @param date   The initial date
     * @param unit   The time unit (DAY or YEAR)
     * @param amount The number of units to shift the date by (can be positive or
     *               negative)
     * @return The new date shifted by the specified number of days/years
     * @throws IllegalArgumentException If an unknown time unit is provided
     */
    public static Date calculateDate(Date date, TimeUnit unit, int amount) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        switch (unit) {
            case DAY:
                calendar.add(Calendar.DAY_OF_MONTH, amount);
                break;
            case YEAR:
                calendar.add(Calendar.YEAR, amount);
                break;
            default:
                throw new IllegalArgumentException("Unknown time unit: " + unit);
        }
        return calendar.getTime();
    }

    /**
     * Returns the shared {@link SimpleDateFormat} instance.
     *
     * @return The date formatter configured for Czech locale (dd-MMM-yyyy)
     */
    public static SimpleDateFormat getSimpleDateFormat() {
        return sdf;
    }
}