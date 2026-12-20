package cz.petrchrz;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Main class for analyzing target prices.
 *
 * <p>
 * Core methods:
 * </p>
 * <ul>
 * <li>{@link #analyze()}: Runs the complete analysis of target prices and
 * market data (finds relevant indexes, calculates the number of trading days,
 * checks whether the target price was reached, and calculates supplementary
 * statistics).</li>
 * <li>{@link #checkTargetPrice(int, int)}: Determines whether the target price
 * was reached.</li>
 * <li>{@link #calculateStats(int, int)}: Calculates supplementary metrics
 * (high, low, average prices, and volatility) and stores them in
 * {@link AnalysisResult}.</li>
 * </ul>
 *
 * <p>
 * Analysis results are stored in an {@link AnalysisResult} object and
 * exported to CSV using a {@link CsvWriter} instance.
 * </p>
 *
 * @author Petr Chrz
 */
public class TargetPricesAnalysis {
    /** Array containing target price publication dates */
    private Date[] targetDates;
    /** Array containing target prices */
    private int[] targetPrices;
    /** Array containing names of analyst firms/brokerages */
    private String[] companies;
    // === Index 0 in targetDates corresponds to index 0 in targetPrices and
    // companies ===

    /**
     * Represents market data (sorted in descending chronological order, from
     * newest to oldest), where:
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

    /** Object for writing results to a CSV file */
    private final CsvWriter csv;

    /** Object for storing analysis results */
    private final AnalysisResult result;

    /** Object for formatting date and time values */
    private final SimpleDateFormat sdf;

    /**
     * Index of the target price currently being processed (corresponds to
     * elements in {@code targetDates}, {@code targetPrices}, and {@code companies})
     */
    private Integer targetIndex;

    /**
     * Starting index in the array (corresponds to the first relevant day of
     * the analyzed period)
     */
    private Integer startIndex;

    /**
     * Ending index in the array (corresponds to the last relevant day of
     * the analyzed period)
     */
    private Integer finalIndex;

    /** Temporary variable for finding the nearest date */
    private Date tempDate;

    /**
     * Latest allowed target price expiration date ({@code finalDate}) included in
     * the analysis
     */
    private final Date limitDate;

    /** Temporary index for date lookup */
    private Integer findIndex;

    /** Target price issue date */
    private Date startDate;

    /** Nominal expiration date (one year after startDate) */
    private Date finalDate;

    /**
     * Creates a new {@code TargetPricesAnalysis} instance with the required
     * CSV writer and result container.
     *
     * <p>
     * Initializes the date formatter via {@link Utils#getSimpleDateFormat()}
     * and sets the hardcoded analysis cutoff date ({@code limitDate}) to
     * {@code "01-úno-2025"} (February 1, 2025).
     * </p>
     *
     * @param csvWriter Writer used to export analysis results to a CSV file
     * @param result    Container object storing results for the current target
     *                  price
     * @throws RuntimeException if parsing {@code limitDate} fails
     */
    public TargetPricesAnalysis(CsvWriter csvWriter, AnalysisResult result) {
        this.result = result;
        this.csv = csvWriter;
        this.sdf = Utils.getSimpleDateFormat();

        try {
            this.limitDate = sdf.parse("01-úno-2025");
        } catch (ParseException e) {
            throw new RuntimeException("Error during parsing limitDate: " + e.getMessage(), e);
        }
    }

    /**
     * Sets target price input data using parallel arrays of matching lengths.
     *
     * @param dates     Publication dates of the target prices
     * @param prices    Target prices
     * @param companies Names of the analyst firms/brokerages
     */
    public void setTargetData(Date[] dates, int[] prices, String[] companies) {
        this.targetDates = dates;
        this.targetPrices = prices;
        this.companies = companies;
    }

    public Date[] getTargetDates() {
        return targetDates;
    }

    public int[] getTargetPrices() {
        return targetPrices;
    }

    /**
     * Sets the historical market data array (expected in descending
     * chronological order, from newest to oldest) with columns ordered as:
     * {@code [0] Date, [1] Open, [2] Close, [3] Low, [4] High, [5] Change (%)}.
     *
     * @param data 2D array of daily stock market data
     */
    public void setStockData(Object[][] data) {
        this.stockData = data;
    }

    public Object[][] getStockData() {
        return stockData;
    }

    public void setDateIndexMap(Map<Date, Integer> map) {
        this.dateIndexMap = map;
    }

    /**
     * Runs the target price analysis.
     *
     * <p>
     * Sequentially calls helper methods for data validation, finding
     * indexes, checking whether the target price was reached, calculating
     * statistics, and writing the results to CSV.
     * </p>
     */
    public void analyze() {

        try {
            if (!validateData()) {
                return;
            }

            for (int targetIndex = 0; targetIndex < targetDates.length; targetIndex++) {

                this.targetIndex = targetIndex;
                this.startDate = targetDates[targetIndex];
                this.finalDate = Utils.calculateDate(startDate, Utils.TimeUnit.YEAR, 1);

                if (finalDate.after(limitDate)) {
                    continue;
                }

                findIndexes(targetIndex, startDate, finalDate);

                if ((int) targetPrices[targetIndex] == (int) stockData[startIndex][1]) {
                    continue;
                }

                calculateDays(startIndex, finalIndex);
                checkTargetPrice(startIndex, finalIndex);
                calculateStats(startIndex, finalIndex);
                csv.writeData(result.toCsv() + ";" + result.csvAddStats());
            }

        } catch (Exception e) {
            System.err.println("Error during analysis: " + e.getMessage());
        }
    }

    /**
     * Determines whether the target price was reached during the period
     * defined by the specified indexes.
     *
     * @param startIndex Starting index in the {@code stockData} array
     *                   (corresponds to the first analyzed day)
     * @param finalIndex Ending index in the {@code stockData} array
     *                   (corresponds to the last analyzed day)
     */
    public void checkTargetPrice(int startIndex, int finalIndex) {
        if (!validateIndexes(startIndex, finalIndex))
            return;

        int targetPrice = targetPrices[targetIndex];
        int days = 0;

        if (targetPrice < (int) stockData[startIndex][1]) {

            for (int i = startIndex; i >= finalIndex; i--) {
                if ((int) stockData[i][3] <= targetPrice) {

                    sendResult(targetDates[targetIndex], targetPrice, companies[targetIndex],
                            "Nižší", (int) stockData[startIndex][1],
                            true, (Date) stockData[i][0], days,
                            targetPrice, (int) stockData[finalIndex][2]);
                    return;
                }
                days++;
            }
            sendResult(targetDates[targetIndex], targetPrice, companies[targetIndex],
                    "Nižší", (int) stockData[startIndex][1],
                    false, (Date) stockData[finalIndex][0], days,
                    (int) stockData[finalIndex][2], (int) stockData[finalIndex][2]);
        } else {
            for (int i = startIndex; i >= finalIndex; i--) {

                if ((int) stockData[i][4] >= targetPrice) {

                    sendResult(targetDates[targetIndex], targetPrice, companies[targetIndex],
                            "Vyšší", (int) stockData[startIndex][1],
                            true, (Date) stockData[i][0], days,
                            targetPrice, (int) stockData[finalIndex][2]);
                    return;
                }
                days++;
            }
            sendResult(targetDates[targetIndex], targetPrice, companies[targetIndex],
                    "Vyšší", (int) stockData[startIndex][1],
                    false, (Date) stockData[finalIndex][0], days,
                    (int) stockData[finalIndex][2], (int) stockData[finalIndex][2]);
        }
    }

    /**
     * Calculates supplementary statistics (high, low, average prices, and
     * volatility) for market data in the analyzed period.
     *
     * @param startIndex Starting index in the {@code stockData} array
     *                   (corresponds to the first analyzed day)
     * @param finalIndex Ending index in the {@code stockData} array
     *                   (corresponds to the last analyzed day)
     */
    public void calculateStats(int startIndex, int finalIndex) {

        if (!validateIndexes(startIndex, finalIndex))
            return;

        int maxHigh = Integer.MIN_VALUE, minLow = Integer.MAX_VALUE;
        Date maxHighDate = null, minLowDate = null;
        double sumOpen = 0, sumClose = 0;
        int count = 0;

        for (int i = startIndex; i >= finalIndex; i--) {
            Date date = (Date) stockData[i][0];
            int open = (int) stockData[i][1];
            int close = (int) stockData[i][2];
            int low = (int) stockData[i][3];
            int high = (int) stockData[i][4];

            sumOpen += open;
            sumClose += close;

            if (high > maxHigh) {
                maxHigh = high;
                maxHighDate = date;
            }

            if (low < minLow) {
                minLow = low;
                minLowDate = date;
            }

            count++;
        }

        double avgOpen = count > 0 ? sumOpen / count : 0;
        double avgClose = count > 0 ? sumClose / count : 0;
        double volatility = calculateVolatility(startIndex, finalIndex);

        sendStats(avgOpen, avgClose, volatility, maxHigh, minLow, maxHighDate, minLowDate);
    }

    /**
     * Calculates volatility during the analyzed period.
     *
     * <p>
     * Uses the sample standard deviation of percentage changes
     * (Change column).
     * </p>
     *
     * @param startIndex Starting index in the {@code stockData} array
     *                   (corresponds to the first analyzed day)
     * @param finalIndex Ending index in the {@code stockData} array
     *                   (corresponds to the last analyzed day)
     * @return Volatility of the analyzed period in %
     */
    private double calculateVolatility(int startIndex, int finalIndex) {

        if (!validateIndexes(startIndex, finalIndex))
            return 0;

        double sum = 0, sumSquaredDiff = 0;
        int count = 0;

        for (int i = startIndex; i >= finalIndex; i--) {
            double percentChange = (double) stockData[i][5];
            sum += percentChange;
            count++;
        }

        if (count < 2)
            return 0;

        double mean = sum / count;

        for (int i = startIndex; i >= finalIndex; i--) {
            double percentChange = (double) stockData[i][5];
            sumSquaredDiff += Math.pow(percentChange - mean, 2);
        }
        return Math.sqrt(sumSquaredDiff / (count - 1));
    }

    /**
     * Determines the number of trading days in the analyzed period.
     *
     * @param startIndex Starting index in the {@code stockData[][]} array
     *                   (corresponds to the first analyzed day)
     * @param finalIndex Ending index in the {@code stockData[][]} array
     *                   (corresponds to the last analyzed day)
     */
    private void calculateDays(int startIndex, int finalIndex) {

        if (!validateIndexes(startIndex, finalIndex))
            return;

        int count = 0;
        for (int i = startIndex; i >= finalIndex; i--) {
            count++;
        }
        result.setDays(count);
    }

    /**
     * Finds the corresponding indexes in {@code dateIndexMap} based on the
     * given start and end dates. If data for a specific day does not exist,
     * calls {@code findNearestDateIndex} to find the next available trading day.
     *
     * @param Index     Index of the target price (corresponds to the index in
     *                  {@code targetPrices[]})
     * @param startDate Start date of the analyzed period
     * @param finalDate End date (one year later) of the analyzed period
     */
    private void findIndexes(int Index, Date startDate, Date finalDate) {

        try {
            if (Index < 0 || Index >= targetDates.length) {
                System.err.println("Invalid target price index.");
                return;
            }

            boolean finalDateFound = false;

            this.startIndex = dateIndexMap.get(startDate);
            this.finalIndex = dateIndexMap.get(finalDate);

            if (startIndex == null) {
                this.startIndex = findNearestDateIndex(startDate, 1);
            }

            if (finalIndex == null) {
                this.finalIndex = findNearestDateIndex(finalDate, 1);
                result.setFinalDate((Date) stockData[finalIndex][0]);
                finalDateFound = true;
            }

            if (!finalDateFound) {
                result.setFinalDate(finalDate);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * Searches for the nearest available index in {@code dateIndexMap} from the
     * given date. Steps forward or backward by the specified number of days
     * until a matching entry is found.
     *
     * @param date Starting date for the search
     * @param step Step size in days (positive or negative) to move forward or
     *             backward
     * @return The found {@code Integer} index
     */
    private Integer findNearestDateIndex(Date date, int step) {
        tempDate = date;
        findIndex = dateIndexMap.get(tempDate);

        while (findIndex == null) {
            tempDate = Utils.calculateDate(tempDate, Utils.TimeUnit.DAY, step);
            findIndex = dateIndexMap.get(tempDate);
        }

        return findIndex;
    }

    /**
     * Stores the target price data and corresponding analysis results
     * in the {@code AnalysisResult} object.
     *
     * @param targetDate          Publication date of the target price
     * @param targetPrice         Target price
     * @param company             Name of the analyst firm/brokerage
     * @param currrentTargetPrice String {@code "Nižší"} (lower) or {@code "Vyšší"}
     *                            (higher)
     *                            based on the relation between the target and
     *                            opening price
     * @param openPrice           Opening price on the publication date (or the next
     *                            trading day if it is not a trading day)
     * @param targetReached       Whether the target price was reached
     * @param reachedDate         Date when the target price was reached or the last
     *                            valid day of the observed period if not reached
     * @param daysToReach         Number of trading days to reach the target price,
     *                            or the total number of trading days in the
     *                            observed period if not reached
     * @param profit              Exit price used for the return calculation (the
     *                            target price if reached, otherwise the closing
     *                            price on the last day of the period)
     * @param closePrice          Closing price at the end of the period
     */
    private void sendResult(Date targetDate, int targetPrice, String company, String currrentTargetPrice, int openPrice,
            boolean targetReached, Date reachedDate, int daysToReach, int profit, int closePrice) {
        result.setTargetDate(targetDate);
        result.setTargetPrice(targetPrice);
        result.setCompany(company);
        result.setPrediction(currrentTargetPrice);
        result.setOpenPrice(openPrice);
        result.setClosePrice(closePrice);
        result.setTargetReached(targetReached);
        result.setReachedDate(reachedDate);
        result.setDaysToReach(daysToReach);
        result.setProfit(profit);
    }

    /**
     * Populates the {@code AnalysisResult} object with supplementary metrics
     * (average prices, volatility, high, and low).
     *
     * @param avgOpenPrice  Average opening price during the analyzed period
     * @param avgClosePrice Average closing price during the analyzed period
     * @param volatility    Calculated volatility (%) during the analyzed period
     * @param max           Highest price reached during the analyzed period
     * @param min           Lowest price reached during the analyzed period
     * @param maxDate       Date when the maximum price was reached
     * @param minDate       Date when the minimum price was reached
     */
    private void sendStats(double avgOpenPrice, double avgClosePrice, double volatility, int max, int min, Date maxDate,
            Date minDate) {
        result.setAvgOpenPrice(avgOpenPrice);
        result.setAvgClosePrice(avgClosePrice);
        result.setVolatility(volatility);
        result.setMaxHigh(max, maxDate);
        result.setMinLow(min, minDate);
    }

    /**
     * Verifies whether all data required for the analysis is available.
     *
     * @return {@code true} if all required data is loaded, {@code false} otherwise
     */
    private boolean validateData() {
        if (targetDates == null || targetPrices == null || stockData == null || dateIndexMap == null || csv == null
                || result == null) {
            System.err.println("Error: Required data is not loaded.");
            System.err.println("targetDates: " + (targetDates == null ? "null" : "loaded"));
            System.err.println("targetPrices: " + (targetPrices == null ? "null" : "loaded"));
            System.err.println("stockData: " + (stockData == null ? "null" : "loaded"));
            System.err.println("dateIndexMap: " + (dateIndexMap == null ? "null" : "loaded"));
            System.err.println("csv: " + (csv == null ? "null" : "Set"));
            System.err.println("result: " + (result == null ? "null" : "Set"));
            return false;
        }
        return true;
    }

    /**
     * Verifies whether {@code startIndex} and {@code finalIndex} are valid for
     * iterating through the {@code stockData[][]} array (expects
     * {@code startIndex >= finalIndex} due to descending chronological order).
     *
     * @param startIndex Starting index
     * @param finalIndex Ending index
     * @return {@code true} if the indexes are valid, {@code false} otherwise
     */
    private boolean validateIndexes(int startIndex, int finalIndex) {
        if (startIndex < finalIndex || startIndex >= stockData.length || finalIndex < 0) {
            System.err.println("Error: Invalid indexes for statistics calculation.");
            return false;
        }
        return true;
    }

    /**
     * Internal helper method that prints the market data for a single day
     * at the specified index.
     *
     * @param index Index in the {@code stockData[][]} array
     */
    private void printStockData(int index) {
        System.out.println(
                "Index: " + index + " | Date: " + sdf.format(stockData[index][0]) + ", Open: " + stockData[index][1] +
                        ", Close: " + stockData[index][2] +
                        ", Low: " + stockData[index][3] +
                        ", High: " + stockData[index][4]);
    }

    /**
     * Test method that prints a sample of market data
     * (the first 3 and last 3 records).
     */
    public void testMarketData() {
        if (stockData != null) {
            int rows = stockData.length;
            System.out.println("\n=== Sample Market Data ===");

            for (int i = 0; i < Math.min(3, rows); i++) {
                printStockData(i);
            }

            System.out.println("...");

            for (int i = Math.max(rows - 3, 0); i < rows; i++) {
                printStockData(i);
            }
        }
    }

    /**
     * Internal helper method that prints the target price at the specified index.
     *
     * @param index Index corresponding to {@code targetDates[]} and
     *              {@code targetPrices[]}
     */
    private void printTargetPrice(int index) {
        System.out.println("Index: " + index + " | Date: " + targetDates[index] + " Price: " + targetPrices[index]);
    }

    /**
     * Test method that prints a sample of loaded target prices
     * (the first and last 3 records).
     */
    public void testTargetPrices() {
        if (targetDates != null && targetPrices != null) {
            int count = targetPrices.length;
            System.out.println("\n=== Sample Target Prices ===");

            for (int i = 0; i < Math.min(3, count); i++) {
                printTargetPrice(i);
            }

            System.out.println("...");

            for (int i = Math.max(count - 3, 0); i < count; i++) {
                printTargetPrice(i);
            }
        }
    }
}