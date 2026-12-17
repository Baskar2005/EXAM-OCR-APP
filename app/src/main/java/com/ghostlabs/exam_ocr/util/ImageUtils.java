package com.ghostlabs.exam_ocr.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ImageUtils {

    public static File prepareImageForUpload(Context context, Uri imageUri, int maxMb, int quality) throws Exception {
        return standardizeAndCompressImage(context, imageUri, 2048, quality, maxMb);
    }

    public static File standardizeAndCompressImage(Context context, Uri imageUri, int targetMaxDimension, int quality, int maxMb) throws Exception {
        // 1. Get EXIF orientation
        int rotationDegrees = 0;
        try (InputStream exifStream = context.getContentResolver().openInputStream(imageUri)) {
            if (exifStream != null) {
                ExifInterface exif = new ExifInterface(exifStream);
                int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                rotationDegrees = exifToDegrees(orientation);
            }
        } catch (Exception ignored) {}

        // 2. Decode bounds first to calculate inSampleSize (prevents memory lag/OOM)
        BitmapFactory.Options boundsOptions = new BitmapFactory.Options();
        boundsOptions.inJustDecodeBounds = true;
        try (InputStream boundsStream = context.getContentResolver().openInputStream(imageUri)) {
            BitmapFactory.decodeStream(boundsStream, null, boundsOptions);
        }

        int sampleSize = calculateInSampleSize(boundsOptions, targetMaxDimension, targetMaxDimension);
        BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
        decodeOptions.inSampleSize = sampleSize;

        // 3. Decode scaled bitmap efficiently
        Bitmap bitmap;
        try (InputStream decodeStream = context.getContentResolver().openInputStream(imageUri)) {
            bitmap = BitmapFactory.decodeStream(decodeStream, null, decodeOptions);
        }

        if (bitmap == null) {
            throw new IllegalArgumentException("Invalid image file format");
        }

        // 4. Rotate bitmap if needed
        if (rotationDegrees != 0) {
            bitmap = rotateBitmap(bitmap, rotationDegrees);
        }

        // 5. Precise scale down if bitmap exceeds targetMaxDimension
        int currentMax = Math.max(bitmap.getWidth(), bitmap.getHeight());
        if (currentMax > targetMaxDimension) {
            float scale = (float) targetMaxDimension / currentMax;
            int newWidth = Math.round(bitmap.getWidth() * scale);
            int newHeight = Math.round(bitmap.getHeight() * scale);
            bitmap = Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
        }

        // 6. Compress to JPEG
        File cacheFile = new File(getCacheQueueDir(context), "ocr_upload_" + System.currentTimeMillis() + "_" + (int)(Math.random()*1000) + ".jpg");
        long maxSizeBytes = (long) maxMb * 1024 * 1024;
        int currentQuality = Math.min(Math.max(quality, 10), 100);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, currentQuality, baos);

        while (baos.size() > maxSizeBytes && currentQuality > 20) {
            baos.reset();
            currentQuality -= 15;
            bitmap.compress(Bitmap.CompressFormat.JPEG, currentQuality, baos);
        }

        try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
            fos.write(baos.toByteArray());
            fos.flush();
        }

        return cacheFile;
    }

    private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    public static Bitmap rotateBitmap(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    private static int exifToDegrees(int exifOrientation) {
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_90) return 90;
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_180) return 180;
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_270) return 270;
        return 0;
    }

    public static File getCacheQueueDir(Context context) {
        File dir = new File(context.getCacheDir(), "ocr_images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }
}
