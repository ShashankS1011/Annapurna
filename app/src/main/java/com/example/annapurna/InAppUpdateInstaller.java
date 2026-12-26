package com.example.annapurna;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;

public class InAppUpdateInstaller {

    public interface InstallCallback {
        void onProgress(int percent);
        void onSuccess(File apkFile);
        void onError(String message);
    }

    public static void downloadAndInstallApk(Context context, String apkUrl, ExecutorService executor, InstallCallback callback) {
        executor.execute(() -> {
            try {
                File cacheDir = new File(context.getCacheDir(), "apk_updates");
                if (!cacheDir.exists()) cacheDir.mkdirs();
                File apkFile = new File(cacheDir, "Annapurna-update.apk");

                URL url = new URL(apkUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; Mobile)");

                int responseCode = conn.getResponseCode();
                if (responseCode != HttpURLConnection.HTTP_OK) {
                    if (callback != null) callback.onError("Server returned HTTP " + responseCode);
                    return;
                }

                int fileLength = conn.getContentLength();
                try (InputStream input = conn.getInputStream();
                     FileOutputStream output = new FileOutputStream(apkFile)) {

                    byte[] data = new byte[8192];
                    long total = 0;
                    int count;
                    while ((count = input.read(data)) != -1) {
                        total += count;
                        if (fileLength > 0 && callback != null) {
                            int progress = (int) (total * 100 / fileLength);
                            callback.onProgress(progress);
                        }
                        output.write(data, 0, count);
                    }
                    output.flush();
                }

                if (callback != null) {
                    callback.onSuccess(apkFile);
                }

                triggerPackageInstaller(context, apkFile);
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e.getMessage());
                }
            }
        });
    }

    public static void triggerPackageInstaller(Context context, File apkFile) {
        if (apkFile == null || !apkFile.exists()) return;

        Uri apkUri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            apkUri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".fileprovider",
                    apkFile
            );
        } else {
            apkUri = Uri.fromFile(apkFile);
        }

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(intent);
    }
}
