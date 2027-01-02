package com.example.annapurna;

import android.content.Context;

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.cos.COSName;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.pdmodel.PDResources;
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException;
import com.tom_roush.pdfbox.pdmodel.graphics.PDXObject;
import com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The only class that calls PDFBox. Returns plain text and JPEG/PNG bytes, or one of four errors. */
public final class PdfRecipeTextExtractor {

    public enum Error { EMPTY, SCANNED, PASSWORD, BROKEN }

    public static final class Extracted {
        /** Empty when error is set. */
        public final String text;
        /** Complete JPEG or PNG files only. */
        public final List<byte[]> images;
        public final int skippedImages;
        /** Null when text was found. */
        public final Error error;

        Extracted(String text, List<byte[]> images, int skippedImages, Error error) {
            this.text = text;
            this.images = images;
            this.skippedImages = skippedImages;
            this.error = error;
        }
    }

    private PdfRecipeTextExtractor() { }

    /** Opens the PDF and reads its text and images. Never throws. Call off the main thread. */
    public static Extracted extract(Context context, byte[] pdf) {
        if (pdf == null) return failed(Error.BROKEN);
        PDDocument document = null;
        try {
            PDFBoxResourceLoader.init(context.getApplicationContext());
            document = PDDocument.load(pdf);
            String text = new PDFTextStripper().getText(document);

            List<byte[]> usable = new ArrayList<>();
            int found = 0;
            // shortcut: images inside form XObjects are not visited, and an image shared by two pages is counted twice; upgrade if real recipe PDFs need it
            for (PDPage page : document.getPages()) {
                PDResources resources = page.getResources();
                if (resources == null) continue;
                for (COSName name : resources.getXObjectNames()) {
                    PDXObject xobject = resources.getXObject(name);
                    if (!(xobject instanceof PDImageXObject)) continue;
                    found++;
                    byte[] raw = readRaw((PDImageXObject) xobject);
                    if (isCompleteJpegOrPng(raw)) usable.add(raw);
                }
            }
            int skipped = found - usable.size();

            if (text.trim().isEmpty()) {
                return failed(found == 0 ? Error.EMPTY : Error.SCANNED);
            }
            return new Extracted(text, Collections.unmodifiableList(usable), skipped, null);
        } catch (InvalidPasswordException e) {
            return failed(Error.PASSWORD);
        } catch (IOException | RuntimeException e) {
            return failed(Error.BROKEN);
        } catch (NoClassDefFoundError e) {
            // Certificate-encrypted PDFs need the excluded bcpkix classes.
            return failed(Error.BROKEN);
        } finally {
            closeQuietly(document);
        }
    }

    /** Raw bytes as stored in the PDF. A DCTDecode (JPEG) image stores a complete JPEG file here. */
    private static byte[] readRaw(PDImageXObject image) throws IOException {
        try (InputStream in = image.getCOSObject().createRawInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    /** JPEG must start with FF D8 FF and end with FF D9 (within a few padding bytes). PNG must start with its signature and contain IEND near the end. */
    static boolean isCompleteJpegOrPng(byte[] b) {
        if (b == null || b.length < 16) return false;
        if ((b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            for (int i = b.length - 2; i >= Math.max(0, b.length - 6); i--) {
                if ((b[i] & 0xFF) == 0xFF && (b[i + 1] & 0xFF) == 0xD9) return true;
            }
            return false;
        }
        if ((b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            String tail = new String(b, b.length - 12, 12, java.nio.charset.StandardCharsets.ISO_8859_1);
            return tail.contains("IEND");
        }
        return false;
    }

    private static Extracted failed(Error error) {
        return new Extracted("", Collections.emptyList(), 0, error);
    }

    private static void closeQuietly(PDDocument document) {
        if (document == null) return;
        try {
            document.close();
        } catch (IOException ignored) {
            // Nothing to recover: the result has already been read.
        }
    }
}
