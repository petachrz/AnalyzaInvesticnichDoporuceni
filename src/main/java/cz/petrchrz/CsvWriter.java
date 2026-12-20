package cz.petrchrz;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Class for writing analysis results to a semicolon-delimited CSV file.
 *
 * <p>
 * Opens the target file in append mode using a {@link BufferedWriter} and
 * automatically writes a Czech header row formatted for MS Excel if the file
 * does not exist or is empty. Reuses an internal {@link StringBuilder} buffer
 * when writing individual rows via {@link #writeData(String)}.
 * </p>
 *
 * @author Petr Chrz
 */
public class CsvWriter {
    /** Buffered writer used for outputting rows to the CSV file */
    private final BufferedWriter writer;

    /** Reusable buffer for constructing individual CSV lines */
    private final StringBuilder line = new StringBuilder();

    /**
     * Creates a new {@code CsvWriter} instance and opens the CSV file for
     * writing.
     *
     * <p>
     * If the file does not exist or is empty, a header row defining the
     * columns (formatted for MS Excel) is written automatically.
     * </p>
     *
     * @param filename Name of the file to write to
     * @throws IOException if an I/O error occurs while opening or writing to
     *                     the file
     */
    public CsvWriter(String filename) throws IOException {
        File file = new File(filename);
        boolean isNewFile = !file.exists() || file.length() == 0;

        this.writer = new BufferedWriter(new FileWriter(filename, true));

        if (isNewFile) {
            writer.write(
                    "Vydáno;Platnost do;Vydavatel;Cílová cena;Otevírací cena;Zavírací cena;Cílová cena / Open;Zachycení směru;Dosaženo;"
                            +
                            "Započítaný den;Počet uplynulých obchodních dní;Počet uplynulých kalendářních dní;Maximální počet obchodních dní;Maximální počet kalendářních dní;Započítaná hodnota;"
                            +
                            "Očekávaný výnos;Skutečný výnos;Rozdíl;Očekávaný výnos v %;Skutečný výnos v %;Rozdíl v p.b.;Rozdíl v %;Očekávaný výnos p.a.;Skutečný výnos p.a.;"
                            +
                            "Maximum;Minimum;Den dosažení maxima;Den dosažení minima;Odchylka cílové ceny od extrému;Odchylka v %;Průměr Open;Průměr Close;Volatilita");
            writer.newLine();
        }
    }

    /**
     * Writes a line to the CSV file.
     *
     * @param message Represents a row in the CSV file
     */
    public void writeData(String message) {
        try {
            line.setLength(0);
            line.append(message);
            writer.write(line.toString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error writing to CSV: " + e.getMessage());
        }
    }

    /**
     * Saves and closes the CSV file.
     */
    public void close() {
        try {
            writer.flush();
            writer.close();
        } catch (IOException e) {
            System.err.println("Error closing CSV file: " + e.getMessage());
        }
    }
}