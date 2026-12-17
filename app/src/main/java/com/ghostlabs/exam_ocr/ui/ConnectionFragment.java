package com.ghostlabs.exam_ocr.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.network.ApiClient;
import com.ghostlabs.exam_ocr.network.HealthResponse;
import com.ghostlabs.exam_ocr.util.SecurePreferences;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConnectionFragment extends Fragment {

    private TextInputEditText editServerUrl;
    private TextInputEditText editBearerToken;
    private TextView txtConnectionStatus;
    private TextView txtStatusDetails;
    private ProgressBar progressHealth;
    private Button btnTestHealth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_connection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editServerUrl = view.findViewById(R.id.edit_server_url);
        editBearerToken = view.findViewById(R.id.edit_bearer_token);
        txtConnectionStatus = view.findViewById(R.id.txt_connection_status);
        txtStatusDetails = view.findViewById(R.id.txt_status_details);
        progressHealth = view.findViewById(R.id.progress_health);
        btnTestHealth = view.findViewById(R.id.btn_test_health);

        Button btnSave = view.findViewById(R.id.btn_save_credentials);
        Button btnClear = view.findViewById(R.id.btn_clear_credentials);

        // Load existing preferences
        SecurePreferences prefs = SecurePreferences.getInstance(requireContext());
        editServerUrl.setText(prefs.getServerUrl());
        editBearerToken.setText(prefs.getBearerToken());

        btnSave.setOnClickListener(v -> saveCredentials());
        btnClear.setOnClickListener(v -> clearCredentials());
        btnTestHealth.setOnClickListener(v -> testHealthCheck());
    }

    private void saveCredentials() {
        String rawUrl = editServerUrl.getText() != null ? editServerUrl.getText().toString().trim() : "";
        String token = editBearerToken.getText() != null ? editBearerToken.getText().toString().trim() : "";

        if (TextUtils.isEmpty(rawUrl)) {
            editServerUrl.setError("Server URL is required");
            return;
        }

        String normalizedUrl = SecurePreferences.normalizeUrl(rawUrl);
        editServerUrl.setText(normalizedUrl);

        SecurePreferences prefs = SecurePreferences.getInstance(requireContext());
        prefs.saveServerUrl(normalizedUrl);
        prefs.saveBearerToken(token);

        Toast.makeText(requireContext(), "Server URL & Credentials saved securely!", Toast.LENGTH_SHORT).show();
    }

    private void clearCredentials() {
        SecurePreferences prefs = SecurePreferences.getInstance(requireContext());
        prefs.clearCredentials();
        editServerUrl.setText("");
        editBearerToken.setText("");
        txtConnectionStatus.setText("Status: Not Tested");
        txtConnectionStatus.setTextColor(Color.BLACK);
        txtStatusDetails.setText("Tap below to test server reachability at GET /health");
        Toast.makeText(requireContext(), "Credentials cleared", Toast.LENGTH_SHORT).show();
    }

    private void testHealthCheck() {
        String rawUrl = editServerUrl.getText() != null ? editServerUrl.getText().toString().trim() : "";
        if (TextUtils.isEmpty(rawUrl)) {
            editServerUrl.setError("Server URL is required to test connection");
            return;
        }

        String normalizedUrl = SecurePreferences.normalizeUrl(rawUrl);
        editServerUrl.setText(normalizedUrl);
        String healthUrl = normalizedUrl + "/health";

        btnTestHealth.setEnabled(false);
        progressHealth.setVisibility(View.VISIBLE);
        txtConnectionStatus.setText("Status: Testing connection...");
        txtConnectionStatus.setTextColor(Color.DKGRAY);
        txtStatusDetails.setText("Sending GET " + healthUrl + "...");

        ApiClient.getInstance().getApi().checkHealth(healthUrl, "1").enqueue(new Callback<HealthResponse>() {
            @Override
            public void onResponse(@NonNull Call<HealthResponse> call, @NonNull Response<HealthResponse> response) {
                if (!isAdded()) return;
                progressHealth.setVisibility(View.GONE);
                btnTestHealth.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().isOk()) {
                    txtConnectionStatus.setText("Status: Connected (Server Health OK)");
                    txtConnectionStatus.setTextColor(Color.parseColor("#2E7D32")); // Green
                    txtStatusDetails.setText("Server responds status: 'ok'. API endpoint is reachable!");
                } else {
                    txtConnectionStatus.setText("Status: Health Check Failed (HTTP " + response.code() + ")");
                    txtConnectionStatus.setTextColor(Color.parseColor("#C62828")); // Red
                    txtStatusDetails.setText("Server returned error response code: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<HealthResponse> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                progressHealth.setVisibility(View.GONE);
                btnTestHealth.setEnabled(true);

                txtConnectionStatus.setText("Status: Connection Error");
                txtConnectionStatus.setTextColor(Color.parseColor("#C62828")); // Red
                txtStatusDetails.setText("Failed to connect: " + t.getLocalizedMessage() + "\nVerify server URL is HTTPS and running.");
            }
        });
    }
}
