package com.ghostlabs.exam_ocr.network;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Url;

public interface ExamOcrApi {

    @GET
    Call<HealthResponse> checkHealth(
            @Url String url,
            @Header("ngrok-skip-browser-warning") String ngrokHeader
    );

    @Multipart
    @POST
    Call<OcrResponse> uploadOcrImage(
            @Url String url,
            @Header("Authorization") String authorization,
            @Header("ngrok-skip-browser-warning") String ngrokHeader,
            @Part MultipartBody.Part file
    );

    @Multipart
    @POST
    Call<List<OcrResponse>> uploadBatchOcrImages(
            @Url String url,
            @Header("Authorization") String authorization,
            @Header("ngrok-skip-browser-warning") String ngrokHeader,
            @Part List<MultipartBody.Part> files
    );
}
