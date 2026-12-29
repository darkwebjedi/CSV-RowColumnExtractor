package com.example;

import java.io.IOException;
import java.util.List;

/**
 * Defines the contract for CSV processing.
 */
public interface CSVParser {

    // Defines the operation that the implementing class must provide.

    /**
     * Processes the CSV file.
     *
     * @throws IOException if a file processing error occurs.
     */
    void process() throws IOException;

   /**
    * returns the column header from the csv file
    * @return a list containing the csv column headers
    */
    List<String> getHeaders();

        /**
     * Returns the parsed data rows from the CSV file.
     *
     * @return a list of rows containing CSV field values.
     */
    List<List<String>> getRows();
        /**
     * Returns the number of columns in the CSV file.
     *
     * @return the total number of columns.
     */
    int getColumnCount();
        /**
     * Returns the number of data rows in the CSV file.
     *
     * @return the total number of data rows.
     */
    int getRowCount();


}


