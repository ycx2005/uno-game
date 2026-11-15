package uno.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Production {@link Shuffler} backed by {@link Random} (Fisher-Yates via Collections.shuffle, O(n)). */
public final class RandomShuffler implements Shuffler {

    private final Random random;

    /** Uses a randomly seeded generator. */
    public RandomShuffler() {
        this(new Random());
    }

    /** Uses the given generator; a fixed seed gives a reproducible order. */
    public RandomShuffler(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public void shuffle(List<Card> cards) {
        Collections.shuffle(cards, random);
    }
}
