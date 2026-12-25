package com.example.annapurna;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.security.MessageDigest;

public class InAppHashVerifier {

    public static String calculateSha256(File file) {
        if (file == null || !file.exists()) return "";
        try (InputStream is = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            byte[] hashBytes = digest.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean verifyFileHash(File file, String expectedSha256) {
        if (expectedSha256 == null || expectedSha256.trim().isEmpty()) return true;
        String actualHash = calculateSha256(file);
        return actualHash.equalsIgnoreCase(expectedSha256.trim());
    }
}
