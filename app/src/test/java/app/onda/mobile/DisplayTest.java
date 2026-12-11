package app.onda.mobile;

import org.junit.Test;
import static org.junit.Assert.*;

/** Formatting shown in the library, downloads and player screens. */
public class DisplayTest {
    @Test public void sizeCoversBytesKilobytesAndMegabytes() {
        assertEquals("—", Display.size(-1));
        assertEquals("0 B", Display.size(0));
        assertEquals("512 B", Display.size(512));
        assertEquals("1 KB", Display.size(1024));
        assertEquals("2 KB", Display.size(1536));
        assertEquals("1.0 MB", Display.size(1024 * 1024));
        assertEquals("5.7 MB", Display.size(5968846));
    }
    @Test public void sizePromotesAtUnitBoundariesInsteadOfShowing1024() {
        // Regression: 1048575 bytes used to render as "1024 KB".
        assertEquals("1.0 MB", Display.size(1024 * 1024 - 1));
        assertEquals("1.0 GB", Display.size(1024L * 1024 * 1024 - 1));
    }
    @Test public void sizeUsesGigabytesForLargeLocalLibraries() {
        // Regression: the local-audio total used to render as "2048.0 MB".
        assertEquals("2.0 GB", Display.size(2L * 1024 * 1024 * 1024));
    }
    @Test public void clockClampsNegativeAndCoversHours() {
        assertEquals("0:00", Display.clock(-5000));
        assertEquals("0:09", Display.clock(9999));
        assertEquals("3:05", Display.clock(185000));
        assertEquals("1:02:03", Display.clock(3723000));
    }
    @Test public void durationHandlesZeroAndExactHours() {
        assertEquals("0:00", Display.duration(0));
        assertEquals("59:59", Display.duration(3599));
        assertEquals("1:00:00", Display.duration(3600));
    }
}
