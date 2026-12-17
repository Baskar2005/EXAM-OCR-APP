package com.ghostlabs.exam_ocr.ui;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ghostlabs.exam_ocr.R;
import com.ghostlabs.exam_ocr.data.OcrDatabase;
import com.ghostlabs.exam_ocr.data.OcrQueueItem;
import com.ghostlabs.exam_ocr.data.OcrResult;
import com.ghostlabs.exam_ocr.network.ApiClient;
import com.ghostlabs.exam_ocr.network.OcrResponse;
import com.ghostlabs.exam_ocr.util.ImageUtils;
import com.ghostlabs.exam_ocr.util.SecurePreferences;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

public class CaptureFragment extends Fragment {

    private OcrViewModel viewModel;

    private ImageView imgPreview;
    private TextView txtNoImage;
    private LinearLayout layoutImageActions;
    private MaterialCardView cardFileInfo;
    private TextView txtFileName;
    private TextView txtFileSize;
    private Button btnProcessOcr;
    private MaterialCardView cardProgress;
    private TextView txtProgressMessage;
    private QueueAdapter queueAdapter;

    private Uri currentImageUri;
    private Uri cameraTempUri;
    private Bitmap currentBitmap;

    private final List<OcrQueueItem> queueItems = new ArrayList<>();
    private ActivityResultLauncher<String> multiGalleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private ActivityResultLauncher<String> cameraPermissionLauncher;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_capture, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(OcrViewModel.class);

        imgPreview = view.findViewById(R.id.img_preview);
        txtNoImage = view.findViewById(R.id.txt_no_image);
        layoutImageActions = view.findViewById(R.id.layout_image_actions);
        cardFileInfo = view.findViewById(R.id.card_file_info);
        txtFileName = view.findViewById(R.id.txt_file_name);
        txtFileSize = view.findViewById(R.id.txt_file_size);
        btnProcessOcr = view.findViewById(R.id.btn_process_ocr);
        cardProgress = view.findViewById(R.id.card_progress);
        txtProgressMessage = view.findViewById(R.id.txt_progress_message);
        RecyclerView recyclerQueue = view.findViewById(R.id.recycler_queue);

        queueAdapter = new QueueAdapter();
        recyclerQueue.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        recyclerQueue.setAdapter(queueAdapter);

        queueAdapter.setOnItemRemoveListener(position -> {
            if (position >= 0 && position < queueItems.size()) {
                queueItems.remove(position);
                queueAdapter.setItems(queueItems);
                if (queueItems.isEmpty()) {
                    clearSelectedImage();
                } else {
                    handleSelectedImage(queueItems.get(0).getUri());
                }
            }
        });

        Button btnSelectGallery = view.findViewById(R.id.btn_select_gallery);
        Button btnTakePhoto = view.findViewById(R.id.btn_take_photo);
        Button btnRotate = view.findViewById(R.id.btn_rotate_image);
        Button btnClear = view.findViewById(R.id.btn_clear_image);

        multiGalleryLauncher = registerForActivityResult(new ActivityResultContracts.GetMultipleContents(), uris -> {
            if (uris != null && !uris.isEmpty()) {
                if (queueItems.size() + uris.size() > 20) {
                    Toast.makeText(requireContext(), "Maximum limit is 20 images per batch", Toast.LENGTH_LONG).show();
                    return;
                }
                for (Uri uri : uris) {
                    queueItems.add(new OcrQueueItem(uri, "gallery_" + System.currentTimeMillis() + ".jpg"));
                }
                queueAdapter.setItems(queueItems);
                handleSelectedImage(queueItems.get(0).getUri());
                btnProcessOcr.setEnabled(true);
            }
        });

        cameraLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
            if (success && cameraTempUri != null) {
                if (queueItems.size() >= 20) {
                    Toast.makeText(requireContext(), "Maximum limit is 20 images per batch", Toast.LENGTH_LONG).show();
                    return;
                }
                OcrQueueItem item = new OcrQueueItem(cameraTempUri, "cam_" + System.currentTimeMillis() + ".jpg");
                queueItems.add(item);
                queueAdapter.setItems(queueItems);
                handleSelectedImage(cameraTempUri);
                btnProcessOcr.setEnabled(true);
            }
        });

        cameraPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                startCameraIntent();
            } else {
                Toast.makeText(requireContext(), "Camera permission is required to take photos", Toast.LENGTH_SHORT).show();
            }
        });

        btnSelectGallery.setOnClickListener(v -> multiGalleryLauncher.launch("image/*"));
        btnTakePhoto.setOnClickListener(v -> launchCamera());
        btnRotate.setOnClickListener(v -> rotateCurrentImage());
        btnClear.setOnClickListener(v -> clearSelectedImage());
        btnProcessOcr.setOnClickListener(v -> processBatchOcrUpload());

        viewModel.getIsOcrInProgress().observe(getViewLifecycleOwner(), inProgress -> {
            if (inProgress != null) {
                cardProgress.setVisibility(inProgress ? View.VISIBLE : View.GONE);
                btnProcessOcr.setEnabled(!inProgress && !queueItems.isEmpty());
            }
        });
    }

    private void launchCamera() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCameraIntent();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCameraIntent() {
        try {
            Context context = requireContext();
            File cacheDir = new File(context.getCacheDir(), "camera_photos");
            if (!cacheDir.exists()) {
                cacheDir.mkdirs();
            }
            File photoFile = new File(cacheDir, "photo_" + System.currentTimeMillis() + ".jpg");
            cameraTempUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", photoFile);
            cameraLauncher.launch(cameraTempUri);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to launch camera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSelectedImage(Uri uri) {
        this.currentImageUri = uri;
        viewModel.setSelectedImageUri(uri);

        try {
            InputStream is = requireContext().getContentResolver().openInputStream(uri);
            if (is != null) {
                currentBitmap = BitmapFactory.decodeStream(is);
                is.close();
            }

            imgPreview.setImageBitmap(currentBitmap);
            txtNoImage.setVisibility(View.GONE);
            layoutImageActions.setVisibility(View.VISIBLE);
            cardFileInfo.setVisibility(View.VISIBLE);

            long fileSize = getFileSizeFromUri(uri);
            float fileSizeMb = fileSize / (1024f * 1024f);

            SecurePreferences prefs = SecurePreferences.getInstance(requireContext());
            int maxMb = prefs.getMaxImageSizeMb();

            txtFileName.setText("Image: " + uri.getLastPathSegment() + " (Batch Queue: " + queueItems.size() + "/20)");
            txtFileSize.setText(String.format(Locale.US, "Original Size: %.2f MB (Will be resized to max 2048px JPEG 85%%)", fileSizeMb));
            btnProcessOcr.setEnabled(true);
        } catch (Exception e) {
            Toast.makeText(requireContext(), "Failed to load image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private long getFileSizeFromUri(Uri uri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                long size = inputStream.available();
                inputStream.close();
                return size;
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private void rotateCurrentImage() {
        if (currentBitmap != null) {
            currentBitmap = ImageUtils.rotateBitmap(currentBitmap, 90f);
            imgPreview.setImageBitmap(currentBitmap);
        }
    }

    private void clearSelectedImage() {
        currentImageUri = null;
        currentBitmap = null;
        queueItems.clear();
        queueAdapter.setItems(queueItems);
        viewModel.setSelectedImageUri(null);
        imgPreview.setImageDrawable(null);
        txtNoImage.setVisibility(View.VISIBLE);
        layoutImageActions.setVisibility(View.GONE);
        cardFileInfo.setVisibility(View.GONE);
        btnProcessOcr.setEnabled(false);
    }

    private void processBatchOcrUpload() {
        if (queueItems.isEmpty()) {
            Toast.makeText(requireContext(), "Please select or snap at least one image", Toast.LENGTH_SHORT).show();
            return;
        }

        SecurePreferences prefs = SecurePreferences.getInstance(requireContext());
        String serverUrl = prefs.getServerUrl();
        String token = prefs.getBearerToken();

        if (TextUtils.isEmpty(serverUrl) || TextUtils.isEmpty(token)) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Credentials Missing")
                    .setMessage("Please configure your Server URL and Bearer Token in the Connection tab.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        int maxMb = prefs.getMaxImageSizeMb();
        int quality = prefs.getImageQuality();

        viewModel.setOcrInProgress(true);
        txtProgressMessage.setText("Preparing and standardizing images (max 2048px, JPEG 85%)...");

        executor.execute(() -> {
            try {
                List<File> preparedFiles = new ArrayList<>();
                for (int i = 0; i < queueItems.size(); i++) {
                    OcrQueueItem item = queueItems.get(i);
                    final int index = i;
                    requireActivity().runOnUiThread(() -> {
                        item.setStatus(OcrQueueItem.Status.OPTIMIZING);
                        queueAdapter.notifyItemChanged(index);
                        txtProgressMessage.setText("Standardizing image " + (index + 1) + " of " + queueItems.size() + "...");
                    });

                    // Resize to max 2048 px while preserving aspect ratio, encode as JPEG at about 85% quality, reject > 20 MB
                    File prepared = ImageUtils.standardizeAndCompressImage(requireContext(), item.getUri(), 2048, quality, maxMb);
                    long fileSizeBytes = prepared.length();
                    if (fileSizeBytes > 20L * 1024 * 1024) {
                        throw new IllegalStateException("Image size exceeds maximum limit of 20 MB");
                    }
                    preparedFiles.add(prepared);
                }

                String authHeader = "Bearer " + token;
                OcrDatabase db = OcrDatabase.getDatabase(requireContext());

                if (preparedFiles.size() == 1) {
                    // Single image request: POST /api/ocr
                    File file = preparedFiles.get(0);
                    OcrQueueItem item = queueItems.get(0);

                    requireActivity().runOnUiThread(() -> {
                        item.setStatus(OcrQueueItem.Status.UPLOADING);
                        queueAdapter.notifyItemChanged(0);
                        txtProgressMessage.setText("Uploading image to POST /api/ocr...");
                    });

                    RequestBody reqFile = RequestBody.create(file, MediaType.parse("image/jpeg"));
                    MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), reqFile);

                    Call<OcrResponse> call = ApiClient.getInstance().getApi().uploadOcrImage(serverUrl + "/api/ocr", authHeader, "1", body);
                    Response<OcrResponse> response = call.execute();

                    if (response.isSuccessful() && response.body() != null) {
                        OcrResponse ocrResp = response.body();
                        OcrResult result = OcrResult.fromResponse(ocrResp, file.getName(), item.getUri().toString());
                        long id = db.ocrDao().insert(result);
                        result.setId(id);

                        item.setStatus(OcrQueueItem.Status.SUCCESS);
                        item.setResult(result);

                        requireActivity().runOnUiThread(() -> {
                            queueAdapter.notifyItemChanged(0);
                            viewModel.setOcrInProgress(false);
                            viewModel.setActiveResult(result);
                            Toast.makeText(requireContext(), "OCR Complete & Saved!", Toast.LENGTH_SHORT).show();
                            navigateToResults();
                        });
                    } else {
                        item.setStatus(OcrQueueItem.Status.ERROR);
                        item.setErrorMessage("HTTP " + response.code());
                        handleNetworkErrorResponse(response.code());
                    }
                } else {
                    // Multiple images request: POST /api/ocr/batch
                    List<MultipartBody.Part> parts = new ArrayList<>();
                    for (int i = 0; i < preparedFiles.size(); i++) {
                        File f = preparedFiles.get(i);
                        RequestBody rb = RequestBody.create(f, MediaType.parse("image/jpeg"));
                        parts.add(MultipartBody.Part.createFormData("files", f.getName(), rb));
                        final int idx = i;
                        requireActivity().runOnUiThread(() -> {
                            queueItems.get(idx).setStatus(OcrQueueItem.Status.UPLOADING);
                            queueAdapter.notifyItemChanged(idx);
                        });
                    }

                    requireActivity().runOnUiThread(() -> txtProgressMessage.setText("Uploading batch of " + preparedFiles.size() + " images to POST /api/ocr/batch..."));

                    Call<List<OcrResponse>> call = ApiClient.getInstance().getApi().uploadBatchOcrImages(serverUrl + "/api/ocr/batch", authHeader, "1", parts);
                    Response<List<OcrResponse>> response = call.execute();

                    if (response.isSuccessful() && response.body() != null) {
                        List<OcrResponse> responses = response.body();
                        OcrResult firstResult = null;

                        for (int i = 0; i < responses.size() && i < queueItems.size(); i++) {
                            OcrResponse ocrResp = responses.get(i);
                            OcrQueueItem item = queueItems.get(i);
                            File f = preparedFiles.get(i);

                            OcrResult result = OcrResult.fromResponse(ocrResp, f.getName(), item.getUri().toString());
                            long id = db.ocrDao().insert(result);
                            result.setId(id);

                            item.setStatus(OcrQueueItem.Status.SUCCESS);
                            item.setResult(result);
                            if (firstResult == null) firstResult = result;
                        }

                        final OcrResult finalFirst = firstResult;
                        requireActivity().runOnUiThread(() -> {
                            queueAdapter.notifyDataSetChanged();
                            viewModel.setOcrInProgress(false);
                            if (finalFirst != null) {
                                viewModel.setActiveResult(finalFirst);
                            }
                            Toast.makeText(requireContext(), "Batch OCR Complete (" + responses.size() + " records processed)!", Toast.LENGTH_LONG).show();
                            navigateToResults();
                        });
                    } else {
                        for (OcrQueueItem item : queueItems) {
                            item.setStatus(OcrQueueItem.Status.ERROR);
                        }
                        requireActivity().runOnUiThread(() -> {
                            queueAdapter.notifyDataSetChanged();
                            viewModel.setOcrInProgress(false);
                            handleNetworkErrorResponse(response.code());
                        });
                    }
                }
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> {
                    viewModel.setOcrInProgress(false);
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Processing Error")
                            .setMessage("Failed to process batch upload: " + e.getMessage())
                            .setPositiveButton("OK", null)
                            .show();
                });
            }
        });
    }

    private void handleNetworkErrorResponse(int statusCode) {
        String msg;
        switch (statusCode) {
            case 400:
                msg = "400: Invalid or unreadable image format.";
                break;
            case 401:
                msg = "401: Missing or invalid Bearer token. Please check your token in Settings/Connection.";
                break;
            case 413:
                msg = "413: Image file or batch size exceeds the 20 MB limit.";
                break;
            case 503:
                msg = "503: Server is not configured with OCR_API_TOKEN.";
                break;
            default:
                msg = "Server returned error code " + statusCode;
                break;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("OCR Request Failed")
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .show();
    }

    private void navigateToResults() {
        if (getActivity() != null) {
            View bottomNav = getActivity().findViewById(R.id.bottom_navigation);
            if (bottomNav != null) {
                bottomNav.findViewById(R.id.nav_results).performClick();
            }
        }
    }
}
