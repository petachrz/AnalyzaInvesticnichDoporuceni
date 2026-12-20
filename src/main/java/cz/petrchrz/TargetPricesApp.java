package cz.petrchrz;

import java.util.Scanner;

/**
 * Application for analyzing stock target prices, developed as part of the
 * bachelor's thesis <i>Spolehlivost cílových cen a investičních doporučení</i>
 * (Chrz, 2025).
 *
 * <p>
 * The application loads target price and market data from an Excel file,
 * evaluates target price achievement and directional accuracy within the valid
 * period, and calculates return and risk metrics (expected vs. actual returns,
 * annualized returns, elapsed days, price extremes, averages, and volatility).
 * The analysis results are exported to CSV files.
 * </p>
 *
 * <p>
 * <b>Main program steps:</b>
 * </p>
 * <ul>
 * <li>Load target prices (publication date, target price, analyst
 * firm/brokerage).</li>
 * <li>Load market data (open, close, high, low, daily price change).</li>
 * <li>Analyze whether the target price was reached and whether the price
 * direction was correctly predicted within the valid period.</li>
 * <li>Calculate return and supplementary metrics (expected vs. actual returns
 * including annualized p.a. values and differences in p.p. / %, elapsed and
 * maximum trading/calendar days, highs/lows and target deviation from
 * period extremes, average prices, and volatility).</li>
 * <li>Save the results to CSV files.</li>
 * </ul>
 *
 * <p>
 * <b>Input data requirements:</b>
 * </p>
 * <ul>
 * <li>Data must be sufficiently cleaned – invalid, incomplete, or empty rows
 * must be removed.</li>
 * <li>Data formatting must match the expected structure (dates, numbers,
 * properly separated columns).</li>
 * <li>Market data must cover a sufficient historical period to perform the
 * analysis.</li>
 * <li>Market data must be sorted from the newest to the oldest day.</li>
 * <li>Target price sheet columns: A = publication date, B = analyst
 * firm/brokerage, E = target price.</li>
 * <li>Market data sheet columns: A = date, C = open, D = close, E = daily
 * change, F = low, G = high.</li>
 * <li>Sheet names in {@link ExcelConfig} are paired by index: the n-th target
 * price sheet is analyzed against the n-th market data sheet.</li>
 * </ul>
 *
 * @author Petr Chrz
 * @since 2025-03-02
 */
public class TargetPricesApp {
    private static final String filePath = ExcelConfig.getFilePath();
    private static final String[] TPsheetNames = ExcelConfig.getTPsheetNames();
    private static final String[] StocksheetNames = ExcelConfig.getStocksheetNames();

    /**
     * Main entry point of the application.
     *
     * <p>
     * Confirmation by entering {@code "Y"} is required to start the analysis.
     * If the user enters {@code "Y"}, the analysis is executed via
     * {@code analysisStart()}, and the result (success/failure) is printed to
     * the console.
     * </p>
     *
     * <p>
     * If the analysis completes successfully, CSV files with the results are
     * created in the program directory.
     * </p>
     */
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        System.out.print("Do you want to start the analysis? (Y for yes): ");
        String input = scanner.nextLine().trim().toUpperCase();

        if ("Y".equals(input)) {
            System.out.println("Program started...");
            boolean success = analysisStart();
            System.out.println("Program completed " + (success ? "successfully." : "unsuccessfully."));
        } else {
            System.out.println("Analysis cancelled.");
        }

        scanner.close();
    }

    /**
     * Runs the analysis for each defined sheet containing target prices and market
     * data.
     *
     * <p>
     * Performs the following steps:
     * </p>
     * <ul>
     * <li>Opens the output CSV file in append mode (the header is written only to
     * a new or empty file; rerunning the analysis appends duplicate rows).</li>
     * <li>Initializes {@link AnalysisResult} and {@link TargetPricesLoader}
     * to load target prices.</li>
     * <li>Initializes {@link StockDataLoader} to load market data.</li>
     * <li>Creates a {@link TargetPricesAnalysis} instance, sets the data, and runs
     * the analysis.</li>
     * <li>Closes the CSV file.</li>
     * </ul>
     *
     * <p>
     * If loading the input data fails, the method returns {@code false}. Errors
     * during the analysis itself are only logged by
     * {@link TargetPricesAnalysis#analyze()} and do not change the return value.
     * </p>
     *
     * @return {@code true} if the analysis succeeded for all sheets, {@code false}
     *         otherwise
     */
    private static boolean analysisStart() {

        for (int i = 0; i < TPsheetNames.length; i++) {

            System.out.println("Analyzing target prices for " + TPsheetNames[i] + "...");

            try {
                String sheetName = TPsheetNames[i] + "_analysis.csv";

                CsvWriter csvWriter = new CsvWriter(sheetName);

                AnalysisResult result = new AnalysisResult();

                TargetPricesLoader targetPricesLoader = new TargetPricesLoader(filePath, TPsheetNames[i]);
                targetPricesLoader.loadTargetPrices();

                StockDataLoader stockDataLoader = new StockDataLoader(filePath, StocksheetNames[i]);
                stockDataLoader.loadData();
                stockDataLoader.loadDateIndexMap();

                TargetPricesAnalysis analysis = new TargetPricesAnalysis(csvWriter, result);
                analysis.setTargetData(targetPricesLoader.getTargetDates(), targetPricesLoader.getTargetPrices(),
                        targetPricesLoader.getCompanies());
                analysis.setStockData(stockDataLoader.getStockData());
                analysis.setDateIndexMap(stockDataLoader.getDateIndexMap());

                // analysis.testMarketData();
                // analysis.testTargetPrices();

                analysis.analyze();

                csvWriter.close();

            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
                return false;
            }
            System.out.println("Analysis of target prices for " + TPsheetNames[i] + " completed.");
        }
        return true;
    }
}
