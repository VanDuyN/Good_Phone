package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.net.Uri;
import android.os.Looper;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class)
public class SavedFileTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void aLongerOldFileIsReplacedWhole() throws Exception {
        File file = folder.newFile("orders.csv");
        Files.write(file.toPath(), new byte[]{9, 9, 9, 9});

        assertTrue(write(file));
        assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(file.toPath()));
    }

    @Test
    public void aPlaceThatCannotBeWrittenIsReported() throws Exception {
        assertFalse(write(new File(folder.getRoot(), "missing/orders.csv")));
    }

    private static boolean write(File file) throws InterruptedException {
        AtomicReference<Boolean> answer = new AtomicReference<>();
        SavedFile.write(RuntimeEnvironment.getApplication(), Uri.fromFile(file),
                new byte[]{1, 2}, answer::set);
        for (int i = 0; i < 100 && answer.get() == null; i++) {
            Thread.sleep(20);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        return answer.get();
    }
}
