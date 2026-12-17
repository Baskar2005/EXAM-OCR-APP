package com.ghostlabs.exam_ocr.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.data.OcrResult;
import com.ghostlabs.exam_ocr.export.CsvExporter;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private OcrViewModel viewModel;
    private HistoryAdapter adapter;
    private TextView txtEmpty;
    private TextInputEditText editSearch;
    private List<OcrResult> currentResults = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(OcrViewModel.class);

        txtEmpty = view.findViewById(R.id.txt_empty_history);
        editSearch = view.findViewById(R.id.edit_search);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_history);
        Button btnExportAll = view.findViewById(R.id.btn_export_all_csv);
        Button btnClearAll = view.findViewById(R.id.btn_clear_all_history);

        adapter = new HistoryAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(result -> {
            viewModel.setActiveResult(result);
            if (getActivity() != null) {
                View bottomNav = getActivity().findViewById(R.id.bottom_navigation);
                if (bottomNav != null) {
                    bottomNav.findViewById(R.id.nav_results).performClick();
                }
            }
        });

        adapter.setOnDeleteClickListener(result -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Delete Record")
                    .setMessage("Are you sure you want to delete the OCR result for " + (result.getStudentName() != null ? result.getStudentName() : "this record") + "?")
                    .setPositiveButton("Delete", (dialog, which) -> viewModel.deleteResult(result))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnExportAll.setOnClickListener(v -> exportAllToCsv());
        btnClearAll.setOnClickListener(v -> confirmClearAllHistory());

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        viewModel.getAllResults().observe(getViewLifecycleOwner(), results -> {
            this.currentResults = results != null ? results : new ArrayList<>();
            filterSearch(editSearch.getText() != null ? editSearch.getText().toString() : "");
        });
    }

    private void filterSearch(String query) {
        if (currentResults == null) return;

        List<OcrResult> filtered = new ArrayList<>();
        String q = query != null ? query.trim().toLowerCase() : "";

        for (OcrResult r : currentResults) {
            String name = r.getStudentName() != null ? r.getStudentName().toLowerCase() : "";
            String roll = r.getRollNo() != null ? r.getRollNo().toLowerCase() : "";
            String course = r.getCourseCodeAndName() != null ? r.getCourseCodeAndName().toLowerCase() : "";

            if (q.isEmpty() || name.contains(q) || roll.contains(q) || course.contains(q)) {
                filtered.add(r);
            }
        }

        adapter.setResults(filtered);
        txtEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void exportAllToCsv() {
        if (currentResults == null || currentResults.isEmpty()) {
            Toast.makeText(requireContext(), "No history records to export", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            CsvExporter.saveCsvToDocuments(requireContext(), currentResults, CsvExporter.DEFAULT_FILE_NAME);
            Toast.makeText(requireContext(), "Exported " + currentResults.size() + " records to Documents/ExamOCR/" + CsvExporter.DEFAULT_FILE_NAME, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmClearAllHistory() {
        if (currentResults == null || currentResults.isEmpty()) {
            Toast.makeText(requireContext(), "History is already empty", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Clear All History")
                .setMessage("Are you sure you want to delete ALL saved OCR submissions? This action cannot be undone.")
                .setPositiveButton("Clear All", (dialog, which) -> {
                    viewModel.deleteAllResults();
                    Toast.makeText(requireContext(), "All history deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
