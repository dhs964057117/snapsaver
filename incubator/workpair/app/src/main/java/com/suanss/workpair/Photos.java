package com.suanss.workpair;

import android.content.Context;
import android.graphics.*;
import androidx.exifinterface.media.ExifInterface;
import android.net.Uri;
import java.io.*;

public final class Photos {
    private Photos() { }
    public static String importPhoto(Context context, Uri uri, ReportStore store) throws IOException {
        File temporary = File.createTempFile("import-", ".image", context.getCacheDir());
        try {
            try (InputStream input = context.getContentResolver().openInputStream(uri);
                 FileOutputStream output = new FileOutputStream(temporary)) {
                if (input == null) throw new IOException("The selected photo could not be opened");
                byte[] buffer = new byte[8192];
                long total = 0;
                int length;
                while ((length = input.read(buffer)) != -1) {
                    total += length;
                    if (total > 50L * 1024 * 1024) throw new IOException("Choose a photo smaller than 50 MB");
                    output.write(buffer, 0, length);
                }
            }
            Bitmap bitmap = decode(temporary, 2000);
            if (bitmap == null) throw new IOException("This image format could not be read");
            try {
                ExifInterface exif = new ExifInterface(temporary.getPath());
                int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                Matrix transform = new Matrix();
                switch (orientation) {
                    case ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> transform.setScale(-1, 1);
                    case ExifInterface.ORIENTATION_ROTATE_180 -> transform.setRotate(180);
                    case ExifInterface.ORIENTATION_FLIP_VERTICAL -> transform.setScale(1, -1);
                    case ExifInterface.ORIENTATION_TRANSPOSE -> { transform.setRotate(90); transform.postScale(-1, 1); }
                    case ExifInterface.ORIENTATION_ROTATE_90 -> transform.setRotate(90);
                    case ExifInterface.ORIENTATION_TRANSVERSE -> { transform.setRotate(270); transform.postScale(-1, 1); }
                    case ExifInterface.ORIENTATION_ROTATE_270 -> transform.setRotate(270);
                    default -> { }
                }
                if (!transform.isIdentity()) {
                    Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), transform, true);
                    if (rotated != bitmap) { bitmap.recycle(); bitmap = rotated; }
                }
            } catch (IOException ignored) { /* Images without EXIF are still valid photos. */ }
            String filename = ReportRules.id() + ".jpg";
            File destination = store.photo(filename);
            try (FileOutputStream output = new FileOutputStream(destination)) {
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)) throw new IOException("The photo could not be saved");
                output.getFD().sync();
            } catch (IOException error) { destination.delete(); throw error; }
            finally { bitmap.recycle(); }
            return filename;
        } finally { temporary.delete(); }
    }
    public static Bitmap decode(File file, int size) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth < 1 || bounds.outHeight < 1) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / options.inSampleSize > size) options.inSampleSize *= 2;
        return BitmapFactory.decodeFile(file.getPath(), options);
    }
    public static String demoPhoto(ReportStore store, boolean after) throws IOException {
        Bitmap bitmap = Bitmap.createBitmap(900, 680, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(Color.rgb(236, 239, 232));
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.rgb(130, 148, 142));
        paint.setStrokeWidth(55);
        canvas.drawLine(180, 260, 450, 260, paint);
        canvas.drawLine(450, 260, 450, 470, paint);
        canvas.drawLine(450, 470, 730, 470, paint);
        paint.setColor(after ? Color.rgb(8,127,114) : Color.rgb(208,104,65));
        canvas.drawCircle(450, 350, 60, paint);
        if (!after) {
            paint.setStrokeWidth(10);
            canvas.drawLine(530, 340, 565, 365, paint);
            canvas.drawLine(530, 390, 565, 415, paint);
        }
        paint.setColor(Color.rgb(41, 59, 54));
        paint.setTextSize(28);
        canvas.drawText("DEMO ILLUSTRATION - NOT A CLIENT PHOTO", 50, 70, paint);
        canvas.drawText(after ? "AFTER: connection replaced" : "BEFORE: leaking connection", 50, 620, paint);
        String name = ReportRules.id() + ".jpg";
        try (FileOutputStream output = new FileOutputStream(store.photo(name))) { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output); }
        finally { bitmap.recycle(); }
        return name;
    }
}
