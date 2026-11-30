package com.tranquochuy.parkpin.photos;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import androidx.lifecycle.SavedStateHandle;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.tranquochuy.parkpin.R;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.OutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class CameraCaptureTest {
    @Test public void restoredCaptureCanBeCancelledAndLaunchFailureKeepsThePriorPhoto() {
        Application app = ApplicationProvider.getApplicationContext();
        main(() -> {
            SavedStateHandle handle = new SavedStateHandle();
            PhotoDraftViewModel before = new PhotoDraftViewModel(app, handle);
            before.initialize("previous.jpg");
            Uri first = before.beginCapture();
            assertNotNull(first);
            assertEquals(app.getPackageName() + ".camera", first.getAuthority());
            assertTrue(before.current().capturing);

            // Simulate a new ViewModel created from saved state while Camera is open.
            PhotoDraftViewModel restored = new PhotoDraftViewModel(app, handle);
            try {
                assertTrue(restored.current().capturing);
                restored.finishCapture(false);
                assertPriorPhoto(restored);
                assertDeleted(app, first);

                Uri retry = restored.beginCapture();
                assertNotNull(retry);
                // The Fragment calls this when TakePicture cannot launch an activity.
                restored.captureFailed();
                assertPriorPhoto(restored);
                assertEquals(app.getString(R.string.g6_camera_unavailable), restored.current().error);
                assertDeleted(app, retry);
            } finally {
                restored.onCleared();
                before.onCleared();
            }
        });
    }

    @Test public void captureImportUsesTheG4JpegPipelineAndCleansItsTemporaryFile() throws Exception {
        Application app = ApplicationProvider.getApplicationContext();
        AtomicReference<Uri> output = new AtomicReference<>();
        AtomicReference<PhotoDraftViewModel> draft = new AtomicReference<>();
        AtomicReference<PhotoDraftViewModel.State> result = new AtomicReference<>();
        CountDownLatch imported = new CountDownLatch(1);
        main(() -> {
            PhotoDraftViewModel viewModel = new PhotoDraftViewModel(app, new SavedStateHandle());
            viewModel.initialize(null);
            draft.set(viewModel);
            output.set(viewModel.beginCapture());
            viewModel.state().observeForever(state -> {
                if (state.changed || state.error != null) {
                    result.set(state);
                    imported.countDown();
                }
            });
        });
        try {
            assertNotNull(output.get());
            Bitmap image = Bitmap.createBitmap(1800, 200, Bitmap.Config.ARGB_8888);
            try (OutputStream out = app.getContentResolver().openOutputStream(output.get())) {
                assertNotNull(out);
                assertTrue(image.compress(Bitmap.CompressFormat.JPEG, 90, out));
            } finally {
                image.recycle();
            }
            main(() -> draft.get().finishCapture(true));
            assertTrue("Camera import did not finish", imported.await(10, TimeUnit.SECONDS));
            assertEquals(null, result.get().error);
            File jpeg = PhotoStorage.file(app, result.get().path);
            assertNotNull(jpeg);
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(jpeg.getPath(), bounds);
            assertEquals("image/jpeg", bounds.outMimeType);
            assertTrue(bounds.outWidth > 0 && bounds.outWidth <= 1600);
            assertDeleted(app, output.get());
        } finally {
            main(() -> draft.get().onCleared());
        }
    }

    private static void assertPriorPhoto(PhotoDraftViewModel draft) {
        assertEquals("previous.jpg", draft.current().path);
        assertTrue(draft.current().canChange());
        assertFalse(draft.current().changed);
    }

    private static void assertDeleted(Application app, Uri output) {
        assertThrows(FileNotFoundException.class, () -> {
            try (var file = app.getContentResolver().openFileDescriptor(output, "r")) {
                assertNotNull(file);
            }
        });
    }

    private static void main(Runnable action) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(action);
    }
}
