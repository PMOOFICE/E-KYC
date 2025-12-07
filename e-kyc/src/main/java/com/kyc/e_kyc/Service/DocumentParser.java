package com.kyc.e_kyc.Service;

import java.util.regex.*;

public class DocumentParser {

    public static String extractPanNumber(String text) {
        Pattern pattern = Pattern.compile("[A-Z]{5}[0-9]{4}[A-Z]");
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(0) : null;
    }

    public static String extractAadharNumber(String text) {
        Pattern pattern = Pattern.compile("(\\d{4}\\s?\\d{4}\\s?\\d{4})");
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(0) : null;
    }

    public static String extractName(String text) {
        // Improve later using AI or name patterns
        return text.split("\\n")[0];
    }
}
