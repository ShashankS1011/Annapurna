// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.Locale;

/**
 * Helper for zero-knowledge end-to-end encrypted WebDAV self-hosted cloud sync.
 */
public class E2eSelfHostedSyncEngine {

    private E2eSelfHostedSyncEngine() {
    }

    public static String formatWebDavSyncHeader(String serverUrl, String userHash, long lastSyncTimestamp) {
        String url = serverUrl != null ? serverUrl : "https://nextcloud.local/remote.php/dav";
        String hash = userHash != null ? userHash : "anonymous";
        return String.format(Locale.US, "WEBDAV_E2E_SYNC|url=%s|user=%s|timestamp=%d", url, hash, Math.max(0L, lastSyncTimestamp));
    }
}
