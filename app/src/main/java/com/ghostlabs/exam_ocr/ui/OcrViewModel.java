package com.ghostlabs.exam_ocr.ui;

import android.app.Application;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.ghostlabs.exam_ocr.data.OcrRepository;
import com.ghostlabs.exam_ocr.data.OcrResult;

import java.util.List;

public class OcrViewModel extends AndroidViewModel {

    private final OcrRepository repository;

    private final MutableLiveData<OcrResult> activeResult = new MutableLiveData<>();
    private final MutableLiveData<Uri> selectedImageUri = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isOcrInProgress = new MutableLiveData<>(false);
    private final MutableLiveData<String> ocrErrorMessage = new MutableLiveData<>();

    public OcrViewModel(@NonNull Application application) {
        super(application);
        repository = new OcrRepository(application);
    }

    public LiveData<OcrResult> getActiveResult() {
        return activeResult;
    }

    public void setActiveResult(OcrResult result) {
        activeResult.setValue(result);
    }

    public LiveData<Uri> getSelectedImageUri() {
        return selectedImageUri;
    }

    public void setSelectedImageUri(Uri uri) {
        selectedImageUri.setValue(uri);
    }

    public LiveData<Boolean> getIsOcrInProgress() {
        return isOcrInProgress;
    }

    public void setOcrInProgress(boolean inProgress) {
        isOcrInProgress.setValue(inProgress);
    }

    public LiveData<String> getOcrErrorMessage() {
        return ocrErrorMessage;
    }

    public void setOcrErrorMessage(String error) {
        ocrErrorMessage.setValue(error);
    }

    public LiveData<List<OcrResult>> getAllResults() {
        return repository.getAllResults();
    }

    public LiveData<List<OcrResult>> searchResults(String query) {
        return repository.searchResults(query);
    }

    public void insertResult(OcrResult result, OcrRepository.OnResultSavedListener listener) {
        repository.insert(result, listener);
    }

    public void updateResult(OcrResult result) {
        repository.update(result);
    }

    public void deleteResult(OcrResult result) {
        repository.delete(result);
    }

    public void deleteAllResults() {
        repository.deleteAll();
    }

    public void getAllResultsSync(OcrRepository.Callback<List<OcrResult>> callback) {
        repository.getAllResultsSync(callback);
    }
}
