package com.nexstudy.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public final class ProfilePhotoStorage {

    private static final String FILE_NAME = "profile_photo.jpg";
    private static final int OUTPUT_SIZE = 512;

    private ProfilePhotoStorage() {}

    public static File photoFile(Context context) {
        return new File(context.getFilesDir(), FILE_NAME);
    }

    public static boolean hasPhoto(Context context) {
        return photoFile(context).exists();
    }

    public static Bitmap loadBitmap(Context context) {
        File file = photoFile(context);
        if (!file.exists()) {
            return null;
        }
        return BitmapFactory.decodeFile(file.getAbsolutePath());
    }

    public static boolean saveFromUri(Context context, Uri uri) {
        if (uri == null) {
            return false;
        }
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return false;
            }
            Bitmap bitmap = BitmapFactory.decodeStream(in);
            if (bitmap == null) {
                return false;
            }
            Bitmap fitted = fitInsideSquare(bitmap, OUTPUT_SIZE);
            try (FileOutputStream out = new FileOutputStream(photoFile(context))) {
                fitted.compress(Bitmap.CompressFormat.JPEG, 90, out);
            }
            if (fitted != bitmap) {
                fitted.recycle();
            }
            bitmap.recycle();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public static void delete(Context context) {
        File file = photoFile(context);
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    /** Affiche toute l'image dans un carre (sans couper les bords). */
    private static Bitmap fitInsideSquare(Bitmap source, int size) {
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        canvas.drawColor(0xFF161B22);

        float scale = Math.min((float) size / source.getWidth(), (float) size / source.getHeight());
        float dw = source.getWidth() * scale;
        float dh = source.getHeight() * scale;
        float left = (size - dw) / 2f;
        float top = (size - dh) / 2f;

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(source, null, new RectF(left, top, left + dw, top + dh), paint);
        return output;
    }
}
