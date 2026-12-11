package app.onda.mobile;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

/** Accent-insensitive search and recent-search rules used by every collection. */
public class LibraryQueryTest {
    @Test public void normalizedStripsAccentsCaseAndPadding() {
        assertEquals("joao coracao", LibraryQuery.normalized("  João Coração "));
        assertEquals("aguas de marco", LibraryQuery.normalized("Águas de Março"));
        assertEquals("", LibraryQuery.normalized("   "));
    }
    @Test public void normalizedAndMatchesTolerateNull() {
        // Regression: these used to throw NullPointerException.
        assertEquals("", LibraryQuery.normalized(null));
        assertTrue(LibraryQuery.matches("Jazz", null));
        assertFalse(LibraryQuery.matches(null, "jazz"));
        assertTrue(LibraryQuery.matches(null, null));
    }
    @Test public void rememberSearchToleratesNullInputs() {
        // Regression: a null query or history used to throw NullPointerException.
        assertEquals(Arrays.asList("jazz"),
                LibraryQuery.rememberSearch(Arrays.asList("jazz"), null));
        assertEquals(Arrays.asList("jazz"),
                LibraryQuery.rememberSearch(null, "jazz"));
        assertEquals(Collections.emptyList(),
                LibraryQuery.rememberSearch(null, null));
    }
    @Test public void rememberSearchPromotesAndDeduplicatesIgnoringAccents() {
        assertEquals(Arrays.asList("JOAO", "mpb", "jazz"),
                LibraryQuery.rememberSearch(Arrays.asList("mpb", "João", "jazz"), " JOAO "));
    }
}
