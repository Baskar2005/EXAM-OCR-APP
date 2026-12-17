package com.ghostlabs.exam_ocr.ui;

import android.os.Bundle;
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

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.util.SecurePreferences;
import com.google.android.material.slider.Slider;

import java.io.File;
import java.util.Locale;

public class SettingsFragment extends Fragment {

    private TextView txtMaxSizeLabel;
    private Slider sliderMaxSize;
    private TextView txtCompressionLabel;
    private Slider sliderCompression;

    private OcrViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(OcrViewModel.class);

        txtMaxSizeLabel = view.findViewById(R.id.txt_max_size_label);
        sliderMaxSize = view.findViewById(R.id.slider_max_size);
        txtCompressionLabel = view.findViewById(R.id.txt_compression_label);
        sliderCompression = view.findViewById(R.id.slider_compression);

        Button btnSaveSettings = view.findViewById(R.id.btn_save_settings);
        Button btnClearData = view.findViewById(R.id.btn_clear_data);

        SecurePreferences prefs = SecurePreferences.getInstance(requireContext());
        int currentMaxSize = prefs.getMaxImageSizeMb();
        int currentCompression = prefs.getImageQuality();

        sliderMaxSize.setValue(currentMaxSize);
        sliderCompression.setValue(currentCompression);

        updateMaxSizeLabel(currentMaxSize);
        updateCompressionLabel(currentCompression);

        sliderMaxSize.addOnChangeListener((slider, value, fromUser) -> updateMaxSizeLabel((int) value));
        sliderCompression.addOnChangeListener((slider, value, fromUser) -> updateCompressionLabel((int) value));

        btnSaveSettings.setOnClickListener(v -> {
            int newMaxSize = (int) sliderMaxSize.getValue();
            int newCompression = (int) sliderCompression.getValue();

            prefs.saveMaxImageSizeMb(newMaxSize);
            prefs.saveImageQuality(newCompression);

            Toast.makeText(requireContext(), "Settings saved successfully!", Toast.LENGTH_SHORT).show();
        });

        btnClearData.setOnClickListener(v -> confirmClearAllData());
    }

    private void updateMaxSizeLabel(int mb) {
        txtMaxSizeLabel.setText(String.format(Locale.US, "Max Image Upload Size: %d MB", mb));
    }

    private void updateCompressionLabel(int quality) {
        txtCompressionLabel.setText(String.format(Locale.US, "Image JPEG Compression Quality: %d%%", quality));
    }

    private void confirmClearAllData() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear All App Data")
                .setMessage("This will erase all saved credentials, settings, history records, and temporary cached images. Are you sure?")
                .setPositiveButton("Clear Everything", (dialog, which) -> {
                    SecurePreferences.getInstance(requireContext()).clearCredentials();
                    viewModel.deleteAllResults();
                    viewModel.setActiveResult(null);
                    viewModel.setSelectedImageUri(null);

                    deleteCacheDir(requireContext().getCacheDir());

                    Toast.makeText(requireContext(), "All local app data cleared!", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCacheDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            File[] children = dir.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteCacheDir(child);
                }
            }
        }
        if (dir != null) {
            dir.delete();
        }
    }
}
