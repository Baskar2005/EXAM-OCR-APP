package com.ghostlabs.exam_ocr.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface OcrDao {

    @Insert
    long insert(OcrResult ocrResult);

    @Update
    void update(OcrResult ocrResult);

    @Delete
    void delete(OcrResult ocrResult);

    @Query("DELETE FROM ocr_results WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM ocr_results")
    void deleteAll();

    @Query("SELECT * FROM ocr_results ORDER BY createdTimestamp DESC")
    LiveData<List<OcrResult>> getAllResultsLiveData();

    @Query("SELECT * FROM ocr_results ORDER BY createdTimestamp DESC")
    List<OcrResult> getAllResultsSync();

    @Query("SELECT * FROM ocr_results WHERE id = :id")
    LiveData<OcrResult> getResultByIdLiveData(long id);

    @Query("SELECT * FROM ocr_results WHERE id = :id")
    OcrResult getResultByIdSync(long id);

    @Query("SELECT * FROM ocr_results WHERE studentName LIKE '%' || :query || '%' OR rollNo LIKE '%' || :query || '%' OR courseCodeAndName LIKE '%' || :query || '%' ORDER BY createdTimestamp DESC")
    LiveData<List<OcrResult>> searchResults(String query);
}
