/*
 * cleanMarketData
 * Cleans and standardizes raw daily stock market data tables for Prague Stock
 * Exchange (BCPP) stocks:
 *  - Removes optional Column10 and strips metadata/double-header rows
 *  - Promotes headers and enforces data types
 *  - Removes error rows, null Open values, and records with zero OHLC prices
 *  - Restricts records to dates from 2012-01-01 onwards
 *  - Replaces null values in the Change column with 0
 */
let
    cleanMarketData = (inputTable as table) as table =>
        let
            // Remove Column10 if it exists
            #"Deleted Columns" = try Table.RemoveColumns(inputTable, {"Column10"}) otherwise inputTable,
            // Skip the first 7 rows
            #"Removed Top Rows" = Table.Skip(#"Deleted Columns", 7),
            // Promote the first row to column headers
            #"Promoted Headers" = Table.PromoteHeaders(#"Removed Top Rows", [PromoteAllScalars = true]),
            // Remove the next first row (in case of a double header)
            #"Removed Top Rows1" = Table.Skip(#"Promoted Headers", 1),
            // Set appropriate data types for each column
            #"Changed Type" = Table.TransformColumnTypes(
                #"Removed Top Rows1",
                {
                    {"Datum / #(lf)Date", type date},
                    {"Měna / #(lf)Currency", type text},
                    {"Zahájení / #(lf)Open", Int64.Type},
                    {"Závěr / #(lf)Close", Int64.Type},
                    {"Změna ceny / #(lf)Change", type number},
                    {"Denní minimum / #(lf)Day low", Int64.Type},
                    {"Denní maximum / #(lf)Day high", Int64.Type},
                    {"Objem celkem / #(lf)Volume", Int64.Type},
                    {"Objem obchodů / #(lf)Turnover", Int64.Type}
                }
            ),
            // Remove rows with type conversion errors in key columns
            #"Removed Errors" = Table.RemoveRowsWithErrors(
                #"Changed Type",
                {
                    "Datum / #(lf)Date",
                    "Zahájení / #(lf)Open",
                    "Závěr / #(lf)Close",
                    "Změna ceny / #(lf)Change",
                    "Denní minimum / #(lf)Day low",
                    "Denní maximum / #(lf)Day high"
                }
            ),
            // Remove rows with null values in "Open"
            #"Filtered Open Rows" = Table.SelectRows(#"Removed Errors", each ([#"Zahájení / #(lf)Open"] <> null)),
            // Filter data starting from 2012
            #"Filtered Dates" = Table.SelectRows(
                #"Filtered Open Rows", each [#"Datum / #(lf)Date"] >= #date(2012, 1, 1)
            ),
            // Remove rows where Open, Close, Day low, or Day high equals 0
            #"Removed Null Rows" = Table.SelectRows(
                #"Filtered Dates",
                each
                    [#"Zahájení / #(lf)Open"] <> 0
                    and [#"Závěr / #(lf)Close"] <> 0
                    and [#"Denní minimum / #(lf)Day low"] <> 0
                    and [#"Denní maximum / #(lf)Day high"] <> 0
            ),
            // Replace null values in the "Change" column with 0
            #"Replaced Null Values" = Table.ReplaceValue(
                #"Removed Null Rows", null, 0, Replacer.ReplaceValue, {"Změna ceny / #(lf)Change"}
            )
        in
            #"Replaced Null Values"
in
    cleanMarketData
