package com.ghostlabs.exam_ocr.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.data.OcrResult;
import com.ghostlabs.exam_ocr.export.CsvExporter;
import com.ghostlabs.exam_ocr.util.ValidationUtils;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Collections;
import java.util.List;

public class ResultsFragment extends Fragment {

    private OcrViewModel viewModel;

    private TextView txtNoResult;
    private LinearLayout layoutResultsContent;
    private MaterialCardView cardWarnings;
    private TextView txtWarningsList;

    private TextInputEditText editStudentName, editRollNo, editProgramme, editBranchSem, editCatNo, editCourse, editDate, editPages;

    private TextInputEditText editQ1, editQ2, editQ3, editQ4, editQ5, editQ6, editQ7, editQ8, editQ9, editQ10, editPartATotal;

    private TextInputEditText editQ11_i, editQ11_ii, editQ12_i, editQ12_ii, editQ13_i, editQ13_ii, editQ14_i, editQ14_ii, editPartBTotal;

    private TextInputEditText editGrandTotal;

    private Button btnToggleRawOcr;
    private TextView txtRawOcr;

    private OcrResult currentResult;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(OcrViewModel.class);

        txtNoResult = view.findViewById(R.id.txt_no_result);
        layoutResultsContent = view.findViewById(R.id.layout_results_content);
        cardWarnings = view.findViewById(R.id.card_warnings);
        txtWarningsList = view.findViewById(R.id.txt_warnings_list);

        // Metadata
        editStudentName = view.findViewById(R.id.edit_student_name);
        editRollNo = view.findViewById(R.id.edit_roll_no);
        editProgramme = view.findViewById(R.id.edit_programme);
        editBranchSem = view.findViewById(R.id.edit_branch_sem);
        editCatNo = view.findViewById(R.id.edit_cat_no);
        editCourse = view.findViewById(R.id.edit_course);
        editDate = view.findViewById(R.id.edit_date);
        editPages = view.findViewById(R.id.edit_pages);

        // Part A
        editQ1 = view.findViewById(R.id.edit_q1);
        editQ2 = view.findViewById(R.id.edit_q2);
        editQ3 = view.findViewById(R.id.edit_q3);
        editQ4 = view.findViewById(R.id.edit_q4);
        editQ5 = view.findViewById(R.id.edit_q5);
        editQ6 = view.findViewById(R.id.edit_q6);
        editQ7 = view.findViewById(R.id.edit_q7);
        editQ8 = view.findViewById(R.id.edit_q8);
        editQ9 = view.findViewById(R.id.edit_q9);
        editQ10 = view.findViewById(R.id.edit_q10);
        editPartATotal = view.findViewById(R.id.edit_part_a_total);

        // Part B
        editQ11_i = view.findViewById(R.id.edit_q11_i);
        editQ11_ii = view.findViewById(R.id.edit_q11_ii);
        editQ12_i = view.findViewById(R.id.edit_q12_i);
        editQ12_ii = view.findViewById(R.id.edit_q12_ii);
        editQ13_i = view.findViewById(R.id.edit_q13_i);
        editQ13_ii = view.findViewById(R.id.edit_q13_ii);
        editQ14_i = view.findViewById(R.id.edit_q14_i);
        editQ14_ii = view.findViewById(R.id.edit_q14_ii);
        editPartBTotal = view.findViewById(R.id.edit_part_b_total);

        // Grand Total & Raw OCR
        editGrandTotal = view.findViewById(R.id.edit_grand_total);
        btnToggleRawOcr = view.findViewById(R.id.btn_toggle_raw_ocr);
        txtRawOcr = view.findViewById(R.id.txt_raw_ocr);

        Button btnSaveEdits = view.findViewById(R.id.btn_save_edits);
        Button btnVerifyTotals = view.findViewById(R.id.btn_verify_totals);
        Button btnExportCsv = view.findViewById(R.id.btn_export_single_csv);
        Button btnShareCsv = view.findViewById(R.id.btn_share_single_csv);

        btnToggleRawOcr.setOnClickListener(v -> toggleRawOcr());
        btnSaveEdits.setOnClickListener(v -> saveResultChanges());
        btnVerifyTotals.setOnClickListener(v -> calculateAndVerifyTotals());
        btnExportCsv.setOnClickListener(v -> exportSingleCsv());
        btnShareCsv.setOnClickListener(v -> shareSingleCsv());

        viewModel.getActiveResult().observe(getViewLifecycleOwner(), this::bindResultData);
    }

    private void bindResultData(OcrResult result) {
        this.currentResult = result;
        if (result == null) {
            txtNoResult.setVisibility(View.VISIBLE);
            layoutResultsContent.setVisibility(View.GONE);
            return;
        }

        txtNoResult.setVisibility(View.GONE);
        layoutResultsContent.setVisibility(View.VISIBLE);

        editStudentName.setText(result.getStudentName());
        editRollNo.setText(result.getRollNo());
        editProgramme.setText(result.getProgramme());
        editBranchSem.setText(result.getBranchSemester());
        editCatNo.setText(result.getCatNo());
        editCourse.setText(result.getCourseCodeAndName());
        editDate.setText(result.getDate());
        editPages.setText(result.getPagesUsed());

        editQ1.setText(result.getQ1());
        editQ2.setText(result.getQ2());
        editQ3.setText(result.getQ3());
        editQ4.setText(result.getQ4());
        editQ5.setText(result.getQ5());
        editQ6.setText(result.getQ6());
        editQ7.setText(result.getQ7());
        editQ8.setText(result.getQ8());
        editQ9.setText(result.getQ9());
        editQ10.setText(result.getQ10());
        editPartATotal.setText(result.getPartATotal());

        editQ11_i.setText(result.getQ11_i());
        editQ11_ii.setText(result.getQ11_ii());
        editQ12_i.setText(result.getQ12_i());
        editQ12_ii.setText(result.getQ12_ii());
        editQ13_i.setText(result.getQ13_i());
        editQ13_ii.setText(result.getQ13_ii());
        editQ14_i.setText(result.getQ14_i());
        editQ14_ii.setText(result.getQ14_ii());
        editPartBTotal.setText(result.getPartBTotal());

        editGrandTotal.setText(result.getGrandTotal());
        txtRawOcr.setText(result.getRawOcrOutput());

        runValidationCheck(result);
    }

    private void runValidationCheck(OcrResult result) {
        ValidationUtils.ValidationReport report = ValidationUtils.verifyResult(result);
        if (report.hasWarnings()) {
            cardWarnings.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            List<String> warnings = report.getWarnings();
            for (int i = 0; i < warnings.size(); i++) {
                sb.append("• ").append(warnings.get(i));
                if (i < warnings.size() - 1) sb.append("\n");
            }
            txtWarningsList.setText(sb.toString());
        } else {
            cardWarnings.setVisibility(View.GONE);
        }
    }

    private void calculateAndVerifyTotals() {
        if (currentResult == null) return;

        double partASum = 0;
        TextInputEditText[] partAEdits = new TextInputEditText[]{
                editQ1, editQ2, editQ3, editQ4, editQ5, editQ6, editQ7, editQ8, editQ9, editQ10
        };
        for (TextInputEditText et : partAEdits) {
            String text = et.getText() != null ? et.getText().toString() : "";
            partASum += ValidationUtils.parseMark(text);
        }

        double partBSum = 0;
        TextInputEditText[] partBEdits = new TextInputEditText[]{
                editQ11_i, editQ11_ii, editQ12_i, editQ12_ii, editQ13_i, editQ13_ii, editQ14_i, editQ14_ii
        };
        for (TextInputEditText et : partBEdits) {
            String text = et.getText() != null ? et.getText().toString() : "";
            partBSum += ValidationUtils.parseMark(text);
        }

        double grandSum = partASum + partBSum;

        editPartATotal.setText(formatMarkValue(partASum));
        editPartBTotal.setText(formatMarkValue(partBSum));
        editGrandTotal.setText(formatMarkValue(grandSum));

        saveResultChanges();
        Toast.makeText(requireContext(), "Totals updated & verified!", Toast.LENGTH_SHORT).show();
    }

    private String formatMarkValue(double val) {
        if (val == (long) val) {
            return String.format("%d", (long) val);
        } else {
            return String.format("%.2f", val);
        }
    }

    private void saveResultChanges() {
        if (currentResult == null) return;

        currentResult.setStudentName(getTrimmed(editStudentName));
        currentResult.setRollNo(getTrimmed(editRollNo));
        currentResult.setProgramme(getTrimmed(editProgramme));
        currentResult.setBranchSemester(getTrimmed(editBranchSem));
        currentResult.setCatNo(getTrimmed(editCatNo));
        currentResult.setCourseCodeAndName(getTrimmed(editCourse));
        currentResult.setDate(ValidationUtils.formatDate(getTrimmed(editDate)));
        currentResult.setPagesUsed(getTrimmed(editPages));

        currentResult.setQ1(getTrimmed(editQ1));
        currentResult.setQ2(getTrimmed(editQ2));
        currentResult.setQ3(getTrimmed(editQ3));
        currentResult.setQ4(getTrimmed(editQ4));
        currentResult.setQ5(getTrimmed(editQ5));
        currentResult.setQ6(getTrimmed(editQ6));
        currentResult.setQ7(getTrimmed(editQ7));
        currentResult.setQ8(getTrimmed(editQ8));
        currentResult.setQ9(getTrimmed(editQ9));
        currentResult.setQ10(getTrimmed(editQ10));
        currentResult.setPartATotal(getTrimmed(editPartATotal));

        currentResult.setQ11_i(getTrimmed(editQ11_i));
        currentResult.setQ11_ii(getTrimmed(editQ11_ii));
        currentResult.setQ12_i(getTrimmed(editQ12_i));
        currentResult.setQ12_ii(getTrimmed(editQ12_ii));
        currentResult.setQ13_i(getTrimmed(editQ13_i));
        currentResult.setQ13_ii(getTrimmed(editQ13_ii));
        currentResult.setQ14_i(getTrimmed(editQ14_i));
        currentResult.setQ14_ii(getTrimmed(editQ14_ii));
        currentResult.setPartBTotal(getTrimmed(editPartBTotal));

        currentResult.setGrandTotal(getTrimmed(editGrandTotal));

        viewModel.updateResult(currentResult);
        runValidationCheck(currentResult);
        Toast.makeText(requireContext(), "Result changes saved!", Toast.LENGTH_SHORT).show();
    }

    private String getTrimmed(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void toggleRawOcr() {
        if (txtRawOcr.getVisibility() == View.VISIBLE) {
            txtRawOcr.setVisibility(View.GONE);
            btnToggleRawOcr.setText("Expand");
        } else {
            txtRawOcr.setVisibility(View.VISIBLE);
            btnToggleRawOcr.setText("Collapse");
        }
    }

    private void exportSingleCsv() {
        if (currentResult == null) return;
        saveResultChanges();
        try {
            String filename = "exam_marks_" + (TextUtils.isEmpty(currentResult.getRollNo()) ? "submission" : currentResult.getRollNo()) + ".csv";
            CsvExporter.saveCsvToDocuments(requireContext(), Collections.singletonList(currentResult), filename);
            Toast.makeText(requireContext(), "Exported to Documents/ExamOCR/" + filename, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "CSV Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareSingleCsv() {
        if (currentResult == null) return;
        saveResultChanges();
        try {
            CsvExporter.shareCsv(requireContext(), currentResult);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Sharing CSV failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
