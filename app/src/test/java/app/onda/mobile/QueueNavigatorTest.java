package app.onda.mobile;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

/**
 * JUnit mirror of the queue-navigation checks that previously only ran from
 * tests/LibraryRulesTest.java (a main() harness outside the Gradle test task),
 * so CI now covers them through testDebugUnitTest as well.
 */
public class QueueNavigatorTest {
    private final List<String> queue = Arrays.asList("a", "b", "c");

    @Test public void movesToAdjacentItems() {
        assertEquals(1, QueueNavigator.adjacent(queue, "a", 1));
        assertEquals(0, QueueNavigator.adjacent(queue, "b", -1));
    }
    @Test public void stopsAtBothEndsWithoutWrapping() {
        assertEquals(-1, QueueNavigator.adjacent(queue, "a", -1));
        assertEquals(-1, QueueNavigator.adjacent(queue, "c", 1));
        assertEquals(-1, QueueNavigator.adjacent(Arrays.asList("a"), "a", 1));
    }
    @Test public void handlesMissingCurrentAndEmptyQueue() {
        assertEquals(0, QueueNavigator.adjacent(queue, null, 1));
        assertEquals(-1, QueueNavigator.adjacent(queue, "external", -1));
        assertEquals(-1, QueueNavigator.adjacent(Collections.emptyList(), "a", 1));
    }
    @Test(expected = IllegalArgumentException.class)
    public void rejectsInvalidDirection() {
        QueueNavigator.adjacent(queue, "a", 0);
    }
}
