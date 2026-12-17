package com.ghostlabs.exam_ocr.export;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import androidx.core.content.FileProvider;

import com.ghostlabs.exam_ocr.data.OcrResult;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CsvExporter {
    private static final String TAG = "CsvExporter";
    public static final String DEFAULT_FILE_NAME = "exam_papers_marks.csv";

    public static final String[] CSV_HEADERS = new String[]{
            "Submission ID", "Timestamp", "Student Name", "Roll No", "Programme",
            "Branch/Semester", "Category No", "Course Code & Name", "Date", "Pages Used",
            "Q1", "Q2", "Q3", "Q4", "Q5", "Q6", "Q7", "Q8", "Q9", "Q10", "Part A Total",
            "Q11_i", "Q11_ii", "Q12_i", "Q12_ii", "Q13_i", "Q13_ii", "Q14_i", "Q14_ii",
            "Part B Total", "Grand Total", "Raw OCR"
    };

    public static String generateCsvString(List<OcrResult> results) {
        StringBuilder sb = new StringBuilder();

        // Write Header
        for (int i = 0; i < CSV_HEADERS.length; i++) {
            sb.append(escapeCsvField(CSV_HEADERS[i]));
            if (i < CSV_HEADERS.length - 1) sb.append(",");
        }
        sb.append("\n");

        if (results == null) return sb.toString();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

        for (OcrResult res : results) {
            String timestamp = sdf.format(new Date(res.getCreatedTimestamp()));

            sb.append(escapeCsvField(res.getSubmissionId())).append(",")
                    .append(escapeCsvField(timestamp)).append(",")
                    .append(escapeCsvField(res.getStudentName())).append(",")
                    .append(escapeCsvField(res.getRollNo())).append(",")
                    .append(escapeCsvField(res.getProgramme())).append(",")
                    .append(escapeCsvField(res.getBranchSemester())).append(",")
                    .append(escapeCsvField(res.getCatNo())).append(",")
                    .append(escapeCsvField(res.getCourseCodeAndName())).append(",")
                    .append(escapeCsvField(res.getDate())).append(",")
                    .append(escapeCsvField(res.getPagesUsed())).append(",")
                    .append(escapeCsvField(res.getQ1())).append(",")
                    .append(escapeCsvField(res.getQ2())).append(",")
                    .append(escapeCsvField(res.getQ3())).append(",")
                    .append(escapeCsvField(res.getQ4())).append(",")
                    .append(escapeCsvField(res.getQ5())).append(",")
                    .append(escapeCsvField(res.getQ6())).append(",")
                    .append(escapeCsvField(res.getQ7())).append(",")
                    .append(escapeCsvField(res.getQ8())).append(",")
                    .append(escapeCsvField(res.getQ9())).append(",")
                    .append(escapeCsvField(res.getQ10())).append(",")
                    .append(escapeCsvField(res.getPartATotal())).append(",")
                    .append(escapeCsvField(res.getQ11_i())).append(",")
                    .append(escapeCsvField(res.getQ11_ii())).append(",")
                    .append(escapeCsvField(res.getQ12_i())).append(",")
                    .append(escapeCsvField(res.getQ12_ii())).append(",")
                    .append(escapeCsvField(res.getQ13_i())).append(",")
                    .append(escapeCsvField(res.getQ13_ii())).append(",")
                    .append(escapeCsvField(res.getQ14_i())).append(",")
                    .append(escapeCsvField(res.getQ14_ii())).append(",")
                    .append(escapeCsvField(res.getPartBTotal())).append(",")
                    .append(escapeCsvField(res.getGrandTotal())).append(",")
                    .append(escapeCsvField(res.getRawOcrOutput()))
                    .append("\n");
        }

        return sb.toString();
    }

    public static String escapeCsvField(String field) {
        if (field == null) return "\"\"";
        String escaped = field.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\n") || escaped.contains("\r") || escaped.contains("\"")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    public static File saveCsvToCache(Context context, List<OcrResult> results, String fileName) throws Exception {
        String csvContent = generateCsvString(results);
        File exportDir = new File(context.getCacheDir(), "exports");
        if (!exportDir.exists()) {
            exportDir.mkdirs();
        }
        File csvFile = new File(exportDir, fileName != null ? fileName : DEFAULT_FILE_NAME);
        FileOutputStream fos = new FileOutputStream(csvFile);
        fos.write(csvContent.getBytes());
        fos.flush();
        fos.close();
        return csvFile;
    }

    public static Uri saveCsvToDocuments(Context context, List<OcrResult> results, String fileName) throws Exception {
        String name = fileName != null ? fileName : DEFAULT_FILE_NAME;
        String csvContent = generateCsvString(results);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/csv");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/ExamOCR");

            Uri uri = context.getContentResolver().insert(MediaStore.Files.getContentUri("external"), values);
            if (uri != null) {
                try (OutputStream os = context.getContentResolver().openOutputStream(uri)) {
                    if (os != null) {
                        os.write(csvContent.getBytes());
                        os.flush();
                        return uri;
                    }
                }
            }
            throw new Exception("Failed to insert MediaStore record");
        } else {
            File docsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File appDocsDir = new File(docsDir, "ExamOCR");
            if (!appDocsDir.exists()) {
                appDocsDir.mkdirs();
            }
            File destFile = new File(appDocsDir, name);
            try (FileOutputStream fos = new FileOutputStream(destFile)) {
                fos.write(csvContent.getBytes());
                fos.flush();
            }
            return Uri.fromFile(destFile);
        }
    }

    public static void shareCsv(Context context, OcrResult result) throws Exception {
        shareCsv(context, Collections.singletonList(result), DEFAULT_FILE_NAME);
    }

    public static void shareCsv(Context context, List<OcrResult> results, String fileName) throws Exception {
        File csvFile = saveCsvToCache(context, results, fileName);
        Uri contentUri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".fileprovider",
                csvFile
        );

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/csv");
        shareIntent.putExtra(Intent.EXTRA_STREAM, contentUri);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Exam OCR Marks Export");
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        context.startActivity(Intent.createChooser(shareIntent, "Share Exam Marks CSV"));
    }
}
