// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LinkParserUtil {

    public static final String SOURCE_LOCAL = "LOCAL";
    public static final String SOURCE_YOUTUBE = "YOUTUBE";
    public static final String SOURCE_INSTAGRAM = "INSTAGRAM";
    public static final String EMBED_APP_ORIGIN = "https://com.example.annapurna";

    private static final Pattern URL_PATTERN = Pattern.compile("(https?://\\S+)");
    private static final Pattern BARE_SOCIAL_URL_PATTERN = Pattern.compile(
            "((?:www\\.|m\\.|music\\.)?(?:youtube\\.com|youtu\\.be|instagram\\.com)/\\S+)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern YOUTUBE_ID_PATTERN = Pattern.compile(
            "(?:watch\\?v=|/videos/|embed/|youtu\\.be/|/shorts/|/live/|/v/|&v=)([A-Za-z0-9_-]{1,20})"
    );
    private static final Pattern SAFE_YOUTUBE_ID = Pattern.compile("^[A-Za-z0-9_-]{1,20}$");
    private static final Set<String> ALLOWED_EMBED_HOSTS = new HashSet<>(Arrays.asList(
            "youtube-nocookie.com",
            "www.youtube-nocookie.com",
            "youtube.com",
            "www.youtube.com",
            "m.youtube.com",
            "consent.youtube.com",
            "youtu.be",
            "instagram.com",
            "www.instagram.com"
    ));

    // Extract raw HTTP/HTTPS URL (or bare YouTube/Instagram link) from text shared by external apps
    public static String extractUrl(String text) {
        if (text == null) return "";
        Matcher matcher = URL_PATTERN.matcher(text);
        if (matcher.find()) {
            return trimTrailingPunctuation(matcher.group(1));
        }
        Matcher bareMatcher = BARE_SOCIAL_URL_PATTERN.matcher(text);
        if (bareMatcher.find()) {
            return "https://" + trimTrailingPunctuation(bareMatcher.group(1));
        }
        return text.trim();
    }

    private static String trimTrailingPunctuation(String raw) {
        if (raw == null) return "";
        int end = raw.length();
        while (end > 0) {
            char c = raw.charAt(end - 1);
            if (c == ')' || c == '.' || c == ',' || c == '"' || c == '\'' || c == '>' || c == ';' || c == '!') {
                end--;
            } else {
                break;
            }
        }
        return raw.substring(0, end);
    }

    public static String normalizeWebUrl(String rawUrl) {
        String extracted = extractUrl(rawUrl);
        if (extracted.isEmpty()) return "";
        String lower = extracted.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("content://") || lower.startsWith("file://")) {
            return extracted;
        }
        if (lower.contains("youtube.com") || lower.contains("youtu.be") || lower.contains("instagram.com")) {
            return "https://" + extracted;
        }
        return extracted;
    }

    // Determine platform source type based on URL pattern
    public static String detectSource(String url) {
        if (url == null || url.trim().isEmpty()) {
            return SOURCE_LOCAL;
        }
        String lowerUrl = url.toLowerCase(Locale.ROOT);
        if (lowerUrl.contains("youtube.com") || lowerUrl.contains("youtu.be")) {
            return SOURCE_YOUTUBE;
        } else if (lowerUrl.contains("instagram.com")) {
            return SOURCE_INSTAGRAM;
        }
        return SOURCE_LOCAL;
    }

    /**
     * Allowlist check for WebView top-level/frame navigation URLs inside embedded players.
     */
    public static boolean isAllowedEmbedUri(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        try {
            URI uri = URI.create(url.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) {
                return false;
            }
            if (!"https".equalsIgnoreCase(scheme)) {
                return false;
            }
            return ALLOWED_EMBED_HOSTS.contains(host.toLowerCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Extract YouTube video ID from standard URLs, short links, live links, or Shorts
    public static String extractYouTubeId(String url) {
        if (url == null) return null;
        Matcher matcher = YOUTUBE_ID_PATTERN.matcher(url);
        if (matcher.find()) {
            String id = matcher.group(1);
            if (id != null && SAFE_YOUTUBE_ID.matcher(id).matches()) {
                return id;
            }
        }
        return null;
    }

    public static String getCanonicalYouTubeUrl(String videoId) {
        if (videoId == null || !SAFE_YOUTUBE_ID.matcher(videoId).matches()) return null;
        return "https://www.youtube.com/watch?v=" + videoId;
    }

    public static String getYouTubeOEmbedUrl(String rawUrl) {
        String videoId = extractYouTubeId(rawUrl);
        String target = videoId != null ? getCanonicalYouTubeUrl(videoId) : normalizeWebUrl(rawUrl);
        if (target == null || target.isEmpty()) return null;
        try {
            return "https://www.youtube.com/oembed?url="
                    + URLEncoder.encode(target, StandardCharsets.UTF_8.name())
                    + "&format=json";
        } catch (UnsupportedEncodingException e) {
            return null;
        }
    }

    // Build HQ YouTube thumbnail image URL
    public static String getYouTubeThumbnailUrl(String videoId) {
        if (videoId == null || !SAFE_YOUTUBE_ID.matcher(videoId).matches()) return null;
        return "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
    }

    public static String buildCleanInstagramPostUrl(String url) {
        String normalized = normalizeWebUrl(url);
        if (normalized.isEmpty()) return "";
        try {
            URI uri = URI.create(normalized);
            String host = uri.getHost();
            String path = uri.getPath();
            if (host == null || path == null || !host.toLowerCase(Locale.ROOT).contains("instagram.com")) {
                return normalized;
            }
            String cleanPath = path.startsWith("/reels/") ? "/reel/" + path.substring(7) : path;
            if (!cleanPath.endsWith("/")) {
                cleanPath = cleanPath + "/";
            }
            return "https://www.instagram.com" + cleanPath;
        } catch (IllegalArgumentException e) {
            return normalized;
        }
    }

    public static String getInstagramEmbedCaptionedUrl(String url) {
        String cleanUrl = buildCleanInstagramPostUrl(url);
        if (!cleanUrl.startsWith("https://") || !cleanUrl.contains("instagram.com")) return "";
        if (!cleanUrl.endsWith("/")) {
            cleanUrl = cleanUrl + "/";
        }
        return cleanUrl + "embed/captioned/";
    }

    // Format responsive HTML for embedding YouTube in WebView with valid app Referer/origin (avoids Error 153)
    public static String getYouTubeEmbedHtml(String videoId) {
        String safeId = (videoId != null && SAFE_YOUTUBE_ID.matcher(videoId).matches()) ? videoId : "";
        String encodedOrigin;
        try {
            encodedOrigin = URLEncoder.encode(EMBED_APP_ORIGIN, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            encodedOrigin = "https%3A%2F%2Fcom.example.annapurna";
        }
        return "<!DOCTYPE html><html><head>" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">" +
                "<style>html,body{margin:0;padding:0;width:100%;height:100%;background-color:#000000;overflow:hidden;}" +
                "iframe{width:100%;height:100%;border:0;display:block;}</style>" +
                "</head><body>" +
                "<iframe src=\"https://www.youtube.com/embed/" + safeId +
                "?playsinline=1&enablejsapi=1&rel=0&fs=1&autoplay=1&origin=" + encodedOrigin + "\" " +
                "referrerpolicy=\"strict-origin-when-cross-origin\" " +
                "allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen\" " +
                "allowfullscreen></iframe>" +
                "</body></html>";
    }

    // Format HTML for embedding Instagram Reels/Posts in WebView
    public static String getInstagramEmbedHtml(String url) {
        if (url == null) return "";
        String cleanUrl = buildCleanInstagramPostUrl(url).replaceAll("[\"'>\\s]", "");
        if (!cleanUrl.startsWith("https://")) return "";
        if (!cleanUrl.endsWith("/")) {
            cleanUrl = cleanUrl + "/";
        }
        return "<!DOCTYPE html><html><head>" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">" +
                "<style>html,body{margin:0;padding:0;width:100%;height:100%;background-color:#000000;overflow:hidden;}" +
                "iframe{width:100%;height:100%;border:0;display:block;}</style>" +
                "</head><body>" +
                "<iframe src=\"" + cleanUrl + "embed\" frameborder=\"0\" scrolling=\"yes\" allowtransparency=\"true\" allowfullscreen></iframe>" +
                "</body></html>";
    }
}
