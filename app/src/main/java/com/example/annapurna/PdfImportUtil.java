package com.example.annapurna;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import com.example.annapurna.PdfRecipeTextExtractor.Error;
import com.example.annapurna.PdfRecipeTextExtractor.Extracted;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Turns one PDF into a recipe draft, on the caller's executor. Saving is left to the Add Recipe screen. */
public final class PdfImportUtil {

    static final long MAX_PDF_BYTES = 25L * 1024L * 1024L;

    /** Seam: tests replace this to feed fake extraction results. */
    static BiFunction<Context, byte[], Extracted> extractor = PdfRecipeTextExtractor::extract;

    public static final class Result {
        /** Null when error is set. */
        public final RecipeTextParser.ParsedRecipe draft;
        /** JPEG or PNG image bytes only. */
        public final List<byte[]> images;
        public final int skippedImages;
        /** Null when the draft was built. */
        public final Error error;

        Result(RecipeTextParser.ParsedRecipe draft, List<byte[]> images, int skippedImages, Error error) {
            this.draft = draft;
            this.images = images;
            this.skippedImages = skippedImages;
            this.error = error;
        }
    }

    private PdfImportUtil() { }

    /** Runs the whole import on executor. onDone is called on that executor's thread. */
    public static void importAsync(Executor executor, Context context, Supplier<byte[]> source,
                                   Consumer<Result> onDone) {
        executor.execute(() -> onDone.accept(importBytes(context, source.get())));
    }

    static Result importBytes(Context context, byte[] pdf) {
        Extracted extracted;
        try {
            extracted = extractor.apply(context, pdf);
        } catch (RuntimeException e) {
            return failed(Error.BROKEN);
        }
        if (extracted == null) return failed(Error.BROKEN);
        if (extracted.error != null) return failed(extracted.error);

        RecipeTextParser.ParsedRecipe draft = RecipeTextParser.parse(extracted.text);
        if (draft.isEmpty()) return failed(Error.EMPTY);
        return new Result(draft, extracted.images, extracted.skippedImages, null);
    }

    /** Reads the picked PDF, or returns null when it cannot be read or is over MAX_PDF_BYTES. */
    public static byte[] readAll(ContentResolver resolver, Uri uri) {
        try (InputStream in = resolver.openInputStream(uri)) {
            if (in == null) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
                if (out.size() > MAX_PDF_BYTES) return null;
            }
            return out.toByteArray();
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    /** Writes one JPEG or PNG into dir. Returns a file:// string, or null on failure. */
    public static String saveImage(File dir, byte[] bytes) {
        if (!dir.exists() && !dir.mkdirs()) return null;
        boolean png = (bytes[0] & 0xFF) == 0x89;
        File out = new File(dir, "pdf_" + System.currentTimeMillis() + (png ? ".png" : ".jpg"));
        try (FileOutputStream fos = new FileOutputStream(out)) {
            fos.write(bytes);
        } catch (IOException e) {
            return null;
        }
        return "file://" + out.getAbsolutePath();
    }

    private static Result failed(Error error) {
        return new Result(null, Collections.emptyList(), 0, error);
    }
}
