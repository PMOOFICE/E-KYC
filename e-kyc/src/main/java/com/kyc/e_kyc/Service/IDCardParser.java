package com.kyc.e_kyc.Service;

import com.kyc.e_kyc.Dto.AadhaarDetails;
import com.kyc.e_kyc.Dto.PanDetails;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IDCardParser {

    // Regex Patterns
    private static final Pattern AADHAAR_PATTERN = Pattern.compile("\\b\\d{4}\\s\\d{4}\\s\\d{4}\\b");
    private static final Pattern PAN_PATTERN = Pattern.compile("[A-Z]{5}[0-9]{4}[A-Z]");
    private static final Pattern DOB_PATTERN = Pattern.compile(
            "\\b(0[1-9]|[12][0-9]|3[01])[-/](0[1-9]|1[0-2])[-/](19|20)\\d{2}\\b");

    public AadhaarDetails parseAadhaarDetails(String text) {
        AadhaarDetails details = new AadhaarDetails();

        // Aadhaar Number
        Matcher aadhaarMatcher = AADHAAR_PATTERN.matcher(text);
        if (aadhaarMatcher.find()) details.setAadhaarNumber(aadhaarMatcher.group());

        // DOB
        Matcher dobMatcher = DOB_PATTERN.matcher(text);
        if (dobMatcher.find()) details.setDob(dobMatcher.group());

        // Gender
        if (text.toLowerCase().contains("male")) details.setGender("MALE");
        if (text.toLowerCase().contains("female")) details.setGender("FEMALE");

        // Name = first line after "Government of India"
        for (String line : text.split("\n")) {
            if (line.toLowerCase().contains("government of india")) continue;
            if (!line.trim().isEmpty()) {
                details.setName(line.trim());
                break;
            }
        }

        System.out.println("Addhar details = "+details);
        return details;
    }

    public PanDetails parsePanDetails(String text) {
        PanDetails details = new PanDetails();

        // PAN Number
        Matcher panMatcher = PAN_PATTERN.matcher(text);
        if (panMatcher.find()) details.setPanNumber(panMatcher.group());

        // DOB
        Matcher dobMatcher = DOB_PATTERN.matcher(text);
        if (dobMatcher.find()) details.setDob(dobMatcher.group());

        // Extract Name and Father's Name
        String[] lines = text.split("\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim().toLowerCase();


            if (line.contains("father's name") && i + 1 < lines.length) {
                details.setFatherName(lines[i + 1].trim());
            }  else if (line.contains("name") && i + 1 < lines.length) {
                details.setName(lines[i + 1].trim());
            }

        }

        System.out.println("PAN Details = "+details);
        return details;
    }
}
