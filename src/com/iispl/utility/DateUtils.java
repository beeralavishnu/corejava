package com.iispl.utility;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateUtils {

	private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateUtils() {}

    public static String format(LocalDate date)  { 
    	return date.format(FMT); 
    	}

    public static LocalDate parse(String input) {
        try {
            return LocalDate.parse(input.trim(), FMT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid date format. Use DD-MM-YYYY (e.g. 20-10-2004)");
        }
    }
}