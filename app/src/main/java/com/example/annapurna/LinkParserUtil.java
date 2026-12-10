package com.example.annapurna;

import java.net.URI;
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

    private static final Pattern URL_PATTERN = Pattern.compile("(https?://\\S+)");
    private static final Pattern YOUTUBE_ID_PATTERN = Pattern.compile("(?<=watch\\?v=|/videos/|embed/|youtu\\.be/|/shorts/|&v=)[^#&?]*");
    private static final Pattern SAFE_YOUTUBE_ID = Pattern.compile("^[A-Za-z0-9_-]{1,20}$");
    private static final Set<String> ALLOWED_EMBED_HOSTS = new HashSet<>(Arrays.asList(
            "youtube-nocookie.com",
            "www.youtube-nocookie.com",
            "youtube.com",
            "www.youtube.com",
            "m.youtube.com",
            "youtu.be",
            "instagram.com",
            "www.instagram.com"
    ));

    // Extract raw HTTP/HTTPS URL from text shared by external apps
    public static String extractUrl(String text) {
        if (text == null) return "";
        Matcher matcher = URL_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return text.trim();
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

    // Extract YouTube video ID from standard URLs, short links, or Shorts
    public static String extractYouTubeId(String url) {
        if (url == null) return null;
        Matcher matcher = YOUTUBE_ID_PATTERN.matcher(url);
        if (matcher.find()) {
            String id = matcher.group();
            if (SAFE_YOUTUBE_ID.matcher(id).matches()) {
                return id;
            }
        }
        return null;
    }

    // Build HQ YouTube thumbnail image URL
    public static String getYouTubeThumbnailUrl(String videoId) {
        if (videoId == null || !SAFE_YOUTUBE_ID.matcher(videoId).matches()) return null;
        return "https://img.youtube.com/vi/" + videoId + "/hqdefault.jpg";
    }

    // Format responsive HTML for embedding YouTube in WebView
    public static String getYouTubeEmbedHtml(String videoId) {
        String safeId = (videoId != null && SAFE_YOUTUBE_ID.matcher(videoId).matches()) ? videoId : "";
        return "<!DOCTYPE html><html><head>" +
                "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no\">" +
                "<style>body{margin:0;padding:0;background-color:#000000;} .iframe-container{position:relative;width:100%;padding-top:56.25%;} .iframe-container iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0;}</style>" +
                "</head><body>" +
                "<div class=\"iframe-container\">" +
                "<iframe src=\"https://www.youtube-nocookie.com/embed/" + safeId +
                "?playsinline=1&enablejsapi=1&rel=0&fs=1&autoplay=0\" " +
                "allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen\" " +
                "allowfullscreen></iframe>" +
                "</div></body></html>";
    }

    // Format HTML for embedding Instagram Reels in WebView
    public static String getInstagramEmbedHtml(String url) {
        if (url == null) return "";
        String cleanUrl = url.trim().replaceAll("[\"'>\\s]", "");
        if (!cleanUrl.endsWith("/")) {
            cleanUrl = cleanUrl + "/";
        }
        return "<html><body style='margin:0;padding:0;background-color:black;display:flex;justify-content:center;align-items:center;'>" +
                "<iframe src='" + cleanUrl + "embed' width='100%' height='100%' frameborder='0' scrolling='no'></iframe>" +
                "</body></html>";
    }
}
