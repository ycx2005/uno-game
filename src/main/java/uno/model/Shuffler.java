package uno.model;

import java.util.List;

/**
 * Strategy used to shuffle the draw pile. Injecting it keeps {@link Game} deterministic in tests
 * (a mock or a no-op lambda) and random in the real game ({@link RandomShuffler}).
 */
@FunctionalInterface
public interface Shuffler {

    /** Reorders the given list in place. */
    void shuffle(List<Card> cards);
}
