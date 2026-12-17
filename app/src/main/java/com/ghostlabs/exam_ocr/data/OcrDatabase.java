package com.ghostlabs.exam_ocr.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {OcrResult.class}, version = 1, exportSchema = false)
public abstract class OcrDatabase extends RoomDatabase {

    private static volatile OcrDatabase INSTANCE;

    public abstract OcrDao ocrDao();

    public static OcrDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (OcrDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            OcrDatabase.class,
                            "exam_ocr_database"
                    ).fallbackToDestructiveMigration().build();
                }
            }
        }
        return INSTANCE;
    }
}
