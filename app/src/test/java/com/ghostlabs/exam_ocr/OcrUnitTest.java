package com.ghostlabs.exam_ocr;

import com.ghostlabs.exam_ocr.data.OcrResult;
import com.ghostlabs.exam_ocr.export.CsvExporter;
import com.ghostlabs.exam_ocr.util.SecurePreferences;
import com.ghostlabs.exam_ocr.util.ValidationUtils;

import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class OcrUnitTest {

    @Test
    public void testUrlNormalization() {
        assertEquals("https://exam-ocr.ngrok-free.app", SecurePreferences.normalizeUrl("exam-ocr.ngrok-free.app"));
        assertEquals("https://exam-ocr.ngrok-free.app", SecurePreferences.normalizeUrl("http://exam-ocr.ngrok-free.app/"));
        assertEquals("https://exam-ocr.ngrok-free.app", SecurePreferences.normalizeUrl("https://exam-ocr.ngrok-free.app/"));
        assertEquals("", SecurePreferences.normalizeUrl("  "));
    }

    @Test
    public void testRollNoValidation() {
        assertTrue(ValidationUtils.isValidRollNo("2024CS101"));
        assertTrue(ValidationUtils.isValidRollNo("12345"));
        assertFalse(ValidationUtils.isValidRollNo(""));
        assertFalse(ValidationUtils.isValidRollNo("2024 CS 101")); // spaces
        assertFalse(ValidationUtils.isValidRollNo("CS@123!"));
    }

    @Test
    public void testDateFormatting() {
        assertEquals("2024-05-15", ValidationUtils.formatDate("15/05/2024"));
        assertEquals("2024-05-15", ValidationUtils.formatDate("15-05-2024"));
        assertEquals("2024-05-15", ValidationUtils.formatDate("2024-05-15"));
        assertEquals("2024-05-15", ValidationUtils.formatDate("15.05.2024"));
        assertEquals("invalid-date", ValidationUtils.formatDate("invalid-date"));
    }

    @Test
    public void testMarkParsingAndTotalsVerification() {
        OcrResult result = new OcrResult();
        result.setRollNo("CS101");
        result.setQ1("2");
        result.setQ2("3");
        result.setQ3("1.5");
        result.setQ4("2");
        result.setQ5("1.5");
        result.setQ6("2");
        result.setQ7("2");
        result.setQ8("1");
        result.setQ9("3");
        result.setQ10("2");
        result.setPartATotal("20");

        result.setQ11_i("5");
        result.setQ11_ii("5");
        result.setQ12_i("5");
        result.setQ12_ii("5");
        result.setQ13_i("5");
        result.setQ13_ii("5");
        result.setQ14_i("5");
        result.setQ14_ii("5");
        result.setPartBTotal("40");

        result.setGrandTotal("60");

        ValidationUtils.ValidationReport report = ValidationUtils.verifyResult(result);
        assertFalse(report.hasWarnings());
        assertEquals(20.0, report.getCalculatedPartA(), 0.01);
        assertEquals(40.0, report.getCalculatedPartB(), 0.01);
        assertEquals(60.0, report.getCalculatedGrandTotal(), 0.01);
    }

    @Test
    public void testTotalsMismatchDetection() {
        OcrResult result = new OcrResult();
        result.setRollNo("CS101");
        result.setQ1("2");
        result.setQ2("3");
        result.setPartATotal("10"); // Mismatch: sum is 5, recorded is 10

        ValidationUtils.ValidationReport report = ValidationUtils.verifyResult(result);
        assertTrue(report.hasWarnings());
        assertFalse(report.isPartATotalValid());
    }

    @Test
    public void testCsvExporterHeaderAndEscaping() {
        assertEquals("hello", CsvExporter.escapeCsvField("hello"));
        assertEquals("\"hello, world\"", CsvExporter.escapeCsvField("hello, world"));
        assertEquals("\"quote \"\"test\"\"\"", CsvExporter.escapeCsvField("quote \"test\""));

        OcrResult result = new OcrResult();
        result.setStudentName("John Doe");
        result.setRollNo("CS101");
        result.setGrandTotal("85.5");

        List<OcrResult> list = Collections.singletonList(result);
        String csv = CsvExporter.generateCsvString(list);

        assertNotNull(csv);
        assertTrue(csv.contains("Submission ID,Timestamp,Student Name,Roll No"));
        assertTrue(csv.contains("John Doe"));
        assertTrue(csv.contains("CS101"));
        assertTrue(csv.contains("85.5"));
    }
}
