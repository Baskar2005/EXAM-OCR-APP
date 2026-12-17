package com.ghostlabs.exam_ocr.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OcrRepository {

    private final OcrDao ocrDao;
    private final ExecutorService executorService;

    public interface OnResultSavedListener {
        void onSaved(long id);
    }

    public interface Callback<T> {
        void onResult(T result);
    }

    public OcrRepository(Context context) {
        OcrDatabase db = OcrDatabase.getDatabase(context);
        ocrDao = db.ocrDao();
        executorService = Executors.newFixedThreadPool(4);
    }

    public void insert(OcrResult result, OnResultSavedListener listener) {
        executorService.execute(() -> {
            long id = ocrDao.insert(result);
            if (listener != null) {
                listener.onSaved(id);
            }
        });
    }

    public void update(OcrResult result) {
        executorService.execute(() -> ocrDao.update(result));
    }

    public void delete(OcrResult result) {
        executorService.execute(() -> ocrDao.delete(result));
    }

    public void deleteById(long id) {
        executorService.execute(() -> ocrDao.deleteById(id));
    }

    public void deleteAll() {
        executorService.execute(ocrDao::deleteAll);
    }

    public LiveData<List<OcrResult>> getAllResults() {
        return ocrDao.getAllResultsLiveData();
    }

    public void getAllResultsSync(Callback<List<OcrResult>> callback) {
        executorService.execute(() -> {
            List<OcrResult> results = ocrDao.getAllResultsSync();
            if (callback != null) {
                callback.onResult(results);
            }
        });
    }

    public LiveData<OcrResult> getResultById(long id) {
        return ocrDao.getResultByIdLiveData(id);
    }

    public LiveData<List<OcrResult>> searchResults(String query) {
        return ocrDao.searchResults(query);
    }
}
