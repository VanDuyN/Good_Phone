package com.example.goodphone.diagnostics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class CrashHandlerTest {
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private final List<Throwable> passedOn = new ArrayList<>();

    @Test
    public void keepsTheCrashAndPassesItOn() throws Exception {
        Throwable crash = new IllegalStateException("boom");
        new CrashHandler(folder.getRoot(), "1.0", (thread, error) -> passedOn.add(error))
                .uncaughtException(Thread.currentThread(), crash);

        String report = new String(Files.readAllBytes(
                new File(folder.getRoot(), "last_crash.txt").toPath()), StandardCharsets.UTF_8);
        assertTrue(report, report.contains("version 1.0"));
        assertTrue(report, report.contains("IllegalStateException: boom"));
        assertEquals(1, passedOn.size());
        assertSame(crash, passedOn.get(0));
    }

    @Test
    public void passesTheCrashOnWhenItCannotBeKept() {
        Throwable crash = new IllegalStateException("boom");
        new CrashHandler(new File(folder.getRoot(), "missing"), "1.0",
                (thread, error) -> passedOn.add(error))
                .uncaughtException(Thread.currentThread(), crash);

        assertSame(crash, passedOn.get(0));
    }
}
