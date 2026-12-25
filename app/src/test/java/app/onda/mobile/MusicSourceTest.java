package app.onda.mobile;

import org.junit.Test;
import static org.junit.Assert.*;

public class MusicSourceTest {
    @Test public void onlineOwnsHttpUrlsOnly() {
        MusicSource online = MusicSources.online();
        assertEquals("online", online.id());
        assertTrue(online.owns("https://www.youtube.com/watch?v=x"));
        assertFalse(online.owns("content://media/external/audio/media/1"));
        assertFalse(online.owns(null));
    }
}
