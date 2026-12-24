package com.example.annapurna;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.net.Uri;
import android.os.Build;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class ApkExporterUtil {

    public static File extractInstalledApk(Context context) {
        try {
            ApplicationInfo appInfo = context.getApplicationInfo();
            File srcApk = new File(appInfo.sourceDir);
            if (!srcApk.exists()) return null;

            File exportDir = new File(context.getExternalFilesDir(null), "exported_apks");
            if (!exportDir.exists()) {
                boolean created = exportDir.mkdirs();
                if (!created && !exportDir.exists()) return null;
            }

            File destApk = new File(exportDir, "Annapurna-installed.apk");
            try (InputStream in = new FileInputStream(srcApk);
                 OutputStream out = new FileOutputStream(destApk)) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = in.read(buffer)) > 0) {
                    out.write(buffer, 0, len);
                }
            }
            return destApk;
        } catch (Exception e) {
            return null;
        }
    }

    public static void shareInstalledApk(Context context) {
        File apk = extractInstalledApk(context);
        if (apk == null || !apk.exists()) return;

        Uri apkUri;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            apkUri = FileProvider.getUriForFile(
                    context,
                    context.getPackageName() + ".fileprovider",
                    apk
            );
        } else {
            apkUri = Uri.fromFile(apk);
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("application/vnd.android.package-archive");
        intent.putExtra(Intent.EXTRA_STREAM, apkUri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(Intent.createChooser(intent, "Share Installed APK"));
    }
}
