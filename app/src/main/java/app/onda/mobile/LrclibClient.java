package app.onda.mobile;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Fetches lyrics from LRCLIB (https://lrclib.net), a public lyrics API made
 * for exactly this use. Synced lyrics are preferred so the existing LRC
 * parser/view light up; plain lyrics are the fallback. Every failure —
 * offline, not found, malformed answer — returns "" so the UI keeps the
 * current "paste your own lyrics" flow untouched.
 *
 * Only track title/artist/duration are sent, and only when the user taps
 * the search button. Nothing is fetched in the background.
 */
final class LrclibClient {
    private static final String BASE = "https://lrclib.net/api";
    private static final int TIMEOUT_MS = 8_000;

    private LrclibClient() { }

    /** Blocking; call off the main thread. Returns "" when nothing usable. */
    static String fetch(String title, String artist, long durationSec) {
        String cleanTitle = cleanTitle(title);
        String cleanArtist = artist == null ? "" : artist.trim();
        if (cleanTitle.isEmpty()) return "";
        try {
            String exact = get(getUrl(cleanTitle, cleanArtist, durationSec));
            String lyrics = parseTrack(exact);
            if (!lyrics.isEmpty()) return lyrics;
        } catch (Exception ignored) {
            // fall through to search / empty
        }
        try {
            String query = cleanArtist.isEmpty() ? cleanTitle : cleanArtist + " " + cleanTitle;
            String results = get(BASE + "/search?q=" + encode(query));
            return parseSearch(results, durationSec);
        } catch (Exception ignored) {
            return "";
        }
    }

    static String getUrl(String title, String artist, long durationSec) {
        StringBuilder url = new StringBuilder(BASE)
                .append("/get?track_name=").append(encode(title))
                .append("&artist_name=").append(encode(artist));
        if (durationSec > 0) url.append("&duration=").append(durationSec);
        return url.toString();
    }

    /** One track object: synced lyrics win over plain ones. */
    static String parseTrack(String json) {
        if (json == null || json.trim().isEmpty()) return "";
        try {
            JSONObject track = new JSONObject(json);
            if (track.optBoolean("instrumental", false)) return "";
            String synced = track.optString("syncedLyrics", "").trim();
            if (!synced.isEmpty()) return synced;
            return track.optString("plainLyrics", "").trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Search array: prefer a synced result close to the track duration. */
    static String parseSearch(String json, long durationSec) {
        if (json == null || json.trim().isEmpty()) return "";
        try {
            JSONArray results = new JSONArray(json);
            String best = "";
            long bestDelta = Long.MAX_VALUE;
            for (int i = 0; i < results.length(); i++) {
                JSONObject track = results.optJSONObject(i);
                if (track == null || track.optBoolean("instrumental", false)) continue;
                String synced = track.optString("syncedLyrics", "").trim();
                String plain = track.optString("plainLyrics", "").trim();
                String candidate = !synced.isEmpty() ? synced : plain;
                if (candidate.isEmpty()) continue;
                long delta = durationSec > 0
                        ? Math.abs(Math.round(track.optDouble("duration", 0)) - durationSec)
                        : i;
                // Synced lyrics beat a slightly closer plain-only match.
                long score = delta + (synced.isEmpty() ? 10_000 : 0);
                if (score < bestDelta) {
                    bestDelta = score;
                    best = candidate;
                }
            }
            return best;
        } catch (Exception e) {
            return "";
        }
    }

    /** Strips video-title noise ("(Official Video)", "[Clipe Oficial]"...). */
    static String cleanTitle(String title) {
        if (title == null) return "";
        String cleaned = title
                .replaceAll("(?i)[\\(\\[][^)\\]]*(official|oficial|video|vídeo|clipe|lyric|letra|audio|áudio|hd|4k|remaster)[^)\\]]*[\\)\\]]", "")
                .replaceAll("\\s+", " ")
                .trim();
        return cleaned.isEmpty() ? title.trim() : cleaned;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value == null ? "" : value, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    private static String get(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("User-Agent", "Onda/1.0.2 (Android; lyrics lookup)");
        connection.setRequestProperty("Accept", "application/json");
        try {
            if (connection.getResponseCode() != 200) return "";
            try (InputStream in = connection.getInputStream();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder body = new StringBuilder();
                char[] buffer = new char[4096];
                int read;
                while ((read = reader.read(buffer)) > 0) {
                    body.append(buffer, 0, read);
                    if (body.length() > 500_000) break;
                }
                return body.toString();
            }
        } finally {
            connection.disconnect();
        }
    }
}
