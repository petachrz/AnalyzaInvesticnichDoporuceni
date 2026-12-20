/*
 * cleanTargetPrices
 * Cleans and standardizes raw investment recommendation and target price tables
 * for Prague Stock Exchange (BCPP) stocks:
 *  - Promotes headers and enforces data types
 *  - Removes error rows and "In review" ("V revizi") entries
 *  - Restricts records to the analyzed period (2012-01-01 to 2024-01-31)
 *  - Deduplicates recommendations based on Date, Current Recommendation, and Target Price
 */
let
    cleanTargetPrices = (inputTable as table) as table =>
        let
            // Promote the first row to column headers
            #"Promoted Headers" = Table.PromoteHeaders(inputTable, [PromoteAllScalars = true]),
            // Set appropriate data types for each column
            #"Changed Type" = Table.TransformColumnTypes(
                #"Promoted Headers",
                {
                    {"Cílová cena", Int64.Type},
                    {"Aktuální doporučení", type text},
                    {"Předchozí doporučení", type text},
                    {"Investiční společnost", type text},
                    {"Datum", type date}
                }
            ),
            // Remove rows with type conversion errors in key columns
            #"Removed Errors" = Table.RemoveRowsWithErrors(#"Changed Type", {"Datum", "Cílová cena"}),
            // Filter out recommendations currently under review ("V revizi")
            #"Filtered Rows" = Table.SelectRows(#"Removed Errors", each [Aktuální doporučení] <> "V revizi"),
            // Restrict records to the analyzed period (2012-01-01 to 2024-01-31)
            #"Filtered Dates" = Table.SelectRows(
                #"Filtered Rows", each [Datum] >= #date(2012, 1, 1) and [Datum] <= #date(2024, 1, 31)
            ),
            // Remove duplicate rows based on key columns
            #"Removed Duplicates" = Table.Distinct(
                #"Filtered Dates", {"Datum", "Aktuální doporučení", "Cílová cena"}
            )
        in
            #"Removed Duplicates"
in
    cleanTargetPrices
