package com.example.carrentalsystem;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.widget.ImageView;

import com.squareup.picasso.Picasso;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ImageLoader {

    private ImageLoader() {
    }

    public static void load(String imageSource, ImageView target) {
        if (target == null) {
            return;
        }
        if (imageSource == null || imageSource.trim().isEmpty()) {
            applyPlaceholder(target);
            return;
        }
        String trimmed = imageSource.trim();
        if (trimmed.startsWith("data:image")) {
            int commaIndex = trimmed.indexOf(',');
            if (commaIndex > 0 && commaIndex < trimmed.length() - 1) {
                try {
                    byte[] bytes = Base64.decode(trimmed.substring(commaIndex + 1), Base64.DEFAULT);
                    Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (bitmap != null) {
                        applyPhotoStyle(target);
                        target.setImageBitmap(bitmap);
                        return;
                    }
                } catch (IllegalArgumentException ignored) {
                    // Fall through to default placeholder.
                }
            }
            applyPlaceholder(target);
            return;
        }
        applyPhotoStyle(target);
        Picasso.get()
                .load(trimmed)
                .placeholder(R.drawable.ic_car_placeholder)
                .error(R.drawable.ic_car_placeholder)
                .into(target);
    }

    private static void applyPlaceholder(ImageView target) {
        int pad = Math.round(8 * target.getResources().getDisplayMetrics().density);
        target.setPadding(pad, pad, pad, pad);
        target.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        target.setImageResource(R.drawable.ic_car_placeholder);
    }

    private static void applyPhotoStyle(ImageView target) {
        target.setPadding(0, 0, 0, 0);
        target.setScaleType(ImageView.ScaleType.CENTER_CROP);
    }

    public static Bitmap decodeSampledBitmapFromUri(Context context, Uri uri, int maxDim) throws IOException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream s1 = context.getContentResolver().openInputStream(uri)) {
            if (s1 == null) {
                return null;
            }
            BitmapFactory.decodeStream(s1, null, bounds);
        }
        int sampleSize = 1;
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        while (longest / sampleSize > maxDim * 2) {
            sampleSize *= 2;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sampleSize;
        try (InputStream s2 = context.getContentResolver().openInputStream(uri)) {
            if (s2 == null) {
                return null;
            }
            return BitmapFactory.decodeStream(s2, null, opts);
        }
    }

    public static String encodeBitmapToDataUri(Bitmap source) {
        if (source == null) {
            return "";
        }
        int maxDim = 480;
        int width = source.getWidth();
        int height = source.getHeight();
        Bitmap scaled = source;
        if (width > maxDim || height > maxDim) {
            float scale = Math.min((float) maxDim / width, (float) maxDim / height);
            int targetW = Math.max(1, Math.round(width * scale));
            int targetH = Math.max(1, Math.round(height * scale));
            scaled = Bitmap.createScaledBitmap(source, targetW, targetH, true);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, 70, out);
        String base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
        return "data:image/jpeg;base64," + base64;
    }
}
