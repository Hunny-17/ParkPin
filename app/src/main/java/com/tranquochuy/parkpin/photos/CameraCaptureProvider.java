package com.tranquochuy.parkpin.photos;

import android.content.Context;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.IOException;

/** Shares only temporary camera outputs with the system camera. */
public final class CameraCaptureProvider extends FileProvider {
    private static final String DIRECTORY = "parking_capture";

    static File create(Context context) throws IOException {
        File directory = new File(context.getCacheDir(), DIRECTORY);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Could not create camera capture directory");
        }
        return File.createTempFile("capture-", ".jpg", directory);
    }

    static File restore(Context context, String name) {
        return new File(new File(context.getCacheDir(), DIRECTORY), name);
    }

    static Uri uri(Context context, File file) {
        return getUriForFile(context, context.getPackageName() + ".camera", file);
    }
}
