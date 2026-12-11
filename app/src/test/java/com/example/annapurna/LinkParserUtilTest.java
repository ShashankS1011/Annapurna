// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.*;

public class LinkParserUtilTest {

    @Test
    public void testExtractUrl() {
        String input = "Check out this recipe at https://www.youtube.com/watch?v=dQw4w9WgXcQ for delicious food!";
        String url = LinkParserUtil.extractUrl(input);
        assertEquals("https://www.youtube.com/watch?v=dQw4w9WgXcQ", url);
    }

    @Test
    public void testDetectSource() {
        assertEquals(LinkParserUtil.SOURCE_YOUTUBE, LinkParserUtil.detectSource("https://www.youtube.com/watch?v=12345"));
        assertEquals(LinkParserUtil.SOURCE_YOUTUBE, LinkParserUtil.detectSource("https://youtu.be/12345"));
        assertEquals(LinkParserUtil.SOURCE_INSTAGRAM, LinkParserUtil.detectSource("https://www.instagram.com/reel/C12345/"));
        assertEquals(LinkParserUtil.SOURCE_LOCAL, LinkParserUtil.detectSource("content://media/external/video/media/123"));
        assertEquals(LinkParserUtil.SOURCE_LOCAL, LinkParserUtil.detectSource(null));
    }

    @Test
    public void testDetectSourceLocaleIndependent() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals(LinkParserUtil.SOURCE_INSTAGRAM, LinkParserUtil.detectSource("HTTPS://INSTAGRAM.COM/reel/abc"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void testIsAllowedEmbedUri() {
        assertTrue(LinkParserUtil.isAllowedEmbedUri("https://www.youtube-nocookie.com/embed/abc123"));
        assertTrue(LinkParserUtil.isAllowedEmbedUri("https://www.youtube.com/watch?v=abc123"));
        assertTrue(LinkParserUtil.isAllowedEmbedUri("https://youtu.be/abc123"));
        assertTrue(LinkParserUtil.isAllowedEmbedUri("https://www.instagram.com/reel/abc123/embed"));

        assertFalse(LinkParserUtil.isAllowedEmbedUri("http://www.youtube.com/watch?v=abc123"));
        assertFalse(LinkParserUtil.isAllowedEmbedUri("https://evil.example.com/youtube.com"));
        assertFalse(LinkParserUtil.isAllowedEmbedUri("javascript:alert(1)"));
        assertFalse(LinkParserUtil.isAllowedEmbedUri("file:///etc/passwd"));
        assertFalse(LinkParserUtil.isAllowedEmbedUri(null));
    }

    @Test
    public void testExtractYouTubeId() {
        String id1 = LinkParserUtil.extractYouTubeId("https://www.youtube.com/watch?v=abcXYZ12345");
        assertEquals("abcXYZ12345", id1);

        String id2 = LinkParserUtil.extractYouTubeId("https://youtu.be/xyzABC98765");
        assertEquals("xyzABC98765", id2);

        String id3 = LinkParserUtil.extractYouTubeId("https://youtube.com/shorts/shortVid123?feature=share");
        assertEquals("shortVid123", id3);

        String id4 = LinkParserUtil.extractYouTubeId("https://www.youtube.com/live/liveVid_99?si=abc");
        assertEquals("liveVid_99", id4);
    }

    @Test
    public void testNormalizeBareSocialUrlsAndInstagramCleanup() {
        assertEquals(
                "https://www.youtube.com/watch?v=abc123",
                LinkParserUtil.normalizeWebUrl("Check this www.youtube.com/watch?v=abc123!")
        );
        assertEquals(
                "https://www.instagram.com/reel/C9xYz123/",
                LinkParserUtil.buildCleanInstagramPostUrl("https://www.instagram.com/reels/C9xYz123/?igsh=MzRlODBiNWFlZA==")
        );
        String oEmbed = LinkParserUtil.getYouTubeOEmbedUrl("https://youtu.be/abc123");
        assertNotNull(oEmbed);
        assertTrue(oEmbed.contains("youtube.com/oembed"));
    }

    @Test
    public void testGetYouTubeThumbnailUrl() {
        String thumb = LinkParserUtil.getYouTubeThumbnailUrl("testVideoId");
        assertEquals("https://img.youtube.com/vi/testVideoId/hqdefault.jpg", thumb);
        assertNull(LinkParserUtil.getYouTubeThumbnailUrl(null));
    }

    @Test
    public void testEmbedHtml() {
        String ytHtml = LinkParserUtil.getYouTubeEmbedHtml("vid123");
        assertTrue(ytHtml.contains("https://www.youtube.com/embed/vid123"));
        assertTrue(ytHtml.contains("autoplay=1"));
        assertTrue(ytHtml.contains("strict-origin-when-cross-origin"));
        assertTrue(LinkParserUtil.isAllowedEmbedUri("https://consent.youtube.com/m?continue=https://www.youtube.com"));

        String igHtml = LinkParserUtil.getInstagramEmbedHtml("https://instagram.com/p/abc?igsh=123");
        assertTrue(igHtml.contains("https://www.instagram.com/p/abc/embed"));

        assertEquals(
                "https://www.instagram.com/reel/C9xYz123/embed/captioned/",
                LinkParserUtil.getInstagramEmbedCaptionedUrl("https://www.instagram.com/reels/C9xYz123/?igsh=xyz")
        );
    }
}
