package com.ghostlabs.exam_ocr.data;

import android.net.Uri;

import java.util.UUID;

public class OcrQueueItem {

    public enum Status {
        QUEUED,
        OPTIMIZING,
        UPLOADING,
        SUCCESS,
        ERROR
    }

    private final String id;
    private final Uri uri;
    private String imageName;
    private Status status;
    private String errorMessage;
    private OcrResult result;

    public OcrQueueItem(Uri uri, String imageName) {
        this.id = UUID.randomUUID().toString();
        this.uri = uri;
        this.imageName = imageName != null ? imageName : "image_" + System.currentTimeMillis();
        this.status = Status.QUEUED;
    }

    public String getId() { return id; }
    public Uri getUri() { return uri; }
    public String getImageName() { return imageName; }
    public void setImageName(String imageName) { this.imageName = imageName; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public OcrResult getResult() { return result; }
    public void setResult(OcrResult result) { this.result = result; }
}
