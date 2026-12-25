package app.onda.mobile;

import org.junit.Test;
import static org.junit.Assert.*;

public class LrclibClientTest {
    @Test public void syncedLyricsWinOverPlain() {
        String json = "{\"syncedLyrics\":\"[0:01] oi\",\"plainLyrics\":\"oi\"}";
        assertEquals("[0:01] oi", LrclibClient.parseTrack(json));
    }

    @Test public void plainFallbackAndInstrumental() {
        assertEquals("oi", LrclibClient.parseTrack("{\"plainLyrics\":\"oi\"}"));
        assertEquals("", LrclibClient.parseTrack("{\"instrumental\":true,\"plainLyrics\":\"oi\"}"));
        assertEquals("", LrclibClient.parseTrack(""));
        assertEquals("", LrclibClient.parseTrack("não é json"));
    }

    @Test public void searchPrefersSyncedCloseDuration() {
        String json = "[{\"duration\":200,\"plainLyrics\":\"perto mas simples\"},"
                + "{\"duration\":210,\"syncedLyrics\":\"[0:01] sincronizada\"}]";
        assertEquals("[0:01] sincronizada", LrclibClient.parseSearch(json, 200));
        assertEquals("", LrclibClient.parseSearch("[]", 200));
    }

    @Test public void cleanTitleStripsVideoNoise() {
        assertEquals("Minha Música", LrclibClient.cleanTitle("Minha Música (Official Video)"));
        assertEquals("Minha Música", LrclibClient.cleanTitle("Minha Música [Clipe Oficial]"));
        assertEquals("Minha Música (Ao Vivo)", LrclibClient.cleanTitle("Minha Música (Ao Vivo)"));
    }

    @Test public void getUrlEncodesAndIncludesDuration() {
        String url = LrclibClient.getUrl("A B", "C&D", 123);
        assertTrue(url.startsWith("https://lrclib.net/api/get?"));
        assertTrue(url.contains("track_name=A+B"));
        assertTrue(url.contains("duration=123"));
    }
}
