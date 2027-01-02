package com.example.annapurna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class PdfImportUtilTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private final byte[] pdf = new byte[] {'%', 'P', 'D', 'F'};
    private final byte[] jpeg = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0};
    private final byte[] png = new byte[] {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private final String recipeText = "Tomato Rice\n\nIngredients:\n2 cups rice\n1 tomato\n\n"
            + "Instructions:\nRinse the rice.\nCook until tender.";

    @After
    public void restoreExtractor() {
        PdfImportUtil.extractor = PdfRecipeTextExtractor::extract;
    }

    private PdfRecipeTextExtractor.Error errorFor(PdfRecipeTextExtractor.Error error) {
        PdfImportUtil.extractor = (context, bytes) -> new PdfRecipeTextExtractor.Extracted(
                "", Collections.emptyList(), 0, error);
        return PdfImportUtil.importBytes(null, pdf).error;
    }

    @Test
    public void extractedTextBecomesDraft() {
        PdfImportUtil.extractor = (context, bytes) -> new PdfRecipeTextExtractor.Extracted(
                recipeText, Collections.emptyList(), 0, null);

        PdfImportUtil.Result result = PdfImportUtil.importBytes(null, pdf);

        assertNull(result.error);
        assertEquals("Tomato Rice", result.draft.getTitle());
        assertEquals("2 cups rice\n1 tomato", result.draft.getIngredientsText());
        assertEquals("Rinse the rice.\nCook until tender.", result.draft.getInstructionsText());
    }

    @Test
    public void whitespaceTextThatParsesToNothingIsEmpty() {
        PdfImportUtil.extractor = (context, bytes) -> new PdfRecipeTextExtractor.Extracted(
                "   \n  ", Collections.emptyList(), 0, null);

        assertEquals(PdfRecipeTextExtractor.Error.EMPTY, PdfImportUtil.importBytes(null, pdf).error);
    }

    @Test
    public void extractorErrorsPassThrough() {
        assertEquals(PdfRecipeTextExtractor.Error.EMPTY, errorFor(PdfRecipeTextExtractor.Error.EMPTY));
        assertEquals(PdfRecipeTextExtractor.Error.SCANNED, errorFor(PdfRecipeTextExtractor.Error.SCANNED));
        assertEquals(PdfRecipeTextExtractor.Error.PASSWORD, errorFor(PdfRecipeTextExtractor.Error.PASSWORD));
        assertEquals(PdfRecipeTextExtractor.Error.BROKEN, errorFor(PdfRecipeTextExtractor.Error.BROKEN));
    }

    @Test
    public void extractorExceptionBecomesBroken() {
        PdfImportUtil.extractor = (context, bytes) -> { throw new IllegalStateException("corrupt xref"); };

        assertEquals(PdfRecipeTextExtractor.Error.BROKEN, PdfImportUtil.importBytes(null, pdf).error);
    }

    @Test
    public void skippedImageCountReachesResult() {
        PdfImportUtil.extractor = (context, bytes) -> new PdfRecipeTextExtractor.Extracted(
                recipeText, Arrays.asList(jpeg, png), 3, null);

        PdfImportUtil.Result result = PdfImportUtil.importBytes(null, pdf);

        assertNull(result.error);
        assertEquals(2, result.images.size());
        assertSame(jpeg, result.images.get(0));
        assertSame(png, result.images.get(1));
        assertEquals(3, result.skippedImages);
    }

    @Test
    public void extractionRunsOnGivenExecutorNotCaller() throws InterruptedException {
        AtomicInteger extractCalls = new AtomicInteger();
        AtomicReference<Thread> extractThread = new AtomicReference<>();
        AtomicReference<Thread> doneThread = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        PdfImportUtil.extractor = (context, bytes) -> {
            extractCalls.incrementAndGet();
            extractThread.set(Thread.currentThread());
            return new PdfRecipeTextExtractor.Extracted(recipeText, Collections.emptyList(), 0, null);
        };
        List<Runnable> queued = new ArrayList<>();

        PdfImportUtil.importAsync(queued::add, null, () -> pdf, result -> {
            doneThread.set(Thread.currentThread());
            done.countDown();
        });

        assertEquals(0, extractCalls.get());
        assertEquals(1, queued.size());

        Thread worker = new Thread(queued.get(0), "pdf-worker");
        worker.start();
        assertTrue(done.await(5, TimeUnit.SECONDS));
        worker.join();

        assertEquals(1, extractCalls.get());
        assertEquals("pdf-worker", extractThread.get().getName());
        assertEquals("pdf-worker", doneThread.get().getName());
    }

    @Test
    public void saveImageWritesJpegAndPngWithMatchingExtension() throws Exception {
        File dir = tmp.newFolder("recipe_photos");

        String jpegUri = PdfImportUtil.saveImage(dir, jpeg);
        String pngUri = PdfImportUtil.saveImage(dir, png);

        assertTrue(jpegUri.startsWith("file://"));
        assertTrue(jpegUri.endsWith(".jpg"));
        assertTrue(pngUri.endsWith(".png"));
        assertEquals(2, dir.list().length);
    }
}
