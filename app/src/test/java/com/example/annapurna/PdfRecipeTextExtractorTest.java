package com.example.annapurna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Runs real PDFBox-Android on the small sample PDFs in src/test/resources/pdf. */
@RunWith(RobolectricTestRunner.class)
public class PdfRecipeTextExtractorTest {

    private static byte[] sample(String name) throws IOException {
        try (InputStream in = PdfRecipeTextExtractorTest.class.getResourceAsStream("/pdf/" + name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    private static PdfRecipeTextExtractor.Extracted extract(String name) throws IOException {
        return PdfRecipeTextExtractor.extract(RuntimeEnvironment.getApplication(), sample(name));
    }

    @Test
    public void textOnlyRecipeYieldsText() throws IOException {
        PdfRecipeTextExtractor.Extracted result = extract("text_recipe.pdf");

        assertNull(result.error);
        assertTrue(result.text.contains("Tomato Rice"));
        assertTrue(result.text.contains("2 cups rice"));
        assertTrue(result.images.isEmpty());
        assertEquals(0, result.skippedImages);
    }

    @Test
    public void imageOnlyScanIsScanned() throws IOException {
        assertEquals(PdfRecipeTextExtractor.Error.SCANNED, extract("scanned_image_only.pdf").error);
    }

    @Test
    public void blankPageIsEmpty() throws IOException {
        assertEquals(PdfRecipeTextExtractor.Error.EMPTY, extract("blank_page.pdf").error);
    }

    @Test
    public void passwordProtectedFileIsPassword() throws IOException {
        assertEquals(PdfRecipeTextExtractor.Error.PASSWORD, extract("password_protected.pdf").error);
    }

    @Test
    public void brokenFileIsBroken() throws IOException {
        assertEquals(PdfRecipeTextExtractor.Error.BROKEN, extract("broken.pdf").error);
    }

    @Test
    public void corruptImageIsSkippedAndGoodImageKept() throws IOException {
        PdfRecipeTextExtractor.Extracted result = extract("text_with_corrupt_image.pdf");

        assertNull(result.error);
        assertTrue(result.text.contains("Tomato Rice"));
        assertEquals(1, result.images.size());
        assertEquals((byte) 0xFF, result.images.get(0)[0]);
        assertEquals((byte) 0xD8, result.images.get(0)[1]);
        assertEquals(1, result.skippedImages);
    }
}
