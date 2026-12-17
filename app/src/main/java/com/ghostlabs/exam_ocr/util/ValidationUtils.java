package com.ghostlabs.exam_ocr.util;

import com.ghostlabs.exam_ocr.data.OcrResult;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ValidationUtils {

    public static class ValidationReport {
        private boolean partATotalValid = true;
        private double calculatedPartA = 0;
        private double expectedPartA = 0;

        private boolean partBTotalValid = true;
        private double calculatedPartB = 0;
        private double expectedPartB = 0;

        private boolean grandTotalValid = true;
        private double calculatedGrandTotal = 0;
        private double expectedGrandTotal = 0;

        private final List<String> warnings = new ArrayList<>();

        public boolean isPartATotalValid() { return partATotalValid; }
        public double getCalculatedPartA() { return calculatedPartA; }
        public double getExpectedPartA() { return expectedPartA; }

        public boolean isPartBTotalValid() { return partBTotalValid; }
        public double getCalculatedPartB() { return calculatedPartB; }
        public double getExpectedPartB() { return expectedPartB; }

        public boolean isGrandTotalValid() { return grandTotalValid; }
        public double getCalculatedGrandTotal() { return calculatedGrandTotal; }
        public double getExpectedGrandTotal() { return expectedGrandTotal; }

        public List<String> getWarnings() { return warnings; }
        public boolean hasWarnings() { return !warnings.isEmpty(); }
    }

    public static boolean isValidRollNo(String rollNo) {
        if (rollNo == null || rollNo.trim().isEmpty()) {
            return false;
        }
        return rollNo.trim().matches("^[a-zA-Z0-9]+$");
    }

    public static String formatDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            return "";
        }
        String trimmed = rawDate.trim();

        String[] formats = new String[]{"dd/MM/yyyy", "dd-MM-yyyy", "yyyy-MM-dd", "dd.MM.yyyy", "yyyy/MM/dd"};
        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.US);
                sdf.setLenient(false);
                Date parsed = sdf.parse(trimmed);
                if (parsed != null) {
                    SimpleDateFormat outFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                    return outFormat.format(parsed);
                }
            } catch (Exception ignored) {
            }
        }
        return trimmed;
    }

    public static double parseMark(String val) {
        if (val == null || val.trim().isEmpty()) {
            return 0.0;
        }
        try {
            double parsed = Double.parseDouble(val.trim());
            return parsed >= 0 ? parsed : 0.0;
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }

    public static ValidationReport verifyResult(OcrResult result) {
        ValidationReport report = new ValidationReport();
        if (result == null) return report;

        // Roll No check
        if (!isValidRollNo(result.getRollNo())) {
            report.getWarnings().add("Roll Number is empty or contains non-alphanumeric characters: '" + result.getRollNo() + "'");
        }

        // Part A Sum
        String[] partAFields = new String[]{
                result.getQ1(), result.getQ2(), result.getQ3(), result.getQ4(), result.getQ5(),
                result.getQ6(), result.getQ7(), result.getQ8(), result.getQ9(), result.getQ10()
        };

        double partASum = 0;
        for (int i = 0; i < partAFields.length; i++) {
            double val = parseMark(partAFields[i]);
            if (val < 0) {
                report.getWarnings().add("Q" + (i + 1) + " contains unrecognized non-numeric mark: '" + partAFields[i] + "'");
            } else {
                partASum += val;
            }
        }
        report.calculatedPartA = partASum;

        double expectedPartA = parseMark(result.getPartATotal());
        report.expectedPartA = expectedPartA >= 0 ? expectedPartA : 0;
        if (expectedPartA >= 0 && Math.abs(partASum - expectedPartA) > 0.01) {
            report.partATotalValid = false;
            report.getWarnings().add("Part A sum mismatch: calculated " + partASum + ", but OCR recorded " + result.getPartATotal());
        }

        // Part B Sum
        String[] partBFields = new String[]{
                result.getQ11_i(), result.getQ11_ii(), result.getQ12_i(), result.getQ12_ii(),
                result.getQ13_i(), result.getQ13_ii(), result.getQ14_i(), result.getQ14_ii()
        };
        String[] partBLabels = new String[]{
                "Q11(i)", "Q11(ii)", "Q12(i)", "Q12(ii)", "Q13(i)", "Q13(ii)", "Q14(i)", "Q14(ii)"
        };

        double partBSum = 0;
        for (int i = 0; i < partBFields.length; i++) {
            double val = parseMark(partBFields[i]);
            if (val < 0) {
                report.getWarnings().add(partBLabels[i] + " contains unrecognized non-numeric mark: '" + partBFields[i] + "'");
            } else {
                partBSum += val;
            }
        }
        report.calculatedPartB = partBSum;

        double expectedPartB = parseMark(result.getPartBTotal());
        report.expectedPartB = expectedPartB >= 0 ? expectedPartB : 0;
        if (expectedPartB >= 0 && Math.abs(partBSum - expectedPartB) > 0.01) {
            report.partBTotalValid = false;
            report.getWarnings().add("Part B sum mismatch: calculated " + partBSum + ", but OCR recorded " + result.getPartBTotal());
        }

        // Grand Total Sum
        double calculatedGrandTotal = partASum + partBSum;
        report.calculatedGrandTotal = calculatedGrandTotal;
        double expectedGrandTotal = parseMark(result.getGrandTotal());
        report.expectedGrandTotal = expectedGrandTotal >= 0 ? expectedGrandTotal : 0;

        if (expectedGrandTotal >= 0 && Math.abs(calculatedGrandTotal - expectedGrandTotal) > 0.01) {
            report.grandTotalValid = false;
            report.getWarnings().add("Grand Total mismatch: calculated (Part A + Part B) " + calculatedGrandTotal + ", but OCR recorded " + result.getGrandTotal());
        }

        return report;
    }
}
