package cz.petrchrz;

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;

/**
 * Represents and processes the analysis results for a single stock target
 * price.
 *
 * <p>
 * In addition to storing target price attributes and observed market data
 * (dates, issuer, prices, trading days, price extremes, and volatility), this
 * class computes derived financial metrics including expected, actual, and
 * annualized returns, return differences, target price deviations from
 * observed extremes, and directional accuracy. Results can be exported as
 * semicolon-separated CSV segments via {@link #toCsv()} and
 * {@link #csvAddStats()}.
 * </p>
 *
 * @author Petr Chrz
 */
public class AnalysisResult {

    /** Target price issue date */
    private Date targetDate;

    /** Estimated target price */
    private int targetPrice;

    /**
     * Whether the target price is higher or lower than the stock's opening
     * price on the issue date ({@code "Vyšší"} / {@code "Nižší"})
     */
    private String prediction;

    /** Opening stock price on the target price issue date */
    private int openPrice;

    /** Closing stock price at the end of the target price validity period */
    private int closePrice;

    /** Whether the target price was reached ({@code true} / {@code false}) */
    private boolean targetReached;

    /**
     * Date when the target price was reached, or the last valid day of the observed
     * period
     */
    private Date reachedDate;

    /**
     * Number of trading days between the issue date and the date the target
     * price was reached, or the total number of trading days in the observed
     * period
     */
    private int daysToReach;

    /** Recorded price value used for profit/loss calculation */
    private int profit;

    /** Total number of trading days in the observed period */
    private int days;

    /** Target price expiration date */
    private Date finalDate;

    /** Target price issuer */
    private String company;

    /** Average opening stock price over the observed period */
    private double avgOpenPrice;

    /** Average closing stock price over the observed period */
    private double avgClosePrice;

    /** Stock volatility over the observed period (%) */
    private double volatility;

    /** Highest price reached during the observed period */
    private int maxHigh;

    /** Date when the maximum price was reached */
    private Date maxHighDate;

    /** Lowest price reached during the observed period */
    private int minLow;

    /** Date when the minimum price was reached */
    private Date minLowDate;

    /** {@link SimpleDateFormat} instance for formatting date values */
    SimpleDateFormat sdf = Utils.getSimpleDateFormat();

    // Setters
    public void setTargetDate(Date targetDate) {
        this.targetDate = targetDate;
    }

    public void setTargetPrice(int targetPrice) {
        this.targetPrice = targetPrice;
    }

    public void setPrediction(String prediction) {
        this.prediction = prediction;
    }

    public void setOpenPrice(int openPrice) {
        this.openPrice = openPrice;
    }

    public void setClosePrice(int closePrice) {
        this.closePrice = closePrice;
    }

    public void setTargetReached(boolean targetReached) {
        this.targetReached = targetReached;
    }

    public void setReachedDate(Date reachedDate) {
        this.reachedDate = reachedDate;
    }

    public void setDaysToReach(int daysToReach) {
        this.daysToReach = daysToReach;
    }

    public void setProfit(int profit) {
        this.profit = profit;
    }

    public void setAvgOpenPrice(double avgOpenPrice) {
        this.avgOpenPrice = avgOpenPrice;
    }

    public void setAvgClosePrice(double avgClosePrice) {
        this.avgClosePrice = avgClosePrice;
    }

    public void setVolatility(double volatility) {
        this.volatility = volatility;
    }

    public void setMaxHigh(int maxHigh, Date maxHighDate) {
        this.maxHigh = maxHigh;
        this.maxHighDate = maxHighDate;
    }

    public void setMinLow(int minLow, Date minLowDate) {
        this.minLow = minLow;
        this.minLowDate = minLowDate;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public void setFinalDate(Date finalDate) {
        this.finalDate = finalDate;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    /**
     * Generates a semicolon-separated CSV row containing the analysis results
     * for this target price.
     *
     * @return Semicolon-separated CSV row with the analysis results
     */
    public String toCsv() {
        return (getTargetDate() + ";" +
                getFinalDate() + ";" +
                getCompany() + ";" +
                getTargetPrice() + ";" +
                getOpenPrice() + ";" +
                getClosePrice() + ";" +
                getPrediction() + ";" +
                checkDirections() + ";" +
                getTargetReached() + ";" +
                getReachedDate() + ";" +
                getDaysToReach() + ";" +
                calcDaysBetween(targetDate, reachedDate) + ";" +
                getDays() + ";" +
                calcDaysBetween(targetDate, finalDate) + ";" +
                getProfit() + ";" +
                calcAbsoluteExpectedReturn() + ";" +
                calcAbsoluteRealReturn() + ";" +
                calcAbsoluteDifference() + ";" +
                String.format("%.2f", calcRelativeExpectedReturn()) + ";" +
                String.format("%.2f", calcRelativeRealReturn()) + ";" +
                String.format("%.2f", calcPercentagePointDifference()) + ";" +
                String.format("%.2f", calcRelativeDifference()) + ";" +
                String.format("%.2f", calcAnnualExpectedReturn()) + ";" +
                String.format("%.2f", calcAnnualRealReturn()));
    }

    /**
     * Generates a semicolon-separated CSV segment containing supplementary
     * statistics (price extremes, target price deviations, average prices,
     * and volatility).
     *
     * @return Semicolon-separated CSV string with supplementary statistics
     */
    public String csvAddStats() {
        return (getMaxHigh() + ";" +
                getMinLow() + ";" +
                getMaxHighDate() + ";" +
                getMinLowDate() + ";" +
                calcAbsoluteAccuracy() + ";" +
                String.format("%.2f", calcRelativeAccuracy()) + ";" +
                String.format("%.2f", getAvgOpenPrice()) + ";" +
                String.format("%.2f", getAvgClosePrice()) + ";" +
                String.format("%.2f", getVolatility()));
    }

    /**
     * Calculates the annualized return based on the given percentage return
     * and number of days (using a 365-day basis).
     *
     * @param realYield Return over the period (%)
     * @param days      Number of days in the period
     * @return Annualized return (%), or {@code realYield} if {@code days} is
     *         {@code 0}
     */
    private double annualReturn(double realYield, int days) {
        if (days == 0)
            return realYield;
        return (Math.pow(1 + (realYield / 100), 365.0 / days) - 1) * 100;
    }

    /**
     * Returns the target price issue date formatted as {@code dd-MMM-yyyy}.
     *
     * @return Target price issue date, or {@code null} if {@code targetDate}
     *         is {@code null}
     */
    public String getTargetDate() {
        if (targetDate == null) {
            return null;
        }
        return sdf.format(targetDate);
    }

    /**
     * Returns the target price expiration date formatted as
     * {@code dd-MMM-yyyy}.
     *
     * @return Target price expiration date, or {@code null} if
     *         {@code finalDate} is {@code null}
     */
    public String getFinalDate() {
        if (finalDate == null) {
            return null;
        }
        return sdf.format(finalDate);
    }

    /**
     * Returns the name of the target price issuer.
     *
     * @return Target price issuer name
     */
    public String getCompany() {
        return company;
    }

    public int getTargetPrice() {
        return targetPrice;
    }

    public int getOpenPrice() {
        return openPrice;
    }

    public int getClosePrice() {
        return closePrice;
    }

    /**
     * Returns whether the target price is higher or lower than the stock's
     * opening price on the issue date.
     *
     * @return {@code "Vyšší"} or {@code "Nižší"}
     */
    public String getPrediction() {
        return prediction;
    }

    /**
     * Returns the recorded price value used for profit/loss calculation (not
     * the net profit itself).
     *
     * @return Recorded value for profit/loss calculation
     */
    public int getProfit() {
        return profit;
    }

    /**
     * Returns the number of trading days between the issue date and the date
     * the target price was reached, or the total number of trading days in the
     * observed period if the target was not reached.
     *
     * @return Number of trading days
     */
    public int getDaysToReach() {
        return daysToReach;
    }

    /**
     * Returns the total number of trading days within the target price
     * validity period.
     *
     * @return Total number of trading days
     */
    public int getDays() {
        return days;
    }

    public int getMaxHigh() {
        return maxHigh;
    }

    /**
     * Returns the date when the maximum price was reached, formatted as
     * {@code dd-MMM-yyyy}.
     *
     * @return Date of the maximum price
     */
    public String getMaxHighDate() {
        return sdf.format(maxHighDate);
    }

    public int getMinLow() {
        return minLow;
    }

    /**
     * Returns the date when the minimum price was reached, formatted as
     * {@code dd-MMM-yyyy}.
     *
     * @return Date of the minimum price
     */
    public String getMinLowDate() {
        return sdf.format(minLowDate);
    }

    public double getAvgOpenPrice() {
        return avgOpenPrice;
    }

    public double getAvgClosePrice() {
        return avgClosePrice;
    }

    /**
     * Returns the stock volatility over the observed period in percent.
     *
     * @return Stock volatility (%)
     */
    public double getVolatility() {
        return volatility;
    }

    /**
     * Checks whether the stock price movement matches the direction expected
     * based on the target price.
     *
     * <p>
     * If {@code targetPrice} is greater than {@code openPrice}, checks
     * whether {@code closePrice} is greater than {@code openPrice}. If
     * {@code targetPrice} is less than {@code openPrice}, checks whether
     * {@code closePrice} is less than {@code openPrice}.
     * </p>
     *
     * @return {@code "ANO"} if the closing price moved in the expected
     *         direction, {@code "NE"} if it did not, or {@code "N/A"} if
     *         {@code targetPrice} equals {@code openPrice}
     */
    public String checkDirections() {
        if (targetPrice > openPrice) {
            return closePrice > openPrice ? "ANO" : "NE";
        } else if (targetPrice < openPrice) {
            return closePrice < openPrice ? "ANO" : "NE";
        } else {
            return "N/A";
        }
    }

    /**
     * Checks whether the target price was reached.
     *
     * @return {@code "ANO"} if the target price was reached, otherwise
     *         {@code "NE"}
     */
    public String getTargetReached() {
        if (targetReached) {
            return "ANO";
        } else {
            return "NE";
        }
    }

    /**
     * Returns the date when the target price was reached, formatted as
     * {@code dd-MMM-yyyy}.
     *
     * <p>
     * If the target price was not reached, returns the last valid day of
     * the observed period.
     * </p>
     *
     * @return Date when the target price was reached, or {@code null} if
     *         {@code reachedDate} is {@code null}
     */
    public String getReachedDate() {
        if (reachedDate == null) {
            return null;
        }
        return sdf.format(reachedDate);
    }

    /**
     * Calculates the number of calendar days between two dates using the
     * {@code Europe/Prague} time zone.
     *
     * @param startDate Start date
     * @param endDate   End date
     * @return Number of calendar days between the two dates, or {@code 0} if
     *         either date is {@code null}
     */
    public int calcDaysBetween(Date startDate, Date endDate) {
        if (startDate == null || endDate == null) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(
                startDate.toInstant().atZone(ZoneId.of("Europe/Prague")).toLocalDate(),
                endDate.toInstant().atZone(ZoneId.of("Europe/Prague")).toLocalDate());
    }

    /**
     * Calculates the absolute expected return.
     *
     * @return Absolute expected return
     */
    public int calcAbsoluteExpectedReturn() {
        if (targetPrice >= openPrice) {
            return targetPrice - openPrice;
        } else {
            return openPrice - targetPrice;
        }
    }

    /**
     * Calculates the absolute actual return.
     *
     * @return Absolute actual return
     */
    public int calcAbsoluteRealReturn() {
        if (targetPrice >= openPrice) {
            return profit - openPrice;
        } else {
            return openPrice - profit;
        }
    }

    /**
     * Calculates the relative expected return, expressed as a percentage of
     * {@code openPrice}.
     *
     * @return Relative expected return (%)
     */
    public double calcRelativeExpectedReturn() {
        if (targetPrice >= openPrice) {
            return ((targetPrice - openPrice) / (double) openPrice) * 100;
        } else {
            return ((openPrice - targetPrice) / (double) openPrice) * 100;
        }
    }

    /**
     * Calculates the relative actual return, expressed as a percentage of
     * {@code openPrice}.
     *
     * @return Relative actual return (%)
     */
    public double calcRelativeRealReturn() {
        if (targetPrice >= openPrice) {
            return ((profit - openPrice) / (double) openPrice) * 100;
        } else {
            return ((openPrice - profit) / (double) openPrice) * 100;
        }
    }

    /**
     * Calculates the absolute difference between the expected and actual
     * return.
     *
     * @return Absolute difference between the expected and actual return
     */
    public int calcAbsoluteDifference() {
        return calcAbsoluteExpectedReturn() - calcAbsoluteRealReturn();
    }

    /**
     * Calculates the difference between the expected and actual return in
     * percentage points.
     *
     * @return Difference between the expected and actual return (p.p.)
     */
    public double calcPercentagePointDifference() {
        return (calcRelativeExpectedReturn() - calcRelativeRealReturn());
    }

    /**
     * Calculates the relative difference between the expected and actual
     * return, expressed as a percentage of the expected return.
     *
     * @return Difference relative to the expected return (%)
     */
    public double calcRelativeDifference() {
        return (((calcRelativeExpectedReturn() - calcRelativeRealReturn()) / calcRelativeExpectedReturn())) * 100;
    }

    /**
     * Calculates the absolute deviation of the target price from the price
     * extreme reached during the observed period ({@code maxHigh} when
     * {@code targetPrice >= openPrice}, otherwise {@code minLow}).
     *
     * @return Absolute deviation relative to the price extreme during the
     *         observed period (positive if the market moved past the target)
     */
    public int calcAbsoluteAccuracy() {
        if (targetPrice >= openPrice) {
            return maxHigh - targetPrice;
        } else {
            return targetPrice - minLow;
        }
    }

    /**
     * Calculates the relative deviation of the target price from the price
     * extreme reached during the observed period ({@code maxHigh} when
     * {@code targetPrice >= openPrice}, otherwise {@code minLow}), expressed
     * as a percentage of {@code targetPrice}.
     *
     * @return Relative deviation from the price extreme during the observed
     *         period (%)
     */
    public double calcRelativeAccuracy() {
        if (targetPrice >= openPrice) {
            return ((maxHigh - targetPrice) / (double) targetPrice) * 100;
        } else {
            return ((targetPrice - minLow) / (double) targetPrice) * 100;
        }
    }

    /**
     * Calculates the annualized expected return based on the relative expected
     * return and the number of calendar days between {@code targetDate} and
     * {@code finalDate} (using the {@code Europe/Prague} time zone).
     *
     * @return Annualized expected return (%)
     */
    public double calcAnnualExpectedReturn() {
        return annualReturn(calcRelativeExpectedReturn(), (int) ChronoUnit.DAYS.between(
                targetDate.toInstant().atZone(ZoneId.of("Europe/Prague")).toLocalDate(),
                finalDate.toInstant().atZone(ZoneId.of("Europe/Prague")).toLocalDate()));
    }

    /**
     * Calculates the annualized actual return based on the relative actual
     * return and the number of calendar days between {@code targetDate} and
     * {@code reachedDate} (using the {@code Europe/Prague} time zone).
     *
     * @return Annualized actual return (%)
     */
    public double calcAnnualRealReturn() {
        return annualReturn(calcRelativeRealReturn(), (int) ChronoUnit.DAYS.between(
                targetDate.toInstant().atZone(ZoneId.of("Europe/Prague")).toLocalDate(),
                reachedDate.toInstant().atZone(ZoneId.of("Europe/Prague")).toLocalDate()));
    }
}